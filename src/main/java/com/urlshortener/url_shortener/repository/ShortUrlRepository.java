package com.urlshortener.url_shortener.repository;

import com.urlshortener.url_shortener.entity.ShortUrl;

import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;

public interface ShortUrlRepository extends JpaRepository<ShortUrl, Long>{
    
    boolean existsByShortCode(String shortCode);

    Optional<ShortUrl> findByShortCode(String shortCode);

    @Modifying
    @Transactional
    @Query("UPDATE ShortUrl u SET u.clickCount = u.clickCount + 1  WHERE u.shortCode = :shortCode")
    int updateClickCount(@Param("shortCode") String shortCode);

    List<ShortUrl> findAllByUser_Email(String email);

    Optional<ShortUrl> findByIdAndUser_Email(Long id, String email);

}
