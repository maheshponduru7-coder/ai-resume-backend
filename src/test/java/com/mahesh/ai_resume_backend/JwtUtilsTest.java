package com.mahesh.ai_resume_backend;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.mahesh.ai_resume_backend.security.JwtUtils;
import com.mahesh.ai_resume_backend.security.UserPrincipal;

class JwtUtilsTest {

    private static final String SECRET = "test_secret_key_that_is_at_least_32_characters_long_123456";
    private JwtUtils jwtUtils;

    @BeforeEach
    void setUp() {
        jwtUtils = new JwtUtils(SECRET, 3600000L);
    }

    @Test
    void testGenerateAndValidateToken() {
        UserPrincipal principal = new UserPrincipal(
                1L,
                "testuser",
                "test@example.com",
                "hashedpassword",
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        String token = jwtUtils.generateToken(principal);
        assertNotNull(token);
        assertTrue(jwtUtils.validateToken(token));
        assertEquals("testuser", jwtUtils.getUsernameFromToken(token));
        assertEquals(1L, jwtUtils.getUserIdFromToken(token));
    }

    @Test
    void testInvalidToken() {
        assertFalse(jwtUtils.validateToken("invalid.token.here"));
    }

    @Test
    void testExpiredTokenRejected() throws InterruptedException {
        JwtUtils shortLivedJwt = new JwtUtils(SECRET, 1L);
        UserPrincipal principal = new UserPrincipal(
                2L,
                "expireduser",
                "expired@example.com",
                "hashedpassword",
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        String token = shortLivedJwt.generateToken(principal);
        Thread.sleep(15L);
        assertFalse(shortLivedJwt.validateToken(token));
    }

    @Test
    void testTamperedSignatureRejected() {
        JwtUtils otherJwt = new JwtUtils("completely_different_secret_key_with_enough_length_999999", 3600000L);
        UserPrincipal principal = new UserPrincipal(
                3L,
                "alice",
                "alice@example.com",
                "hashedpassword",
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        String foreignToken = otherJwt.generateToken(principal);
        assertFalse(jwtUtils.validateToken(foreignToken));
    }

    @Test
    void testRejectsInvalidConfiguration() {
        assertThrows(IllegalStateException.class, () -> new JwtUtils("  ", 3600000L));
        assertThrows(IllegalStateException.class, () -> new JwtUtils(SECRET, 0L));
        assertThrows(IllegalStateException.class, () -> new JwtUtils(SECRET, -100L));
    }
}
