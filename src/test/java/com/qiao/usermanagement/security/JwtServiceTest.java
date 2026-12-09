package com.qiao.usermanagement.security;

import com.qiao.usermanagement.config.JwtProperties;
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

    private static final String SECRET = "thisIsASecureSecretKeyForJwtSigning123456";

    private JwtService createJwtService(
            long expirationMs
    ) {
        JwtProperties properties = new JwtProperties(
                SECRET,
                expirationMs
        );

        return new JwtService(
                properties
        );
    }

    @Test
    void shouldGenerateToken() {
        JwtService jwtService = createJwtService(3600000);
        String token = jwtService.generateToken(
                "admin"
                , Role.ROLE_ADMIN
        );
        assertThat(token)
                .isNotNull()
                .isNotBlank()
        ;
    }

    @Test
    void shouldExtractUserName() {
        JwtService jwtService =
                createJwtService(
                        3600000
                );
        String token =
                jwtService.generateToken(
                        "admin"
                        , Role.ROLE_ADMIN
                );

        assertThat(
                jwtService.extractUsername(token)
        )
                .isEqualTo("admin")
        ;

    }

    @Test
    void shouldExtractRole() {
        JwtService jwtService =
                createJwtService(3600000);

        String token = jwtService.generateToken(
                "admin"
                , Role.ROLE_ADMIN
        );
        assertThat(
                jwtService.extractRole(token)
        )
                .isEqualTo(Role.ROLE_ADMIN)
        ;
    }

    @Test
    void shouldValidateToken() {
        JwtService jwtService = createJwtService(3600000);
        String token = jwtService.generateToken(
                "admin"
                , Role.ROLE_ADMIN
        );

        UserDetails userDetails =
                userDetailsService
                        .loadUserByUsername("admin");
        assertThat(
                jwtService.isTokenValid(token, userDetails)
        )
                .isTrue()
        ;
    }

    @Test
    void shouldRejectTokenForDifferentUsername() {
        JwtService jwtService =
                createJwtService(3600000);

        String token = jwtService.generateToken(
                "admin"
                , Role.ROLE_ADMIN
        );
        UserDetails userDetails =
                userDetailsService
                        .loadUserByUsername("user");

        assertThat(
                jwtService.isTokenValid(
                        token,
                        userDetails
                )
        )
                .isFalse()
        ;
    }

    @Test
    void shouldRejectExpiredToken() {
        JwtService jwtService =
                createJwtService(1);

        String token = jwtService.generateToken(
                "admin"
                , Role.ROLE_ADMIN
        );

        UserDetails userDetails =
                userDetailsService
                        .loadUserByUsername("admin");

        assertThat(
                jwtService.isTokenValid(
                        token,
                        userDetails
                )
        )
                .isFalse()
        ;
    }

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

}
