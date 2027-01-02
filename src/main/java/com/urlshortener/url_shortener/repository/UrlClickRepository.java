package com.urlshortener.url_shortener.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.urlshortener.url_shortener.entity.UrlClick;

public interface UrlClickRepository extends JpaRepository<UrlClick, Long>{
    List<UrlClick> findAllByShortUrl_IdOrderByClickedAtDesc(Long shortUrlId);
}
