package com.interviewai.auth.security;

/** The signed-in user, as carried by the JWT and available in controllers. */
public record AuthUser(Long id, String email, String name) {
}
