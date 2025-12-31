package com.sanatan.blog.service;

import com.sanatan.blog.model.View;
import com.sanatan.blog.repository.ViewRepository;
import com.sanatan.blog.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class ViewService {
    
    @Autowired
    private ViewRepository viewRepository;
    
    @Autowired
    private ArticleService articleService;
    
    public void recordView(String articleId, String userId, String ipAddress, String userAgent) {
        // Check for unique view (within last 24 hours)
        LocalDateTime twentyFourHoursAgo = LocalDateTime.now().minusHours(24);
        String ipHash = hashIp(ipAddress);
        
        Optional<View> existingView;
        if (userId != null) {
            existingView = viewRepository.findByArticleIdAndUserIdAndSeenAtAfter(articleId, userId, twentyFourHoursAgo);
        } else {
            existingView = viewRepository.findByArticleIdAndIpHashAndSeenAtAfter(articleId, ipHash, twentyFourHoursAgo);
        }
        
        if (existingView.isEmpty()) {
            try {
                View view = new View();
                view.setArticleId(articleId);
                view.setUserId(userId);
                view.setIpHash(ipHash);
                view.setUserAgent(userAgent);
                view.setSeenAt(LocalDateTime.now());
                viewRepository.save(view);
                
                // Increment article view count
                articleService.incrementViewsCount(articleId);
            } catch (Exception e) {
                // Log error but don't fail the request
                System.err.println("Error recording view: " + e.getMessage());
            }
        }
    }
    
    private String hashIp(String ip) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(ip.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            return ip; // Fallback to plain IP if hashing fails
        }
    }
}

