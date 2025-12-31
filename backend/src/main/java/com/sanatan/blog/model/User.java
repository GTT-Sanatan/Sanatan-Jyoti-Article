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

@Document(collection = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    private String id;
    
    @Indexed(unique = true)
    private String username;
    
    @Indexed(unique = true)
    private String email;
    
    private String passwordHash;
    
    private List<String> roles = new ArrayList<>();
    
    private LocalDateTime createdAt;
    
    private boolean isBanned = false;
    
    private UserProfile profile;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserProfile {
        private String displayName;
        private String avatarUrl;
        private String bio;
    }
}

