package com.qiao.usermanagement.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Set;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GlobalExceptionHandlerTest {
    private GlobalExceptionHandler handler;

    private HttpServletRequest request;

    @BeforeEach
    void setup() {
        handler = new GlobalExceptionHandler();

        request = mock(HttpServletRequest.class);

        when(request.getRequestURI())
                .thenReturn("/test")
        ;
    }

    @Test
    void shouldHandleUserNotFoundException() {

        ProblemDetail result =
                handler.handleUserNotFound(
                        new UserNotFoundException(1L)
                        , request
                );

        assertThat(
                result.getStatus()
        ).isEqualTo(404);

        assertThat(result.getTitle())
                .isEqualTo("User Not Found");


    }


    @Test
    void shouldHandleConstraintViolationException() {
        ConstraintViolation<?> violation =
                mock(ConstraintViolation.class);
        when(violation.getMessage())
                .thenReturn("age must be positive");

        Path path = mock(Path.class);
        when(path.toString())
                .thenReturn("age");
        when(
                violation.getPropertyPath()
        ).thenReturn(path);

        ConstraintViolationException ex =
                new ConstraintViolationException(
                        Set.of(violation)
                );
        ProblemDetail result =
                handler.handleConstraintViolationException(
                        ex
                        , request
                );

        assertThat(
                result.getStatus()
        ).isEqualTo(400);
    }

    @Test
    void shouldHandleMethodArgumentNotValidException() {
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(
                        new Object(),
                        "request"
                );

        bindingResult.addError(
                new FieldError(
                        "request",
                        "name",
                        "must not be blank"
                )
        );

        MethodArgumentNotValidException ex =
                mock(MethodArgumentNotValidException.class);

        when(
                ex.getBindingResult()
        ).thenReturn(bindingResult);

        when(
                ex.getMessage()
        ).thenReturn("validation failed");

        ProblemDetail problem =
                handler.handleMethodArgumentNotValidException(
                        ex,
                        request
                );

        assertThat(
                problem.getStatus()
        ).isEqualTo(400);

    }

    @Test
    void shouldHandleIllegalArgumentException() {
        ProblemDetail problem =
                handler.handleIllegalArgumentException(
                        new IllegalArgumentException(
                                "invalid argument"
                        ),
                        request
                );

        assertThat(
                problem.getStatus()
        ).isEqualTo(400);

    }

    @Test
    void shouldHandleBadRequestException() {
        ProblemDetail problem =
                handler.handleBadRequestException(
                        new BadRequestException("bad request")
                        , request
                );

        assertThat(
                problem.getStatus()
        ).isEqualTo(400);

    }

    @Test
    void shouldHandleHttpMessageNotReadableException() {

        HttpInputMessage inputMessage = mock(HttpInputMessage.class);
        HttpMessageNotReadableException ex =
                new HttpMessageNotReadableException(
                        "invalid json"
                        , inputMessage
                );

        ProblemDetail problem =
                handler.handleHttpMessageNotReadableException(
                        ex,
                        request
                );

        assertThat(
                problem.getStatus()
        ).isEqualTo(400);


    }


    @Test
    void shouldHandleBadCredentialsException() {
        ProblemDetail problem =
                handler.handleBadCredentialsException(
                        new BadCredentialsException("bad credentials"),
                        request
                );

        assertThat(
                problem.getStatus()
        ).isEqualTo(401);


    }

    @Test
    void shouldHandleAuthorizationDeniedException() {
        ProblemDetail problem =
                handler.handleAuthorizationDenied(
                        new AuthorizationDeniedException(
                                "access denied"
                        ),
                        request
                );

        assertThat(
                problem.getStatus()
        ).isEqualTo(403);

    }

    @Test
    void shouldHandleDuplicateEmailException() {
        ProblemDetail problem =
                handler.handleDuplicateEmailException(
                        new DuplicateEmailException("test@example.com")
                        , request
                );

        assertThat(
                problem.getStatus()
        ).isEqualTo(409);


    }

    @Test
    void shouldHandleUnexpectedException() {

        ProblemDetail problem =
                handler.handleUnexpectedError(
                        new RuntimeException("boom")
                        , request
                );

        assertThat(
                problem.getStatus()
        ).isEqualTo(500);

        assertThat(
                problem.getTitle()
        ).isEqualTo("Internal Server Error");


    }
}
