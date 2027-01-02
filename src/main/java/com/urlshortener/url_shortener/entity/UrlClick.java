package com.urlshortener.url_shortener.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;

@Entity
@Getter
@Setter
@Table(
    name = "url_clicks",
    indexes = {
        @Index(name = "idx_click_url_date",
               columnList = "short_url_id, clicked_at")
    }
)

public class UrlClick {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime clickedAt;

    @ManyToOne
    @JoinColumn(name = "short_url_id", nullable = false)
    private ShortUrl shortUrl;


}


