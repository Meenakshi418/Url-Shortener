package com.urlshortener.url_shortener.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.urlshortener.url_shortener.Service.ShortUrlService;
import com.urlshortener.url_shortener.dto.ShortUrlRequest;
import com.urlshortener.url_shortener.entity.ShortUrl;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;


@RestController
@RequestMapping("/api/urls")
public class ShortUrlController {
    
    private final ShortUrlService shortUrlService;

    public ShortUrlController( ShortUrlService shortUrlService){
        this.shortUrlService = shortUrlService;
    }

    @PostMapping("/shorten")
    public ShortUrl shortenUrl(@RequestBody @Valid ShortUrlRequest request, @AuthenticationPrincipal UserDetails userDetails) {
        
        return shortUrlService.createShortUrl(request.getOriginalUrl(), userDetails.getUsername()) ;
    }
    
}
