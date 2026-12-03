package com.qiao.usermanagement.security;

import com.qiao.usermanagement.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    private final JwtProperties jwtProperties;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    public String generateToken(
            String username
            , Role role
    ) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + jwtProperties.expirationMs());

        return Jwts.builder()
                .subject(username)
                .claim("role", role.name())
                .issuedAt(now)
                .expiration(expiration)
                .signWith(getSigningKey())
                .compact()
                ;
    }

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(
                jwtProperties.secret()
                        .getBytes(StandardCharsets.UTF_8)
        )
                ;
    }

    public String extractUsername(String token) {

        return extractClaims(token)
                .getSubject()
                ;
    }

    private Claims extractClaims(String token) {

        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                ;
    }

    public String extractRole(String token) {

        return extractClaims(token)
                .get("role", String.class)
                ;
    }

    public boolean isTokenValid(
            String token
            , String username
    ) {
        String extractedUsername = extractUsername(token);
        return username.equals(extractedUsername)
                && !isTokenExpired(token)
                ;

    }

    public boolean isTokenExpired(String token) {

        return extractClaims(token)
                .getExpiration()
                .before(new Date())
                ;

    }
}
