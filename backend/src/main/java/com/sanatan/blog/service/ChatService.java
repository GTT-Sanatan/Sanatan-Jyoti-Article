package com.sanatan.blog.service;

import com.sanatan.blog.model.ChatMessage;
import com.sanatan.blog.repository.ChatMessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatService {
    
    @Autowired
    private ChatMessageRepository chatMessageRepository;
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    public ChatMessage sendMessage(String roomId, String senderId, String message) {
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setRoomId(roomId);
        chatMessage.setSenderId(senderId);
        chatMessage.setMessage(message);
        chatMessage.setSentAt(LocalDateTime.now());
        
        ChatMessage saved = chatMessageRepository.save(chatMessage);
        
        // Broadcast to room
        messagingTemplate.convertAndSend("/topic/article/" + roomId + "/chat", saved);
        
        return saved;
    }
    
    public List<ChatMessage> getRecentMessages(String roomId, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return chatMessageRepository.findByRoomIdOrderBySentAtDesc(roomId, pageable);
    }
}

