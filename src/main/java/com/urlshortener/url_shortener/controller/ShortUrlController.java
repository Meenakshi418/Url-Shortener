package com.urlshortener.url_shortener.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.urlshortener.url_shortener.Service.ShortUrlService;
import com.urlshortener.url_shortener.dto.ClickHistoryResponse;
import com.urlshortener.url_shortener.dto.DailyClickStatsResponse;
import com.urlshortener.url_shortener.dto.ShortUrlRequest;
import com.urlshortener.url_shortener.dto.ShortUrlResponse;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.servlet.view.RedirectView;

import java.util.List;


@RestController
@RequestMapping("/api/urls")
public class ShortUrlController {
    
    private final ShortUrlService shortUrlService;

    public ShortUrlController( ShortUrlService shortUrlService){
        this.shortUrlService = shortUrlService;
    }

    @PostMapping("/shorten")
    public ShortUrlResponse shortenUrl(
        @RequestBody @Valid ShortUrlRequest request,
        @AuthenticationPrincipal UserDetails userDetails) {
        
        return shortUrlService.createShortUrl(
            request.getOriginalUrl(), 
            request.getExpiresAt(), 
            request.getCustomAlias(), 
            userDetails.getUsername()
        ) ;
    }
    

    @GetMapping("/{shortCode}")
    public RedirectView redirectUrl(@PathVariable String shortCode) {

        String originalUrl = shortUrlService.getOriginalUrl(shortCode);
        return new RedirectView(originalUrl);
    }

    @GetMapping("/my")
    public List<ShortUrlResponse> getMyUrls(
        @AuthenticationPrincipal UserDetails userDetails) {

        return shortUrlService.getMyUrls(userDetails.getUsername());
    }
    

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMyUrl(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        shortUrlService.deleteMyUrl(id, userDetails.getUsername());

        return ResponseEntity.noContent().build();
    }

    @GetMapping("analytics/{id}")
    public ResponseEntity<ShortUrlResponse> getUrlAnalytics(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        ShortUrlResponse response = shortUrlService.getUrlAnalytics(
                id, userDetails.getUsername()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/analytics/{id}/clicks")
    public ResponseEntity<List<ClickHistoryResponse>> getClickHistory(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                shortUrlService.getClickHistory(id, userDetails.getUsername())
        );
    }


    @GetMapping("/analytics/{id}/daily")
    public ResponseEntity<List<DailyClickStatsResponse>> getDailyClickStats(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                shortUrlService.getDailyClickStats(
                        id, userDetails.getUsername()
                )
        );
    }
    
}
