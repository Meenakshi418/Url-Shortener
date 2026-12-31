package com.urlshortener.url_shortener.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShortUrlResponse {
    
    private long id;

    private String originalUrl;

    private String shortCode;

    private LocalDateTime createdAt;

    private LocalDateTime expiresAt;

    private long clickCount;
}
