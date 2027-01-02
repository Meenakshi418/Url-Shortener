package com.urlshortener.url_shortener.Service;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.TreeMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.urlshortener.url_shortener.dto.ClickHistoryResponse;
import com.urlshortener.url_shortener.dto.DailyClickStatsResponse;
import com.urlshortener.url_shortener.dto.ShortUrlResponse;
import com.urlshortener.url_shortener.entity.ShortUrl;
import com.urlshortener.url_shortener.entity.UrlClick;
import com.urlshortener.url_shortener.entity.User;
import com.urlshortener.url_shortener.repository.ShortUrlRepository;
import com.urlshortener.url_shortener.repository.UrlClickRepository;
import com.urlshortener.url_shortener.repository.UserRepository;

@Service
public class ShortUrlService {

    private final ShortUrlRepository shortUrlRepository;
    private final UserRepository userRepository;
    private final UrlClickRepository urlClickRepository;

    private final SecureRandom random = new SecureRandom();

    private static final String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    public ShortUrlService(ShortUrlRepository shortUrlRepository, UserRepository userRepository,
    UrlClickRepository urlClickRepository
    ){
        this.shortUrlRepository = shortUrlRepository;
        this.userRepository = userRepository;
        this.urlClickRepository = urlClickRepository;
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


    public ShortUrlResponse createShortUrl(String originalUrl,LocalDateTime expiresAt,String customAlias, String email) {
        User user = userRepository.findByEmail(email);
        if (user == null ){
            throw new RuntimeException("Authenticated user is not found");
        }

        if (expiresAt != null && !expiresAt.isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Expiry time must be in the future"
            );
        }
        String shortCode;

        if(customAlias == null){
            do {
                shortCode = generateShortCode();
            } while(shortUrlRepository.existsByShortCode(shortCode));

        } else {
            if (shortUrlRepository.existsByShortCode(customAlias)){
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Custom alias is already taken"
                );
            }

            shortCode = customAlias;
        }
        

        ShortUrl shortUrl = new ShortUrl();

        shortUrl.setOriginalUrl(originalUrl);
        shortUrl.setShortCode(shortCode);
        shortUrl.setCreatedAt(LocalDateTime.now());
        shortUrl.setExpiresAt(expiresAt);
        shortUrl.setUser(user);

        ShortUrl savedUrl = shortUrlRepository.save(shortUrl);

        ShortUrlResponse response = new ShortUrlResponse();

        response.setId(savedUrl.getId());
        response.setOriginalUrl(savedUrl.getOriginalUrl());
        response.setShortCode(savedUrl.getShortCode());
        response.setCreatedAt(savedUrl.getCreatedAt());
        response.setExpiresAt(savedUrl.getExpiresAt());
        response.setClickCount(savedUrl.getClickCount());

        return response;
    }


    public String getOriginalUrl(String shortCode){

        ShortUrl shortUrl = shortUrlRepository
        .findByShortCode(shortCode)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "URL not found"
        ));

        LocalDateTime expiresAt = shortUrl.getExpiresAt();

        if (expiresAt != null && LocalDateTime.now().isAfter(expiresAt)) {
            throw new ResponseStatusException(
                HttpStatus.GONE, "This URL has expired"
            );
        }

        shortUrlRepository.updateClickCount(shortCode);

        UrlClick click = new UrlClick();
        click.setShortUrl(shortUrl);
        click.setClickedAt(LocalDateTime.now());

        urlClickRepository.save(click);
        return shortUrl.getOriginalUrl();
    }


    public List<ShortUrlResponse> getMyUrls(String email) {
        List<ShortUrl> urls = shortUrlRepository.findAllByUser_Email(email);

        return urls.stream() 
                .map(url -> {
                    ShortUrlResponse response = new ShortUrlResponse();

                    response.setId(url.getId());
                    response.setOriginalUrl(url.getOriginalUrl());
                    response.setShortCode(url.getShortCode());
                    response.setCreatedAt(url.getCreatedAt());
                    response.setExpiresAt(url.getExpiresAt());
                    response.setClickCount(url.getClickCount());

                    return response;
                })
                .toList();
    }


    public void deleteMyUrl(Long id, String email) {
        ShortUrl shorturl = shortUrlRepository
                .findByIdAndUser_Email(id, email)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Url not Found"
                ));

        shortUrlRepository.delete(shorturl);
    }


    public ShortUrlResponse getUrlAnalytics(Long id, String email) {

        ShortUrl url = shortUrlRepository
                .findByIdAndUser_Email(id, email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "URL not found"
                ));

        ShortUrlResponse response = new ShortUrlResponse();
        response.setId(url.getId());
        response.setOriginalUrl(url.getOriginalUrl());
        response.setShortCode(url.getShortCode());
        response.setClickCount(url.getClickCount());
        response.setCreatedAt(url.getCreatedAt());
        response.setExpiresAt(url.getExpiresAt());

        return response;
    }

    
    public List<ClickHistoryResponse> getClickHistory(Long id, String email) {

        shortUrlRepository.findByIdAndUser_Email(id, email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "URL not found"
                ));

        return urlClickRepository
                .findAllByShortUrl_IdOrderByClickedAtDesc(id)
                .stream()
                .map(click -> {
                    ClickHistoryResponse response = new ClickHistoryResponse();
                    response.setId(click.getId());
                    response.setClickedAt(click.getClickedAt());
                    return response;
                })
                .toList();
    }


    public List<DailyClickStatsResponse> getDailyClickStats(Long id, String email) {

        shortUrlRepository.findByIdAndUser_Email(id, email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "URL not found"
                ));

        Map<LocalDate, Long> dailyClicks = urlClickRepository
                .findAllByShortUrl_IdOrderByClickedAtDesc(id)
                .stream()
                .collect(Collectors.groupingBy(
                        click -> click.getClickedAt().toLocalDate(),
                        TreeMap::new,
                        Collectors.counting()
                ));

        return dailyClicks.entrySet().stream()
                .map(entry -> new DailyClickStatsResponse(
                        entry.getKey(), entry.getValue()
                ))
                .toList();
    }
}
