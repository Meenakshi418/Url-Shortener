package com.urlshortener.url_shortener.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.urlshortener.url_shortener.Service.ShortUrlService;
import com.urlshortener.url_shortener.dto.ShortUrlRequest;
import com.urlshortener.url_shortener.dto.ShortUrlResponse;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.servlet.view.RedirectView;



@RestController
@RequestMapping("/api/urls")
public class ShortUrlController {
    
    private final ShortUrlService shortUrlService;

    public ShortUrlController( ShortUrlService shortUrlService){
        this.shortUrlService = shortUrlService;
    }

    @PostMapping("/shorten")
    public ShortUrlResponse shortenUrl(@RequestBody @Valid ShortUrlRequest request, @AuthenticationPrincipal UserDetails userDetails) {
        
        return shortUrlService.createShortUrl(request.getOriginalUrl(), request.getExpiresAt(), request.getCustomAlias(), userDetails.getUsername()) ;
    }
    

    @GetMapping("/{shortCode}")
    public RedirectView redirectUrl(@PathVariable String shortCode) {

        String originalUrl = shortUrlService.getOriginalUrl(shortCode);
        return new RedirectView(originalUrl);
    }
    
}
