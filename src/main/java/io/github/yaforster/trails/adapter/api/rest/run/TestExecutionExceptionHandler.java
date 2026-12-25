package io.github.yaforster.trails.adapter.api.rest.run;

import io.github.yaforster.trails.adapter.api.rest.RestProblems;
import io.github.yaforster.trails.core.ErrorClassification;
import io.github.yaforster.trails.core.TrailsException;
import io.github.yaforster.trails.core.ValidationViolation;
import io.github.yaforster.trails.sdk.host.execution.TestRunCapacityException;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

/** Maps execution request failures to the contract's structured, safe error response. */
@RestControllerAdvice(assignableTypes = TestExecutionController.class)
public final class TestExecutionExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(TestExecutionExceptionHandler.class);

    @ExceptionHandler(TestExecutionRequestValidationException.class)
    ResponseEntity<Map<String, Object>> handleRequestValidation(TestExecutionRequestValidationException exception) {
        return RestProblems.response(HttpStatus.BAD_REQUEST, exception.violations());
    }

    @ExceptionHandler(TestRunCapacityException.class)
    ResponseEntity<Map<String, Object>> handleCapacity(TestRunCapacityException exception) {
        if (!exception.exceedsMaximumCapacity()) {
            return RestProblems.response(HttpStatus.SERVICE_UNAVAILABLE);
        }
        return RestProblems.response(HttpStatus.BAD_REQUEST,
                List.of(new ValidationViolation("TEST_EXECUTION_CAPACITY_EXCEEDED",
                        "The request exceeds configured execution capacity.", "/testPlanIDs")));
    }

    @ExceptionHandler(TrailsException.class)
    ResponseEntity<Map<String, Object>> handleTrailsFailure(TrailsException exception) {
        int status;
        if (exception.errorClassification() == ErrorClassification.NOT_FOUND) {
            status = 404;
        } else {
            status = 500;
            log.error("Test execution request failed", exception);
        }
        return RestProblems.response(HttpStatus.valueOf(status));
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<Map<String, Object>> handleStatus(ResponseStatusException exception) {
        return RestProblems.response(HttpStatus.valueOf(exception.getStatusCode().value()));
    }

    @ExceptionHandler(AuthorizationDeniedException.class)
    ResponseEntity<Map<String, Object>> handleDenied() {
        return RestProblems.response(HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<Map<String, Object>> handleUnexpectedFailure(Exception exception) {
        log.error("Unexpected test execution request failure", exception);
        return RestProblems.response(HttpStatus.INTERNAL_SERVER_ERROR);
    }

}
