package com.sanatan.blog.repository;

import com.sanatan.blog.model.Like;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LikeRepository extends MongoRepository<Like, String> {
    Optional<Like> findByTargetTypeAndTargetIdAndUserId(String targetType, String targetId, String userId);
    long countByTargetTypeAndTargetId(String targetType, String targetId);
}

