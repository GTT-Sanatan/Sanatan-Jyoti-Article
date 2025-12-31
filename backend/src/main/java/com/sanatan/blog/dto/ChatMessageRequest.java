package com.sanatan.blog.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChatMessageRequest {
    @NotBlank
    private String message;
    
    private String roomId; // "article:slug" or "global"
}

