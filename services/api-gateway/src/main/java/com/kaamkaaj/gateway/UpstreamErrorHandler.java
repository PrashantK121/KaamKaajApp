package com.kaamkaaj.gateway;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;

/** A backend service that is down or unreachable becomes a clean 503 for the app, not a 500 stack trace. */
@RestControllerAdvice
public class UpstreamErrorHandler {

    @ExceptionHandler(ResourceAccessException.class)
    ProblemDetail upstreamUnavailable(ResourceAccessException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "Service temporarily unavailable, please try again.");
        pd.setTitle("Upstream unavailable");
        return pd;
    }
}
