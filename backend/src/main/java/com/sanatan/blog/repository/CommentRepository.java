package com.sanatan.blog.repository;

import com.sanatan.blog.model.Comment;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends MongoRepository<Comment, String> {
    List<Comment> findByArticleIdAndParentIdIsNullAndIsHiddenFalseOrderByCreatedAtDesc(String articleId);
    List<Comment> findByParentIdOrderByCreatedAtAsc(String parentId);
    List<Comment> findByArticleId(String articleId);
    long countByArticleId(String articleId);
}

