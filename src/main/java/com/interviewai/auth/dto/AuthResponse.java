package com.interviewai.auth.dto;

public record AuthResponse(String token, UserDTO user) {
}
