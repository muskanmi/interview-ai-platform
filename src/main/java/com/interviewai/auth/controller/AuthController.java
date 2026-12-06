package com.interviewai.auth.controller;

import com.interviewai.auth.dto.AuthResponse;
import com.interviewai.auth.dto.LoginRequest;
import com.interviewai.auth.dto.RegisterRequest;
import com.interviewai.auth.dto.UserDTO;
import com.interviewai.auth.security.AuthUser;
import com.interviewai.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody @Valid RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody @Valid LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<UserDTO> me(@AuthenticationPrincipal AuthUser user) {
        return ResponseEntity.ok(authService.currentUser(user.id()));
    }
}
