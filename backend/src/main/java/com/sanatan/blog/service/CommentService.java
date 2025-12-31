package com.sanatan.blog.service;

import com.sanatan.blog.dto.CommentResponse;
import com.sanatan.blog.model.Comment;
import com.sanatan.blog.model.User;
import com.sanatan.blog.repository.CommentRepository;
import com.sanatan.blog.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CommentService {
    
    @Autowired
    private CommentRepository commentRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    public Comment createComment(String articleId, String userId, String text, String parentId) {
        Comment comment = new Comment();
        comment.setArticleId(articleId);
        comment.setUserId(userId);
        comment.setText(text);
        comment.setParentId(parentId);
        comment.setCreatedAt(LocalDateTime.now());
        comment.setHidden(false);
        return commentRepository.save(comment);
    }
    
    public List<CommentResponse> getCommentsByArticle(String articleId) {
        List<Comment> topLevelComments = commentRepository.findByArticleIdAndParentIdIsNullAndIsHiddenFalseOrderByCreatedAtDesc(articleId);
        return topLevelComments.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public List<CommentResponse> getReplies(String parentId) {
        List<Comment> replies = commentRepository.findByParentIdOrderByCreatedAtAsc(parentId);
        return replies.stream()
                .map(reply -> {
                    CommentResponse response = new CommentResponse();
                    response.setId(reply.getId());
                    response.setArticleId(reply.getArticleId());
                    response.setUserId(reply.getUserId());
                    response.setParentId(reply.getParentId());
                    response.setText(reply.getText());
                    response.setLikes(reply.getLikes());
                    response.setCreatedAt(reply.getCreatedAt());
                    response.setEditedAt(reply.getEditedAt());
                    response.setHidden(reply.isHidden());
                    
                    // Fetch username
                    Optional<User> user = userRepository.findById(reply.getUserId());
                    response.setUsername(user.map(User::getUsername).orElse("Unknown"));
                    
                    // Don't fetch nested replies for replies (limit depth to 2)
                    response.setReplies(new ArrayList<>());
                    
                    return response;
                })
                .collect(Collectors.toList());
    }
    
    public Optional<Comment> getCommentById(String id) {
        return commentRepository.findById(id);
    }
    
    public Comment updateComment(String id, String text, String userId) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
        
        if (!comment.getUserId().equals(userId)) {
            throw new RuntimeException("Not authorized to edit this comment");
        }
        
        comment.setText(text);
        comment.setEditedAt(LocalDateTime.now());
        return commentRepository.save(comment);
    }
    
    public void deleteComment(String id, String userId, boolean isAdmin) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
        
        if (!isAdmin && !comment.getUserId().equals(userId)) {
            throw new RuntimeException("Not authorized to delete this comment");
        }
        
        commentRepository.delete(comment);
    }
    
    public void hideComment(String id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
        comment.setHidden(true);
        commentRepository.save(comment);
    }
    
    public CommentResponse convertToResponse(Comment comment) {
        CommentResponse response = new CommentResponse();
        response.setId(comment.getId());
        response.setArticleId(comment.getArticleId());
        response.setUserId(comment.getUserId());
        response.setParentId(comment.getParentId());
        response.setText(comment.getText());
        response.setLikes(comment.getLikes());
        response.setCreatedAt(comment.getCreatedAt());
        response.setEditedAt(comment.getEditedAt());
        response.setHidden(comment.isHidden());
        
        // Fetch username
        Optional<User> user = userRepository.findById(comment.getUserId());
        if (user.isPresent()) {
            response.setUsername(user.get().getUsername());
        } else {
            response.setUsername("Unknown");
        }
        
        // Fetch replies if this is a top-level comment
        if (comment.getParentId() == null) {
            List<CommentResponse> replies = getReplies(comment.getId());
            response.setReplies(replies);
        }
        
        return response;
    }
}

