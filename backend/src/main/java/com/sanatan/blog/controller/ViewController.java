package com.sanatan.blog.controller;

import com.sanatan.blog.dto.ViewRequest;
import com.sanatan.blog.service.ViewService;
import com.sanatan.blog.util.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/articles")
@CrossOrigin(origins = "*")
public class ViewController {
    
    @Autowired
    private ViewService viewService;
    
    @Autowired
    private AuthUtil authUtil;
    
    @PostMapping("/{id}/view")
    public ResponseEntity<Map<String, String>> recordView(
            @PathVariable String id,
            @RequestBody(required = false) ViewRequest request,
            HttpServletRequest httpRequest,
            Authentication authentication) {
        
        String userId = authentication != null ? authUtil.getUserIdFromAuth(authentication) : null;
        String ipAddress = getClientIpAddress(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        
        viewService.recordView(id, userId, ipAddress, userAgent);
        return ResponseEntity.ok(Map.of("status", "recorded"));
    }
    
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}

