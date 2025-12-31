package com.sanatan.blog.controller;

import com.sanatan.blog.model.Notification;
import com.sanatan.blog.service.NotificationService;
import com.sanatan.blog.util.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {
    
    @Autowired
    private NotificationService notificationService;
    
    @Autowired
    private AuthUtil authUtil;
    
    @GetMapping
    public ResponseEntity<Page<Notification>> getNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        String userId = authUtil.getUserIdFromAuth(authentication);
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(notificationService.getUserNotifications(userId, pageable));
    }
    
    @PostMapping("/{id}/mark-read")
    public ResponseEntity<Void> markAsRead(@PathVariable String id, Authentication authentication) {
        String userId = authUtil.getUserIdFromAuth(authentication);
        notificationService.markAsRead(id, userId);
        return ResponseEntity.noContent().build();
    }
}

