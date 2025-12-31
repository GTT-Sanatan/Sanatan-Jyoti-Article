package com.sanatan.blog.dto;

import lombok.Data;

@Data
public class ViewRequest {
    private String anonId; // UUID from client for anonymous tracking
}

