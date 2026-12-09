package com.qiao.usermanagement.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ProblemDetailsTest {

    @Test
    void shouldCreateProblemDetail() {

        HttpServletRequest request =
                mock(HttpServletRequest.class);

        when(
                request.getRequestURI()
        ).thenReturn("/users/1");

        ProblemDetail problem =
                ProblemDetails.of(
                        HttpStatus.NOT_FOUND,
                        "User Not Found",
                        "User 1 not found",
                        request
                );

        assertThat(problem.getStatus())
                .isEqualTo(404);
        assertThat(
                problem.getTitle()
        ).isEqualTo(
                "User Not Found"
        );

        assertThat(
                problem.getDetail()
        ).isEqualTo(
                "User 1 not found"
        );

        assertThat(
                problem.getProperties()
                        .get("path")
        ).isEqualTo(
                "/users/1"
        );

        assertThat(
                problem.getProperties()
                        .get("timestamp")
        ).isNotNull()
        ;
    }

    @Test
    void shouldAddCurrentTimestamp() {
        HttpServletRequest request =
                mock(HttpServletRequest.class);

        when(
                request.getRequestURI()
        ).thenReturn("/users");

        Instant before = Instant.now();
        ProblemDetail problem =
                ProblemDetails.of(
                        HttpStatus.BAD_REQUEST,
                        "Bad Request",
                        "Invalid request",
                        request
                );

        Instant after = Instant.now();

        Instant timestamp = (Instant)
                problem.getProperties()
                        .get("timestamp");

        assertThat(
                timestamp
        )
                .isAfterOrEqualTo(before)
                .isBeforeOrEqualTo(after);
    }


    @Test
    void shouldStoreRequestPath() {
        HttpServletRequest request =
                mock(HttpServletRequest.class);
        when(
                request.getRequestURI()
        ).thenReturn("/auth/login");

        ProblemDetail problem =
                ProblemDetails.of(
                        HttpStatus.UNAUTHORIZED,
                        "Unauthorized",
                        "Authentication is required",
                        request
                );
        assertThat(
                problem.getProperties()
                        .get("path")
        ).isEqualTo(
                "/auth/login"
        );

    }
}
