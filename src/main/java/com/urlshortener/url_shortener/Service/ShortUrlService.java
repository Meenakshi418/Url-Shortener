package com.urlshortener.url_shortener.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.urlshortener.url_shortener.entity.ShortUrl;
import com.urlshortener.url_shortener.entity.User;
import com.urlshortener.url_shortener.repository.ShortUrlRepository;
import com.urlshortener.url_shortener.repository.UserRepository;

@Service
public class ShortUrlService {

    private final ShortUrlRepository shortUrlRepository;
    private final UserRepository userRepository;

    private final SecureRandom random = new SecureRandom();

    private static final String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    public ShortUrlService(ShortUrlRepository shortUrlRepository, UserRepository userRepository){
        this.shortUrlRepository = shortUrlRepository;
        this.userRepository = userRepository;
    }

    public ShortUrl createShortUrl(String originalUrl, User user) {
        
        String shortCode;

        do {
            shortCode = generateShortCode();
        } while(shortUrlRepository.existsByShortCode(shortCode));

        ShortUrl shortUrl = new ShortUrl();

        shortUrl.setOriginalUrl(originalUrl);
        shortUrl.setShortCode(shortCode);
        shortUrl.setCreatedAt(LocalDateTime.now());
        shortUrl.setUser(user);

        return shortUrlRepository.save(shortUrl);
    }


    private String generateShortCode() {
        StringBuilder code = new StringBuilder();

        for (int i = 0; i < 7 ; i++) {
            int index = random.nextInt(characters.length());
            code.append(characters.charAt(index));
        }
        return code.toString();
    }


    public User getUserById(Long userId) {
        return userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found by id : " + userId));
    }


    public ShortUrl createShortUrl(String originalUrl, String email) {
        User user = userRepository.findByEmail(email);
        if (user == null ){
            throw new RuntimeException("Authenticated user is not found");
        }

        String shortCode;

        do {
            shortCode = generateShortCode();
        } while(shortUrlRepository.existsByShortCode(shortCode));
        

        ShortUrl shortUrl = new ShortUrl();

        shortUrl.setOriginalUrl(originalUrl);
        shortUrl.setShortCode(shortCode);
        shortUrl.setCreatedAt(LocalDateTime.now());
        shortUrl.setUser(user);

        return shortUrlRepository.save(shortUrl);
    }

    public String getOriginalUrl(String shortCode){

        
        ShortUrl shortUrl = shortUrlRepository
        .findByShortCode(shortCode)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "URL not found"
        ));

        return shortUrl.getOriginalUrl();
        
    }
}
