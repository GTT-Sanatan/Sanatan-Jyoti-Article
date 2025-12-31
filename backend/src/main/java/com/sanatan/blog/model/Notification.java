package com.sanatan.blog.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Document(collection = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {
    @Id
    private String id;
    
    @Indexed
    private String userId;
    
    private String type; // COMMENT_REPLY, COMMENT_LIKE, ARTICLE_LIKE, etc.
    
    private String message;
    
    private Map<String, Object> data = new HashMap<>(); // articleId, commentId, etc.
    
    private boolean isRead = false;
    
    private LocalDateTime createdAt;
}

