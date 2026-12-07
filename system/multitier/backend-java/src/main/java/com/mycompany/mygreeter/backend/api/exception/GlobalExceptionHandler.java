package com.mycompany.mygreeter.backend.api.exception;

import com.mycompany.mygreeter.backend.core.exceptions.JsonPlaceholderUnavailableException;
import com.mycompany.mygreeter.backend.core.exceptions.UnknownUserException;
import com.mycompany.mygreeter.backend.core.exceptions.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String GENERAL_ERROR_DETAIL = "An unexpected error occurred. Please try again later.";
    private static final String USER_DIRECTORY_UNAVAILABLE_DETAIL = "User information can't be retrieved right now";
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static final String VALIDATION_DETAIL = "The request contains one or more validation errors";
    private static final String VALIDATION_TITLE = "Validation Error";
    private static final String PROP_TIMESTAMP = "timestamp";
    private static final String PROP_ERRORS = "errors";
    private static final String PROP_FIELD = "field";
    private static final String PROP_MESSAGE = "message";

    @Value("${error.types.validation-error}")
    private String validationErrorTypeUri;

    @Value("${error.types.resource-not-found}")
    private String resourceNotFoundTypeUri;

    @Value("${error.types.internal-server-error}")
    private String internalServerErrorTypeUri;

    @Value("${error.types.service-unavailable}")
    private String serviceUnavailableTypeUri;

    // How long the JSONPlaceholder circuit breaker stays open; the 503 tells the client to retry after it.
    @Value("${resilience.circuit-breaker.wait-in-open-state:10s}")
    private Duration retryAfter;

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ProblemDetail> handleValidationException(ValidationException ex) {
        if (ex.getFieldName() != null) {
            ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    VALIDATION_DETAIL
            );
            problemDetail.setType(URI.create(validationErrorTypeUri));
            problemDetail.setTitle(VALIDATION_TITLE);
            problemDetail.setProperty(PROP_TIMESTAMP, Instant.now());

            List<Map<String, Object>> errors = new ArrayList<>();
            Map<String, Object> errorDetail = new HashMap<>();
            errorDetail.put(PROP_FIELD, ex.getFieldName());
            errorDetail.put(PROP_MESSAGE, ex.getMessage());
            errors.add(errorDetail);
            problemDetail.setProperty(PROP_ERRORS, errors);

            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(problemDetail);
        } else {
            ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    ex.getMessage()
            );
            problemDetail.setType(URI.create(validationErrorTypeUri));
            problemDetail.setTitle(VALIDATION_TITLE);
            problemDetail.setProperty(PROP_TIMESTAMP, Instant.now());

            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(problemDetail);
        }
    }

    @ExceptionHandler(UnknownUserException.class)
    public ResponseEntity<ProblemDetail> handleUnknownUser(UnknownUserException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
        problemDetail.setType(URI.create(resourceNotFoundTypeUri));
        problemDetail.setTitle("Resource Not Found");
        problemDetail.setProperty(PROP_TIMESTAMP, Instant.now());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problemDetail);
    }

    @ExceptionHandler(JsonPlaceholderUnavailableException.class)
    public ResponseEntity<ProblemDetail> handleJsonPlaceholderUnavailable(JsonPlaceholderUnavailableException ex) {
        // The JSONPlaceholder failure details (URL, status, body) are logged server-side only; the client is
        // told user information is temporarily unavailable.
        log.error("JSONPlaceholder unavailable", ex);

        var problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE,
                USER_DIRECTORY_UNAVAILABLE_DETAIL
        );
        problemDetail.setType(URI.create(serviceUnavailableTypeUri));
        problemDetail.setTitle("Service Unavailable");
        problemDetail.setProperty(PROP_TIMESTAMP, Instant.now());

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .header(HttpHeaders.RETRY_AFTER, retryAfterSeconds())
                .body(problemDetail);
    }

    // Whole seconds, rounded up and never 0: Retry-After has no finer unit.
    private String retryAfterSeconds() {
        return String.valueOf(Math.max(1, (retryAfter.toMillis() + 999) / 1000));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleGeneralException(Exception ex) {
        // The exception is logged server-side only. Its message (and its root cause's) can carry
        // internals such as SQL or connection details, so the client gets a generic detail instead.
        log.error("Unexpected error occurred", ex);

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                GENERAL_ERROR_DETAIL
        );
        problemDetail.setType(URI.create(internalServerErrorTypeUri));
        problemDetail.setTitle("Internal Server Error");
        problemDetail.setProperty(PROP_TIMESTAMP, Instant.now());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problemDetail);
    }
}
