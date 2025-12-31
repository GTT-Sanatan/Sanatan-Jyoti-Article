package com.sanatan.blog.service;

import com.sanatan.blog.model.Article;
import com.sanatan.blog.model.Comment;
import com.sanatan.blog.model.Like;
import com.sanatan.blog.repository.ArticleRepository;
import com.sanatan.blog.repository.CommentRepository;
import com.sanatan.blog.repository.LikeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class LikeService {
    
    @Autowired
    private LikeRepository likeRepository;
    
    @Autowired
    private ArticleRepository articleRepository;
    
    @Autowired
    private CommentRepository commentRepository;
    
    @Transactional
    public boolean toggleLike(String targetType, String targetId, String userId) {
        Optional<Like> existingLike = likeRepository.findByTargetTypeAndTargetIdAndUserId(targetType, targetId, userId);
        
        if (existingLike.isPresent()) {
            // Unlike
            likeRepository.delete(existingLike.get());
            updateLikeCount(targetType, targetId, -1);
            return false;
        } else {
            // Like
            Like like = new Like();
            like.setTargetType(targetType);
            like.setTargetId(targetId);
            like.setUserId(userId);
            like.setCreatedAt(LocalDateTime.now());
            likeRepository.save(like);
            updateLikeCount(targetType, targetId, 1);
            return true;
        }
    }
    
    private void updateLikeCount(String targetType, String targetId, int delta) {
        if ("ARTICLE".equals(targetType)) {
            Article article = articleRepository.findById(targetId)
                    .orElseThrow(() -> new RuntimeException("Article not found"));
            article.setLikesCount(Math.max(0, article.getLikesCount() + delta));
            articleRepository.save(article);
        }
        // Comments are handled by toggleCommentLike method
    }
    
    @Transactional
    public boolean toggleCommentLike(String commentId, String userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
        
        Optional<Like> existingLike = likeRepository.findByTargetTypeAndTargetIdAndUserId("COMMENT", commentId, userId);
        
        if (existingLike.isPresent()) {
            // Unlike - remove from likes collection and comment's likes array
            likeRepository.delete(existingLike.get());
            comment.getLikes().remove(userId);
            commentRepository.save(comment);
            return false;
        } else {
            // Like - add to likes collection and comment's likes array
            Like like = new Like();
            like.setTargetType("COMMENT");
            like.setTargetId(commentId);
            like.setUserId(userId);
            like.setCreatedAt(LocalDateTime.now());
            likeRepository.save(like);
            
            if (!comment.getLikes().contains(userId)) {
                comment.getLikes().add(userId);
            }
            commentRepository.save(comment);
            return true;
        }
    }
    
    public boolean hasUserLiked(String targetType, String targetId, String userId) {
        return likeRepository.findByTargetTypeAndTargetIdAndUserId(targetType, targetId, userId).isPresent();
    }
}

