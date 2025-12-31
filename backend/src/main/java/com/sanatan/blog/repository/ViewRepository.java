package com.sanatan.blog.repository;

import com.sanatan.blog.model.View;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface ViewRepository extends MongoRepository<View, String> {
    Optional<View> findByArticleIdAndIpHashAndSeenAtAfter(String articleId, String ipHash, LocalDateTime after);
    Optional<View> findByArticleIdAndUserIdAndSeenAtAfter(String articleId, String userId, LocalDateTime after);
    long countByArticleId(String articleId);
}

