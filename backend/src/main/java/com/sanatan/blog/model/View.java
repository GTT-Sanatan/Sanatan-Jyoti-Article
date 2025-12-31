package com.sanatan.blog.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "views")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class View {
    @Id
    private String id;
    
    @Indexed
    private String articleId;
    
    private String userId; // null for anonymous
    
    private String ipHash; // SHA256 hash of IP
    
    private String userAgent;
    
    private LocalDateTime seenAt;
}

