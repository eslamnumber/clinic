package com.psychiatric.Auth.controller;

import com.psychiatric.Auth.dto.AuthResponse;
import com.psychiatric.Auth.dto.LoginRequest;
import com.psychiatric.Auth.dto.RegisterRequest;
import com.psychiatric.Auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<com.psychiatric.Auth.dto.UserResponse> getUserById(@PathVariable Long userId) {
        com.psychiatric.Auth.dto.UserResponse response = authService.getUserById(userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/users/{userId}/exists")
    public ResponseEntity<Boolean> userExists(@PathVariable Long userId) {
        Boolean exists = authService.userExists(userId);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Auth Service is running");
    }
}

