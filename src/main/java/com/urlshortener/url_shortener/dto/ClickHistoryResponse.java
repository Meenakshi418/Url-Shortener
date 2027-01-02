package com.urlshortener.url_shortener.dto;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClickHistoryResponse {
    private Long id;
    private LocalDateTime clickedAt;
}
