package com.urlshortener.url_shortener.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShortUrlRequest {
    
    @NotBlank
    private String originalUrl;

    private LocalDateTime expiresAt;

    @Pattern(
        regexp = "^[a-zA-Z0-9_-]+$",
        message = "Only letters, numbers, hyphens (-), and underscores (_) are allowed"
    )
    @Size(min = 3, max = 30, message = "Custom alias must be between 3 and 30 characters")
    private String customAlias;
}
