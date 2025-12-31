package com.sanatan.blog.controller;

import com.sanatan.blog.dto.ChatMessageRequest;
import com.sanatan.blog.service.ChatService;
import com.sanatan.blog.util.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

@Controller
public class ChatController {
    
    @Autowired
    private ChatService chatService;
    
    @Autowired
    private AuthUtil authUtil;
    
    @MessageMapping("/chat/{roomId}")
    public void sendMessage(@Payload ChatMessageRequest request, SimpMessageHeaderAccessor headerAccessor) {
        Authentication auth = (Authentication) headerAccessor.getUser();
        String userId = auth != null ? authUtil.getUserIdFromAuth(auth) : "anonymous";
        String roomId = request.getRoomId() != null ? request.getRoomId() : "global";
        
        chatService.sendMessage(roomId, userId, request.getMessage());
    }
}

