import { useState, useEffect, useRef } from 'react';
import dynamic from 'next/dynamic';
import { authService } from '@/lib/auth';

// Dynamically import browser-only modules
let SockJS: any;
let Client: any;
type StompClient = any;

if (typeof window !== 'undefined') {
  SockJS = require('sockjs-client');
  Client = require('stompjs').Client;
}

interface ChatWidgetProps {
  articleSlug: string;
}

interface ChatMessage {
  id: string;
  senderId: string;
  message: string;
  sentAt: string;
}

export default function ChatWidget({ articleSlug }: ChatWidgetProps) {
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [newMessage, setNewMessage] = useState('');
  const [connected, setConnected] = useState(false);
  const stompClientRef = useRef<StompClient | null>(null);
  const messagesEndRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (typeof window === 'undefined' || !SockJS || !Client) return;
    
    const token = authService.getToken();
    if (!token) {
      console.warn('No token found for WebSocket connection');
      return;
    }

    const wsUrl = process.env.NEXT_PUBLIC_WS_URL || 'http://localhost:8080';
    const socket = new SockJS(`${wsUrl}/ws`);
    const client = Client.over(socket);

    client.connect(
      { Authorization: `Bearer ${token}` },
      () => {
        console.log('WebSocket connected successfully');
        setConnected(true);
        const roomId = `article:${articleSlug}`;
        
        // Subscribe to chat messages - backend broadcasts to /topic/article/{roomId}/chat
        // Note: roomId format is "article:slug", so the full topic is /topic/article/article:slug/chat
        const topic = `/topic/article/${roomId}/chat`;
        console.log(`Subscribing to topic: ${topic}`);
        const subscription = client.subscribe(topic, (message: any) => {
          try {
            const chatMessage = JSON.parse(message.body);
            console.log('Received chat message:', chatMessage);
            setMessages((prev) => [...prev, chatMessage]);
          } catch (error) {
            console.error('Error parsing chat message:', error);
          }
        });
        
        console.log(`Successfully subscribed to ${topic}`);

        stompClientRef.current = client;
      },
      (error: any) => {
        console.error('WebSocket connection error:', error);
        setConnected(false);
      }
    );

    return () => {
      if (stompClientRef.current) {
        try {
          stompClientRef.current.disconnect();
        } catch (e) {
          // Ignore disconnect errors
        }
      }
    };
  }, [articleSlug]);

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  const sendMessage = () => {
    if (!newMessage.trim() || !stompClientRef.current || !connected) {
      console.log('Cannot send message:', { hasMessage: !!newMessage.trim(), hasClient: !!stompClientRef.current, connected });
      return;
    }

    const roomId = `article:${articleSlug}`;
    const destination = `/app/chat/${roomId}`;
    const payload = JSON.stringify({
      message: newMessage.trim(),
      roomId,
    });
    
    console.log('Sending message to:', destination, 'Payload:', payload);
    
    try {
      stompClientRef.current.send(destination, {}, payload);
      setNewMessage('');
    } catch (error) {
      console.error('Error sending message:', error);
    }
  };

  return (
    <div className="fixed bottom-4 right-4 w-96 bg-white rounded-lg shadow-xl border border-gray-200 flex flex-col max-h-[600px]">
      <div className="bg-primary-600 text-white p-4 rounded-t-lg">
        <h3 className="font-semibold">Live Chat</h3>
        <span className="text-xs">
          {connected ? '🟢 Connected' : '🔴 Disconnected'}
        </span>
      </div>

      <div className="flex-1 overflow-y-auto p-4 space-y-2">
        {messages.length === 0 ? (
          <p className="text-gray-500 text-center py-4">No messages yet. Start the conversation!</p>
        ) : (
          messages.map((msg) => (
            <div key={msg.id} className="bg-gray-50 p-2 rounded">
              <div className="text-xs text-gray-500 mb-1">
                User {msg.senderId.slice(0, 8)}
              </div>
              <div className="text-gray-900">{msg.message}</div>
            </div>
          ))
        )}
        <div ref={messagesEndRef} />
      </div>

      <div className="border-t p-4">
        <div className="flex space-x-2">
          <input
            type="text"
            value={newMessage}
            onChange={(e) => setNewMessage(e.target.value)}
            onKeyPress={(e) => e.key === 'Enter' && sendMessage()}
            placeholder="Type a message..."
            className="flex-1 px-3 py-2 border rounded-md focus:ring-2 focus:ring-primary-500"
            disabled={!connected}
          />
          <button
            onClick={sendMessage}
            disabled={!connected || !newMessage.trim()}
            className="px-4 py-2 bg-primary-600 text-white rounded-md hover:bg-primary-700 disabled:opacity-50"
          >
            Send
          </button>
        </div>
      </div>
    </div>
  );
}

