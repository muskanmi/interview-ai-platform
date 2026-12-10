package com.interviewai.auth.controller;

import com.interviewai.auth.dto.AuthResponse;
import com.interviewai.auth.dto.ChangePasswordRequest;
import com.interviewai.auth.dto.DeleteAccountRequest;
import com.interviewai.auth.dto.UpdateProfileRequest;
import com.interviewai.auth.dto.LoginRequest;
import com.interviewai.auth.dto.RegisterRequest;
import com.interviewai.auth.dto.UserDTO;
import com.interviewai.auth.security.AuthUser;
import com.interviewai.auth.service.AuthService;
import com.interviewai.interview.service.InterviewService;
import com.interviewai.resume.service.ResumeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final InterviewService interviewService;
    private final ResumeService resumeService;

    public AuthController(
            AuthService authService,
            InterviewService interviewService,
            ResumeService resumeService) {
        this.authService = authService;
        this.interviewService = interviewService;
        this.resumeService = resumeService;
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

    @PutMapping("/me")
    public ResponseEntity<UserDTO> updateProfile(
            @AuthenticationPrincipal AuthUser user,
            @RequestBody @Valid UpdateProfileRequest request) {
        return ResponseEntity.ok(authService.updateName(user.id(), request.name()));
    }

    @PostMapping("/change-password")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal AuthUser user,
            @RequestBody @Valid ChangePasswordRequest request) {
        authService.changePassword(user.id(), request.currentPassword(), request.newPassword());
        return ResponseEntity.noContent().build();
    }

    /** Permanently deletes the account and everything that belongs to it. */
    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteAccount(
            @AuthenticationPrincipal AuthUser user,
            @RequestBody @Valid DeleteAccountRequest request) {

        authService.deleteAccount(user.id(), request.password(), () -> {
            interviewService.deleteAllInterviews(user.id());
            resumeService.deleteAllResumes(user.id());
        });

        return ResponseEntity.noContent().build();
    }
}
