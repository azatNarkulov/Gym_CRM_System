package com.epam.workload.component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

final class TestJwt {
    static final String SECRET = "Z3ltLWNybS10ZXN0LXNlY3JldC1rZXktMDEyMzQ1Njc4OQ==";

    private static final long TOKEN_LIFETIME_SECONDS = 60;

    private TestJwt() {
    }

    static String createToken(String username) {
        Instant issuedAt = Instant.now();
        return createToken(username, createServiceKey(), issuedAt, issuedAt.plusSeconds(TOKEN_LIFETIME_SECONDS));
    }

    private static String createToken(String username, SecretKey key, Instant issuedAt, Instant expiresAt) {
        return Jwts.builder()
                .subject(username)
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(expiresAt))
                .signWith(key)
                .compact();
    }

    private static SecretKey createServiceKey() {
        return Keys.hmacShaKeyFor(Base64.getDecoder().decode(SECRET));
    }
}
