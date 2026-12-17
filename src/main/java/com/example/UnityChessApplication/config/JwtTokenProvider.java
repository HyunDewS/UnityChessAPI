package com.example.UnityChessApplication.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
public class JwtTokenProvider {

    // HS256 서명 키는 최소 256비트(32바이트)가 필요하다.
    private static final int MIN_SECRET_BYTES = 32;

    private final Key key;
    private final long expirationMs;

    // 서명 키는 코드에 두지 않는다.
    // 우선순위: 환경변수 JWT_SECRET > secrets.properties(git 제외)의 jwt.secret
    public JwtTokenProvider(@Value("${jwt.secret:}") String secret,
                            @Value("${jwt.expiration-ms:86400000}") long expirationMs) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                "JWT 서명 키가 설정되지 않았습니다. 환경변수 JWT_SECRET 또는 "
                + "secrets.properties의 jwt.secret을 지정하세요. (secrets.properties.example 참고)");
        }
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < MIN_SECRET_BYTES) {
            throw new IllegalStateException(
                "JWT 서명 키가 너무 짧습니다. 최소 " + MIN_SECRET_BYTES + "바이트 이상이어야 합니다. (현재 "
                + bytes.length + "바이트)");
        }
        this.key = Keys.hmacShaKeyFor(bytes);
        this.expirationMs = expirationMs;
    }

    // 토큰 생성
    public String createToken(String userId) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .setSubject(userId)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // 토큰에서 아이디 추출
    public String getUserIdFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    // 토큰 유효성 검증
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
