package com.sanatan.blog.repository;

import com.sanatan.blog.model.Article;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ArticleRepository extends MongoRepository<Article, String> {
    Optional<Article> findBySlug(String slug);
    Page<Article> findByStatus(String status, Pageable pageable);
    Page<Article> findByStatusAndTagsContaining(String status, String tag, Pageable pageable);
}

