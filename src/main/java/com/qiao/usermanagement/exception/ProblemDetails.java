package com.qiao.usermanagement.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import java.time.Instant;

public final class ProblemDetails {

    private ProblemDetails() {
    }

    public static ProblemDetail of(
            HttpStatus status,
            String title,
            String detail,
            HttpServletRequest request
    ) {
        ProblemDetail problem =
                ProblemDetail.forStatusAndDetail(
                        status
                        , detail
                );

        problem.setTitle(title);
        problem.setProperty(
                "path",
                request.getRequestURI()
        );
        problem.setProperty(
                "timestamp"
                , Instant.now()
        );

        return problem;
    }

}
