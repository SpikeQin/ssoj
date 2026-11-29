package com.ss.ssoj.auth;

import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtUtilTest {
    @Test
    void localKeyIsScopedToOneApplicationInstance() {
        JwtUtil instance = new JwtUtil("", 120);
        String token = instance.generate(7L, "runner", 0);

        assertEquals("7", instance.parse(token).getSubject());
        JwtUtil restarted = new JwtUtil("", 120);
        assertThrows(SignatureException.class, () -> restarted.parse(token));
    }

    @Test
    void configuredKeyPreservesSessionsAcrossRestarts() {
        String secret = Base64.getEncoder().encodeToString(
                Keys.secretKeyFor(SignatureAlgorithm.HS256).getEncoded());
        String token = new JwtUtil(secret, 120).generate(7L, "runner", 0);

        assertEquals("7", new JwtUtil(secret, 120).parse(token).getSubject());
    }
}
