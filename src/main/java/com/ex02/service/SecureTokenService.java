package com.ex02.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class SecureTokenService {

    private static final long ACCESS_TOKEN_EXPIRATION_MINUTES = 15;
    private final String secretKey;

    public SecureTokenService() {
        String envKey = System.getenv("JWT_SECRET_KEY");

        if (envKey == null || envKey.length() < 32) {
            this.secretKey = "ThisIsAVeryStrongSecretKeyForJWT123456789";
            System.out.println("Không tìm thấy biến môi trường, dùng key demo.");
        } else {
            this.secretKey = envKey;
        }
    }

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(String username) {
        Date now = new Date();

        Date expiryDate = new Date(
                now.getTime() + TimeUnit.MINUTES.toMillis(ACCESS_TOKEN_EXPIRATION_MINUTES)
        );

        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);

            return true;
        } catch (Exception e) {
            System.out.println("Token không hợp lệ: " + e.getMessage());
            return false;
        }
    }

    public Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}