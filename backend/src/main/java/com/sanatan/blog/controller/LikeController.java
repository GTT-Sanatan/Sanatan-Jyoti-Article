package com.sanatan.blog.controller;

import com.sanatan.blog.service.LikeService;
import com.sanatan.blog.util.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class LikeController {
    
    @Autowired
    private LikeService likeService;
    
    @Autowired
    private AuthUtil authUtil;
    
    @PostMapping("/articles/{id}/like")
    public ResponseEntity<Map<String, Object>> toggleArticleLike(
            @PathVariable String id,
            Authentication authentication) {
        String userId = authUtil.getUserIdFromAuth(authentication);
        boolean liked = likeService.toggleLike("ARTICLE", id, userId);
        return ResponseEntity.ok(Map.of("liked", liked));
    }
    
    @PostMapping("/comments/{id}/like")
    public ResponseEntity<Map<String, Object>> toggleCommentLike(
            @PathVariable String id,
            Authentication authentication) {
        String userId = authUtil.getUserIdFromAuth(authentication);
        boolean liked = likeService.toggleCommentLike(id, userId);
        return ResponseEntity.ok(Map.of("liked", liked));
    }
}

