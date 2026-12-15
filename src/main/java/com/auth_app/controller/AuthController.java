package com.auth_app.controller;

import com.auth_app.dto.LoginRequest;
import com.auth_app.dto.LoginResponse;
import com.auth_app.dto.RegisterRequest;
import com.auth_app.dto.UserResponse;
import com.auth_app.security.jwt.JwtUtils;
import com.auth_app.service.AuthService;
import com.auth_app.service.impl.TokenBlackListService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/api/auth")
@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    private final TokenBlackListService tokenBlacklistService;

    private final JwtUtils jwtUtils;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(
                authService.login(request)
        );
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(authService.register(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout( @RequestHeader("Authorization") String authorization) {
        String token = authorization.substring(7);
        long expiration = jwtUtils
                .getExpirationDate(token)
                .getTime();
        tokenBlacklistService.addTokenToBlackList(token, expiration);
        SecurityContextHolder.clearContext();

        return ResponseEntity.noContent().build();
    }
}