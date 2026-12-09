package com.qiao.usermanagement.exception;

import com.qiao.usermanagement.common.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ProblemDetail handleUserNotFound(
            UserNotFoundException ex
            , HttpServletRequest request
    ) {

        return ProblemDetails.of(
                HttpStatus.NOT_FOUND,
                "User Not Found",
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail
    handleConstraintViolationException(
            ConstraintViolationException ex
            , HttpServletRequest request
    ) {
        ProblemDetail problem =
                ProblemDetails.of(
                        HttpStatus.BAD_REQUEST,
                        "Validation Failed",
                        ex.getMessage(),
                        request
                );

        problem.setProperty(
                "errors",
                ex
                        .getConstraintViolations()
                        .stream()
                        .map(
                                violation ->
                                        Map.of(
                                                "field",
                                                violation
                                                        .getPropertyPath()
                                                        .toString(),
                                                "message",
                                                violation.getMessage()
                                        )
                        )
                        .toList()
        );

        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleMethodArgumentNotValidException(
            MethodArgumentNotValidException ex
            , HttpServletRequest request
    ) {
        ProblemDetail problem =
                ProblemDetails.of(
                        HttpStatus.BAD_REQUEST,
                        "Validation Failed",
                        ex.getMessage(),
                        request
                );

        problem.setProperty(
                "errors",
                ex.getBindingResult()
                        .getFieldErrors()
                        .stream()
                        .map(
                                err ->
                                        Map.of(
                                                "field",
                                                err.getField(),
                                                "message",
                                                err.getDefaultMessage()
                                        )
                        )
                        .toList()
        );

        return problem;
    }

    @ExceptionHandler(
            BadCredentialsException.class
    )
    public ProblemDetail handleBadCredentialsException(
            BadCredentialsException ex
            , HttpServletRequest request
    ) {

        return ProblemDetails.of(
                HttpStatus.UNAUTHORIZED,
                "Authentication Failed",
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail
    handleIllegalArgumentException(
            IllegalArgumentException ex
            , HttpServletRequest request
    ) {

        ProblemDetail problem =
                ProblemDetails.of(
                        HttpStatus.BAD_REQUEST,
                        "Invalid Request",
                        ex.getMessage(),
                        request
                );

        return problem;
    }

    @ExceptionHandler(
            BadRequestException.class
    )
    public ProblemDetail handleBadRequestException(
            BadRequestException ex,
            HttpServletRequest request
    ) {

        ProblemDetail problem =
                ProblemDetails.of(
                        HttpStatus.BAD_REQUEST,
                        "Bad Request",
                        ex.getMessage(),
                        request
                );

        return problem;
    }

    @ExceptionHandler(
            DuplicateEmailException.class
    )
    public ProblemDetail handleDuplicateEmailException(
            DuplicateEmailException ex,
            HttpServletRequest request
    ) {
        ProblemDetail problem =
                ProblemDetails.of(
                        HttpStatus.CONFLICT,
                        "Duplicate Email",
                        ex.getMessage(),
                        request
                );

        return problem;

    }

    @ExceptionHandler(
            AuthorizationDeniedException.class
    )
    ProblemDetail handleAuthorizationDenied(
            AuthorizationDeniedException ex,
            HttpServletRequest request
    ) {
        return
                ProblemDetails.of(
                        HttpStatus.FORBIDDEN,
                        "Access Denied",
                        "You do not have permission to access this resource",
                        request
                );
    }


    @ExceptionHandler(
            HttpMessageNotReadableException.class
    )
    public ProblemDetail handleHttpMessageNotReadableException(
            HttpMessageNotReadableException ex,
            HttpServletRequest request
    ) {
        return ProblemDetails.of(
                HttpStatus.BAD_REQUEST,
                "Malformed JSON Request",
                "Request body is invalid JSON",
                request
        );
    }

    @ExceptionHandler(
            Exception.class
    )
    public ProblemDetail handleUnexpectedError(
            Exception ex,
            HttpServletRequest request
    ) {
        ProblemDetail problem =
                ProblemDetails.of(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Internal Server Error",
                        ex.getMessage(),
                        request
                );

        return problem;
    }


}
