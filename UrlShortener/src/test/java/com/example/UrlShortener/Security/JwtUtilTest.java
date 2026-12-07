package com.example.UrlShortener.Security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    private static final String SECRET = "a3f8c2d1e4b7906f5a2c8d3e1f4b7a09c2d5e8f1a4b7c0d3e6f9a2b5c8d1e4f";

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", SECRET);
        ReflectionTestUtils.setField(jwtUtil, "expiration", 86400000L);
    }

    @Test
    void generateToken_returnsNonNullToken() {
        String token = jwtUtil.generateToken("testuser", "user");
        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void extractUserName_returnsCorrectUsername() {
        String token = jwtUtil.generateToken("testuser", "user");
        assertEquals("testuser", jwtUtil.extractUserName(token));
    }

    @Test
    void extractRole_returnsCorrectRole() {
        String token = jwtUtil.generateToken("testuser", "admin");
        assertEquals("admin", jwtUtil.extractRole(token));
    }

    @Test
    void isTokenValid_trueForFreshToken() {
        String token = jwtUtil.generateToken("testuser", "user");
        assertTrue(jwtUtil.isTokenValid(token));
    }

    @Test
    void isTokenValid_falseForExpiredToken() throws InterruptedException {
        ReflectionTestUtils.setField(jwtUtil, "expiration", 1L);
        String token = jwtUtil.generateToken("testuser", "user");
        Thread.sleep(10);
        assertFalse(jwtUtil.isTokenValid(token));
    }
}
