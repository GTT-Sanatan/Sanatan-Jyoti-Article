package com.sanatan.blog.controller;

import com.sanatan.blog.dto.CommentRequest;
import com.sanatan.blog.dto.CommentResponse;
import com.sanatan.blog.model.Comment;
import com.sanatan.blog.service.CommentService;
import com.sanatan.blog.util.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/articles")
@CrossOrigin(origins = "*")
public class CommentController {
    
    @Autowired
    private CommentService commentService;
    
    @Autowired
    private AuthUtil authUtil;
    
    @GetMapping("/{articleId}/comments")
    public ResponseEntity<List<CommentResponse>> getComments(@PathVariable String articleId) {
        return ResponseEntity.ok(commentService.getCommentsByArticle(articleId));
    }
    
    @PostMapping("/{articleId}/comments")
    public ResponseEntity<CommentResponse> createComment(
            @PathVariable String articleId,
            @Valid @RequestBody CommentRequest request,
            Authentication authentication) {
        String userId = authUtil.getUserIdFromAuth(authentication);
        Comment comment = commentService.createComment(articleId, userId, request.getText(), request.getParentId());
        return ResponseEntity.ok(commentService.convertToResponse(comment));
    }
    
    @PutMapping("/comments/{id}")
    public ResponseEntity<CommentResponse> updateComment(
            @PathVariable String id,
            @Valid @RequestBody CommentRequest request,
            Authentication authentication) {
        String userId = authUtil.getUserIdFromAuth(authentication);
        Comment comment = commentService.updateComment(id, request.getText(), userId);
        return ResponseEntity.ok(commentService.convertToResponse(comment));
    }
    
    @DeleteMapping("/comments/{id}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable String id,
            Authentication authentication) {
        String userId = authUtil.getUserIdFromAuth(authentication);
        boolean isAdmin = authUtil.isAdmin();
        commentService.deleteComment(id, userId, isAdmin);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/comments/{id}/hide")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> hideComment(@PathVariable String id) {
        commentService.hideComment(id);
        return ResponseEntity.noContent().build();
    }
}

