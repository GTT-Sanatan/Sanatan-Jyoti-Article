package com.sanatan.blog.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "comments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Comment {
    @Id
    private String id;
    
    @Indexed
    private String articleId;
    
    private String userId;
    
    private String parentId; // null for top-level, commentId for reply
    
    private String text;
    
    private List<String> likes = new ArrayList<>(); // userIds who liked
    
    private LocalDateTime createdAt;
    
    private LocalDateTime editedAt;
    
    private boolean isHidden = false;
}

