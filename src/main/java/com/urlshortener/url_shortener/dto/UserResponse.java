package com.urlshortener.url_shortener.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserResponse {

    private long id;

    private String username;

    private String email;

    private LocalDateTime createdAt;
}
