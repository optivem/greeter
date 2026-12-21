package com.mycompany.mygreeter.backend.api.exception;

// optivem-sample:begin
import com.mycompany.mygreeter.backend.core.exceptions.JsonPlaceholderUnavailableException;
import com.mycompany.mygreeter.backend.core.exceptions.UnknownUserException;
import com.mycompany.mygreeter.backend.core.exceptions.ValidationException;
// optivem-sample:end
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Instant;
// optivem-sample:begin
import java.util.List;
import java.util.Map;
// optivem-sample:end

/** Maps the three domain exceptions to a plain problem response, and anything else to a generic 500. */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // optivem-sample:begin
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ProblemDetail> handleValidationException(ValidationException ex) {
        var problem = problem(HttpStatus.UNPROCESSABLE_CONTENT, "Validation Error", ex.getMessage());
        if (ex.getFieldName() != null) {
            problem.setDetail("The request contains one or more validation errors");
            problem.setProperty("errors", List.of(Map.of("field", ex.getFieldName(), "message", ex.getMessage())));
        }
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(problem);
    }

    @ExceptionHandler(UnknownUserException.class)
    public ResponseEntity<ProblemDetail> handleUnknownUser(UnknownUserException ex) {
        var problem = problem(HttpStatus.NOT_FOUND, "Resource Not Found", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
    }

    @ExceptionHandler(JsonPlaceholderUnavailableException.class)
    public ResponseEntity<ProblemDetail> handleJsonPlaceholderUnavailable(JsonPlaceholderUnavailableException ex) {
        // The failure details (URL, status, body) are logged server-side only.
        log.error("JSONPlaceholder unavailable", ex);
        var problem = problem(HttpStatus.SERVICE_UNAVAILABLE, "Service Unavailable",
                "User information can't be retrieved right now");
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(problem);
    }
    // optivem-sample:end

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleGeneralException(Exception ex) {
        // Logged server-side only: the message can carry internals such as SQL or connection details.
        log.error("Unexpected error occurred", ex);
        var problem = problem(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error",
                "An unexpected error occurred. Please try again later.");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problem);
    }

    private static ProblemDetail problem(HttpStatus status, String title, String detail) {
        var problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }
}
