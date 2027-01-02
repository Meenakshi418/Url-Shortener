package com.urlshortener.url_shortener.dto;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DailyClickStatsResponse {
    private LocalDate date;
    private long clicks;

    public DailyClickStatsResponse(LocalDate date, long clicks) {
        this.date = date;
        this.clicks = clicks;
    }
}