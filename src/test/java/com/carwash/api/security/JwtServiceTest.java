package com.carwash.api.security;

import com.carwash.api.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.util.ReflectionTestUtils;

import java.security.SecureRandom;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {
    private final JwtService jwt = new JwtService();
    private final User user = User.builder().id(1L).email("user@example.test").isActive(true).build();

    @BeforeEach
    void configure() {
        byte[] secret = new byte[32];
        new SecureRandom().nextBytes(secret);
        ReflectionTestUtils.setField(jwt, "secretKey", Base64.getEncoder().encodeToString(secret));
        ReflectionTestUtils.setField(jwt, "accessTokenExpiration", 60000L);
        ReflectionTestUtils.setField(jwt, "refreshTokenExpiration", 120000L);
    }

    @Test
    void tokensHaveSeparatePurposes() {
        String access = jwt.generateAccessToken(user);
        String refresh = jwt.generateRefreshToken(user);
        jwt.checkSession(jwt.parse(access, "access"), user);
        jwt.checkSession(jwt.parse(refresh, "refresh"), user);
        assertThrows(BadCredentialsException.class, () -> jwt.parse(refresh, "access"));
        assertThrows(BadCredentialsException.class, () -> jwt.parse(access, "refresh"));
    }

    @Test
    void disabledOrRevokedAccountsCannotResumeSessions() {
        var claims = jwt.parse(jwt.generateRefreshToken(user), "refresh");
        user.setActive(false);
        assertThrows(BadCredentialsException.class, () -> jwt.checkSession(claims, user));
        user.setActive(true);
        user.revokeSessions();
        assertThrows(BadCredentialsException.class, () -> jwt.checkSession(claims, user));
    }
}
