package com.jobportal.jobportal.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        // Test ke liye alag secret (kam se kam 32 akshar), 1 ghanta expiry
        jwtUtil = new JwtUtil("test-secret-key-for-junit-tests-1234567890", 3600000L);
    }

    @Test
    void generatedToken_isValid_andContainsEmail() {
        String token = jwtUtil.generateToken("ashfaq@gmail.com", "CANDIDATE");

        assertTrue(jwtUtil.isTokenValid(token));
        assertEquals("ashfaq@gmail.com", jwtUtil.extractEmail(token));
    }

    @Test
    void tamperedToken_isInvalid() {
        String token = jwtUtil.generateToken("ashfaq@gmail.com", "CANDIDATE");
        String tampered = token.substring(0, token.length() - 2) + "xx";

        assertFalse(jwtUtil.isTokenValid(tampered));
    }

    @Test
    void randomText_isInvalid() {
        assertFalse(jwtUtil.isTokenValid("this.is.not.a.token"));
    }
}
