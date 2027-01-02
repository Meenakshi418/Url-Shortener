
package com.urlshortener.url_shortener.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.urlshortener.url_shortener.entity.User;
import com.urlshortener.url_shortener.entity.ShortUrl;
import com.urlshortener.url_shortener.entity.UrlClick;

import com.urlshortener.url_shortener.dto.ShortUrlResponse;

import com.urlshortener.url_shortener.repository.UserRepository;
import com.urlshortener.url_shortener.repository.ShortUrlRepository;
import com.urlshortener.url_shortener.repository.UrlClickRepository;

import com.urlshortener.url_shortener.Service.ShortUrlService;

@ExtendWith(MockitoExtension.class)
class ShortUrlServiceTest {

    @Mock
    private ShortUrlRepository shortUrlRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UrlClickRepository urlClickRepository;

    @InjectMocks
    private ShortUrlService shortUrlService;

    @Test
    void shouldCreateShortUrlSuccessfully() {

        User user = new User();
        user.setEmail("test@example.com");

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(user);

        when(shortUrlRepository.existsByShortCode(anyString()))
                .thenReturn(false);

        when(shortUrlRepository.save(any(ShortUrl.class)))
                .thenAnswer(invocation -> {
                    ShortUrl savedUrl = invocation.getArgument(0);
                    savedUrl.setId(1L);
                    return savedUrl;
                });

        ShortUrlResponse response = shortUrlService.createShortUrl(
                "https://www.google.com",
                null,
                null,
                "test@example.com"
        );

        assertNotNull(response);
        assertEquals("https://www.google.com", response.getOriginalUrl());
        assertNotNull(response.getShortCode());
        assertEquals(7, response.getShortCode().length());

        verify(shortUrlRepository).save(any(ShortUrl.class));
    }

    @Test
    void shouldRejectPastExpiryDate() {

        User user = new User();
        user.setEmail("test@example.com");

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(user);

        LocalDateTime pastDate = LocalDateTime.now().minusDays(1);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> shortUrlService.createShortUrl(
                        "https://www.google.com",
                        pastDate,
                        null,
                        "test@example.com"
                )
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(shortUrlRepository, never()).save(any(ShortUrl.class));
    }

    @Test
    void shouldRejectDuplicateCustomAlias() {

        User user = new User();
        user.setEmail("test@example.com");

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(user);

        when(shortUrlRepository.existsByShortCode("my-google"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> shortUrlService.createShortUrl(
                        "https://www.google.com",
                        null,
                        "my-google",
                        "test@example.com"
                )
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(shortUrlRepository, never()).save(any(ShortUrl.class));
    }

    @Test
    void shouldThrowNotFoundForInvalidShortCode() {

        when(shortUrlRepository.findByShortCode("invalid"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> shortUrlService.getOriginalUrl("invalid")
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(shortUrlRepository, never()).updateClickCount("invalid");
    }

    @Test
    void shouldRejectExpiredUrl() {

        ShortUrl shortUrl = new ShortUrl();
        shortUrl.setShortCode("expired123");
        shortUrl.setOriginalUrl("https://www.google.com");
        shortUrl.setExpiresAt(LocalDateTime.now().minusDays(1));

        when(shortUrlRepository.findByShortCode("expired123"))
                .thenReturn(Optional.of(shortUrl));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> shortUrlService.getOriginalUrl("expired123")
        );

        assertEquals(HttpStatus.GONE, exception.getStatusCode());

        verify(shortUrlRepository, never()).updateClickCount("expired123");
        verify(urlClickRepository, never()).save(any(UrlClick.class));
    }

    @Test
    void shouldRedirectAndRecordClickSuccessfully() {

        ShortUrl shortUrl = new ShortUrl();
        shortUrl.setId(1L);
        shortUrl.setShortCode("google123");
        shortUrl.setOriginalUrl("https://www.google.com");
        shortUrl.setExpiresAt(null);

        when(shortUrlRepository.findByShortCode("google123"))
                .thenReturn(Optional.of(shortUrl));

        when(shortUrlRepository.updateClickCount("google123"))
                .thenReturn(1);

        String originalUrl = shortUrlService.getOriginalUrl("google123");

        assertEquals("https://www.google.com", originalUrl);

        verify(shortUrlRepository).updateClickCount("google123");
        verify(urlClickRepository).save(any(UrlClick.class));
    }
}