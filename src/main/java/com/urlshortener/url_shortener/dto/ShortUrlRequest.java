package com.urlshortener.url_shortener.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShortUrlRequest {
    
    @NotBlank
    private String originalUrl;
}
