package com.interviewai.auth.service;

import com.interviewai.auth.dto.AuthResponse;
import com.interviewai.auth.dto.LoginRequest;
import com.interviewai.auth.dto.RegisterRequest;
import com.interviewai.auth.dto.UserDTO;
import com.interviewai.auth.entity.User;
import com.interviewai.auth.repository.UserRepository;
import com.interviewai.auth.security.JwtService;
import com.interviewai.common.error.ConflictException;
import com.interviewai.common.error.ResourceNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {

        String email = normalizeEmail(request.email());

        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("An account with this email already exists");
        }

        User user = userRepository.save(User.builder()
                .name(request.name().trim())
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .createdAt(LocalDateTime.now())
                .build());

        return toResponse(user);
    }

    public AuthResponse login(LoginRequest request) {

        // Same error for "no such user" and "wrong password" so the API does
        // not reveal which emails are registered.
        User user = userRepository.findByEmail(normalizeEmail(request.email()))
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        return toResponse(user);
    }

    public UserDTO currentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return new UserDTO(user.getId(), user.getName(), user.getEmail());
    }

    private AuthResponse toResponse(User user) {
        return new AuthResponse(
                jwtService.generateToken(user),
                new UserDTO(user.getId(), user.getName(), user.getEmail()));
    }

    private static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}
