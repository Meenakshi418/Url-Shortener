package com.urlshortener.url_shortener.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import com.urlshortener.url_shortener.dto.UserRequest;
import com.urlshortener.url_shortener.dto.UserResponse;
import com.urlshortener.url_shortener.dto.LoginRequest;
import com.urlshortener.url_shortener.dto.LoginResponse;
import com.urlshortener.url_shortener.entity.User;
import com.urlshortener.url_shortener.Service.UserService;



@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public UserResponse registerUser(@RequestBody @Valid UserRequest request) {
        return userService.registerUser(request);
    }

    @PostMapping("/login")
    public LoginResponse loginUser(@RequestBody @Valid LoginRequest request) {
        return userService.loginUser(request);
    }

}
