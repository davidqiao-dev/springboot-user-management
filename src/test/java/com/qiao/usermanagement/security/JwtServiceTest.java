package com.qiao.usermanagement.security;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class JwtServiceTest {

    @Autowired
    JwtService jwtService;

    @Autowired
    UserDetailsService userDetailsService;

    @Test
    void shouldGenerateAndParseToken() {

        String token = jwtService.generateToken(
                "admin",
                Role.ROLE_ADMIN
        );

        assertThat(token).isNotBlank();

        assertThat(jwtService.extractUsername(token)).isEqualTo("admin");

        assertThat(jwtService.extractClaim(token
                , Claims::getSubject)
        )
                .isEqualTo("admin");

        assertThat(jwtService.extractRole(token))
                .isEqualTo(Role.ROLE_ADMIN);


        assertThat(
                jwtService.<Role>extractClaim(token,
                        claims ->
                                Role.valueOf(claims.get("role", String.class))
                )
        ).isEqualTo(Role.ROLE_ADMIN);


    }

    @Test
    void shouldValidateToken() {

        UserDetails userDetails = userDetailsService.loadUserByUsername("admin");
        String token = jwtService.generateToken("admin", Role.ROLE_ADMIN);

        assertThat(jwtService.isTokenValid(token, userDetails)).isTrue();
    }
}
