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

@Document(collection = "articles")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Article {
    @Id
    private String id;
    
    @Indexed(unique = true)
    private String slug;
    
    private String title;
    
    private String content;
    
    private List<String> tags = new ArrayList<>();
    
    private String authorId;
    
    private LocalDateTime publishedAt;
    
    private String status; // PUBLISHED, DRAFT
    
    private ArticleMeta meta;
    
    private int likesCount = 0;
    
    private int viewsCount = 0;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ArticleMeta {
        private int readTimeMinutes;
        private String coverImage;
    }
}

