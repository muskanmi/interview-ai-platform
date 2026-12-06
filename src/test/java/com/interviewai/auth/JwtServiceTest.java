package com.interviewai.auth;

import com.interviewai.auth.entity.User;
import com.interviewai.auth.security.AuthUser;
import com.interviewai.auth.security.JwtService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET = "0123456789-0123456789-0123456789-ab";

    private static User user() {
        return User.builder().id(7L).name("Muskan").email("m@example.com").build();
    }

    @Test
    void roundTripsTheUser() {
        JwtService service = new JwtService(SECRET, 60);

        Optional<AuthUser> parsed = service.parse(service.generateToken(user()));

        assertThat(parsed).contains(new AuthUser(7L, "m@example.com", "Muskan"));
    }

    @Test
    void rejectsTokensSignedWithAnotherSecret() {
        String token = new JwtService("another-secret-another-secret-another", 60).generateToken(user());

        assertThat(new JwtService(SECRET, 60).parse(token)).isEmpty();
    }

    @Test
    void rejectsExpiredTokens() {
        JwtService service = new JwtService(SECRET, -1);

        assertThat(service.parse(service.generateToken(user()))).isEmpty();
    }

    @Test
    void rejectsGarbage() {
        assertThat(new JwtService(SECRET, 60).parse("not-a-token")).isEmpty();
    }

    @Test
    void rejectsShortSecrets() {
        assertThatThrownBy(() -> new JwtService("too-short", 60))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void blankSecretFallsBackToARandomOne() {
        JwtService service = new JwtService("", 60);

        assertThat(service.parse(service.generateToken(user()))).isPresent();
    }
}
