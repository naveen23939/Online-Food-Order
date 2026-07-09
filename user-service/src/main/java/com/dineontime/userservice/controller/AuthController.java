package com.dineontime.userservice.controller;

import com.dineontime.userservice.dto.AuthResponse;
import com.dineontime.userservice.dto.LoginRequest;
import com.dineontime.userservice.dto.RegisterRequest;
import com.dineontime.userservice.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Simplified single-step registration (no OTP step) to keep this demo
     * lean — DineOnTime's production flow used send-otp / verify-otp; wire
     * that back in later with EmailOtpService if you want it here too.
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/health")
    public String health() {
        return "user-service is up";
    }
}
