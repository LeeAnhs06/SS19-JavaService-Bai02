package com.ex02;

import com.ex02.service.SecureTokenService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@SpringBootApplication
public class Ex02Application {
    public static void main(String[] args) {
        SpringApplication.run(
                Ex02Application.class,
                args
        );
        SecureTokenService service = new SecureTokenService();

        String validToken = service.generateAccessToken("testUser");

        System.out.println("Valid Token:");
        System.out.println(validToken);

        System.out.println("Token hợp lệ không? " + service.validateToken(validToken));

        Claims claims = service.getClaims(validToken);

        Date issuedAt = claims.getIssuedAt();
        Date expiration = claims.getExpiration();

        long durationMs = expiration.getTime() - issuedAt.getTime();

        System.out.println("Thời gian tạo token: " + issuedAt);
        System.out.println("Thời gian hết hạn token: " + expiration);
        System.out.println("Thời gian sống theo mili giây: " + durationMs);
        System.out.println("Thời gian sống theo phút: " + durationMs / 1000 / 60);

        System.out.println("\n--- Attacker attempts ---");

        String fakeSecret = "ThisIsFakeSecretKeyForAttacker123456789";

        SecretKey attackerKey = Keys.hmacShaKeyFor(
                fakeSecret.getBytes(StandardCharsets.UTF_8)
        );

        String forgedToken = Jwts.builder()
                .subject("admin")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(15)))
                .signWith(attackerKey)
                .compact();

        System.out.println("Forged Token:");
        System.out.println(forgedToken);

        System.out.println("Token giả mạo hợp lệ không? " + service.validateToken(forgedToken));
    }
}
