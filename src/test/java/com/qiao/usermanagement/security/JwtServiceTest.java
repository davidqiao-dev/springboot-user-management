package com.qiao.usermanagement.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class JwtServiceTest {

    @Autowired
    JwtService jwtService;

    @Test
    void shouldGenerateAndParseToken() {

        String token = jwtService.generateToken(
                "admin",
                Role.ROLE_ADMIN
        );

        assertThat(token).isNotBlank();

        assertThat(jwtService.extractUsername(token)).isEqualTo("admin");

        assertThat(jwtService.extractRole(token)).isEqualTo("ROLE_ADMIN");


    }

    @Test
    void shouldValidateToken() {
        String token = jwtService.generateToken("admin", Role.ROLE_ADMIN);

        assertThat(jwtService.isTokenValid(token, "admin")).isTrue();
    }
}
