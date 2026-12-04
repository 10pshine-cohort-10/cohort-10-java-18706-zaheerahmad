package com.example.Contact.Management.System.Backend.service;

import com.example.Contact.Management.System.Backend.config.JwtConfig;
import com.example.Contact.Management.System.Backend.entity.User;
import com.example.Contact.Management.System.Backend.services.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private static final String SECRET = "a-test-secret-that-is-at-least-32-bytes!!";

    private final JwtConfig config = new JwtConfig(SECRET);
    private final JwtService jwtService = new JwtService(config.jwtEncoder(), 60);

    @Test
    void generatedTokenCarriesUserIdAndExpiry() {
        User user = new User();
        ReflectionTestUtils.setField(user, "id", 42L);

        Jwt jwt = config.jwtDecoder().decode(jwtService.generateToken(user));

        assertEquals("42", jwt.getSubject());
        assertEquals(3600, jwt.getExpiresAt().getEpochSecond() - jwt.getIssuedAt().getEpochSecond());
    }

    @Test
    void tokenSignedWithOtherSecretIsRejected() {
        User user = new User();
        ReflectionTestUtils.setField(user, "id", 42L);
        String token = jwtService.generateToken(user);

        JwtConfig otherConfig = new JwtConfig("a-different-secret-that-is-32-bytes-long!!");

        assertThrows(JwtException.class, () -> otherConfig.jwtDecoder().decode(token));
    }

    @Test
    void shortSecretIsRejected() {
        assertThrows(IllegalStateException.class, () -> new JwtConfig("too-short"));
    }
}