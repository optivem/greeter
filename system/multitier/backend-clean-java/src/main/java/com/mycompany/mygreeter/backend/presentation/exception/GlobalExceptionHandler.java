package com.mycompany.mygreeter.backend.presentation.exception;

import com.mycompany.mygreeter.backend.domain.gateways.UserDirectoryException;
import com.mycompany.mygreeter.backend.domain.gateways.GatewayException;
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

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static final String PROP_TIMESTAMP = "timestamp";
    private static final String GENERAL_ERROR_DETAIL =
            "An unexpected error occurred. Please try again later.";
    private static final String GATEWAY_ERROR_DETAIL =
            "An external system did not answer. Please try again later.";
    private static final String USER_DIRECTORY_UNAVAILABLE_DETAIL = "User information can't be retrieved right now";

    @Value("${error.types.internal-server-error}")
    private String internalServerErrorTypeUri;

    @Value("${error.types.bad-gateway}")
    private String badGatewayTypeUri;

    @Value("${error.types.service-unavailable}")
    private String serviceUnavailableTypeUri;

    // How long the JSONPlaceholder circuit breaker stays open; the 503 tells the client to retry after it.
    @Value("${resilience.circuit-breaker.wait-in-open-state:10s}")
    private Duration retryAfter;

    // The user directory (JSONPlaceholder) is behind a circuit breaker the caller is told about: 503
    // with Retry-After set to the breaker's open-state wait, so a client knows when asking again can
    // help. Same HTTP contract as backend-java.
    @ExceptionHandler(UserDirectoryException.class)
    public ResponseEntity<ProblemDetail> handleUserDirectoryException(UserDirectoryException ex) {
        // The message names the upstream URL and its response body: logged, never sent.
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

    // Any other external system: 502 rather than 500. The request was fine and this server is
    // fine, but an upstream system we do not control failed to answer. 502 covers all three ways it
    // can fail us -- unreachable, an error status, a body we could not read. The distinction matters
    // to whoever is paged: a 500 says look at our code, a 502 says look at theirs.
    @ExceptionHandler(GatewayException.class)
    public ResponseEntity<ProblemDetail> handleGatewayException(GatewayException ex) {
        // The message names the upstream URL and its response body. That is exactly what the log needs
        // and exactly what the response must not carry.
        log.error("External system did not answer", ex);

        var problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_GATEWAY,
                GATEWAY_ERROR_DETAIL
        );
        problemDetail.setType(URI.create(badGatewayTypeUri));
        problemDetail.setTitle("Bad Gateway");
        problemDetail.setProperty(PROP_TIMESTAMP, Instant.now());

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(problemDetail);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleGeneralException(Exception ex) {
        // The stack trace carries the message and every cause. None of that goes in the response:
        // an unhandled exception is by definition something we did not mean to expose, and its
        // message routinely names internal classes, SQL, and host addresses.
        log.error("Unexpected error occurred", ex);

        var problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                GENERAL_ERROR_DETAIL
        );
        problemDetail.setType(URI.create(internalServerErrorTypeUri));
        problemDetail.setTitle("Internal Server Error");
        problemDetail.setProperty(PROP_TIMESTAMP, Instant.now());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problemDetail);
    }
}
