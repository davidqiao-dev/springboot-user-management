package com.qiao.usermanagement.security;

import com.qiao.usermanagement.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.function.Function;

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

        return extractClaim(token, Claims::getSubject);
    }

    private Claims extractClaims(String token) {

        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                ;
    }

    public Role extractRole(String token) {

        return Role.valueOf(
                extractClaim(token,
                        claims -> claims.get("role", String.class)
                )
        );
    }

    public boolean isTokenValid(
            String token
            , UserDetails userDetails
    ) {
        try {
            return extractUsername(token)
                    .equals(
                            userDetails.getUsername()
                    )
                    &&
                    !isTokenExpired(token)
                    ;
        } catch (JwtException e) {
            return false;
        }


    }

    public boolean isTokenExpired(String token) {

        return extractClaims(token)
                .getExpiration()
                .before(new Date())
                ;

    }

    public <T> T extractClaim(String token, Function<Claims, T> resolver) {
        Claims claims = extractClaims(token);
        return resolver.apply(claims);
    }
}
