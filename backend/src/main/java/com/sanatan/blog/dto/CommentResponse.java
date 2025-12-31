package com.sanatan.blog.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentResponse {
    private String id;
    private String articleId;
    private String userId;
    private String username;
    private String parentId;
    private String text;
    private List<String> likes = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime editedAt;
    private boolean isHidden;
    private List<CommentResponse> replies = new ArrayList<>();
}

