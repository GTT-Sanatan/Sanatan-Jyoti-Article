package com.sanatan.blog.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "likes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Like {
    @Id
    private String id;
    
    private String targetType; // ARTICLE or COMMENT
    
    @Indexed
    private String targetId;
    
    @Indexed
    private String userId;
    
    private LocalDateTime createdAt;
}

