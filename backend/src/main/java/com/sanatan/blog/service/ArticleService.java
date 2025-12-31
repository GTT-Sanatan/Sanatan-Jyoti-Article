package com.sanatan.blog.service;

import com.sanatan.blog.model.Article;
import com.sanatan.blog.repository.ArticleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ArticleService {
    
    @Autowired
    private ArticleRepository articleRepository;
    
    public Page<Article> getAllArticles(String status, String tag, Pageable pageable) {
        if (tag != null && !tag.isEmpty()) {
            return articleRepository.findByStatusAndTagsContaining(status != null ? status : "PUBLISHED", tag, pageable);
        }
        return articleRepository.findByStatus(status != null ? status : "PUBLISHED", pageable);
    }
    
    public Optional<Article> getArticleBySlug(String slug) {
        return articleRepository.findBySlug(slug);
    }
    
    public Article saveArticle(Article article) {
        return articleRepository.save(article);
    }
    
    public void deleteArticle(String id) {
        articleRepository.deleteById(id);
    }
    
    public void incrementViewsCount(String articleId) {
        try {
            Article article = articleRepository.findById(articleId)
                    .orElse(null);
            if (article != null) {
                article.setViewsCount(article.getViewsCount() + 1);
                articleRepository.save(article);
            }
        } catch (Exception e) {
            // Log error but don't throw - view counting is not critical
            System.err.println("Error incrementing view count: " + e.getMessage());
        }
    }
}

