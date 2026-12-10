package io.github.yaforster.trails.adapter.api.rest;

import io.github.yaforster.trails.core.ValidationViolation;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

/** Safe, status-aligned RFC 9457 responses for the SDK REST boundary. */
public final class RestProblems {

    private RestProblems() {}

    public static ResponseStatusException missing() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    public static ResponseStatusException failed() {
        return new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public static void writeAccessFailure(HttpServletResponse response, HttpStatus status) throws IOException {
        if (status != HttpStatus.UNAUTHORIZED && status != HttpStatus.FORBIDDEN) {
            throw new IllegalArgumentException("Only access failures can be written by the security boundary");
        }
        writeFailure(response, status);
    }

    public static void writeFailure(HttpServletResponse response, HttpStatus status) throws IOException {
        response.setStatus(status.value());
        response.setContentType("application/problem+json");
        response.getWriter()
                .write("{\"type\":\"about:blank\",\"title\":\"" + status.getReasonPhrase() + "\",\"status\":"
                        + status.value() + ",\"category\":\"" + category(status, List.of()) + "\"}");
    }

    public static ResponseEntity<Map<String, Object>> response(HttpStatus status) {
        return response(status, List.of());
    }

    public static ResponseEntity<Map<String, Object>> response(HttpStatus status,
            List<ValidationViolation> violations) {
        Map<String, Object> problem;
        if ((status == HttpStatus.BAD_REQUEST || status == HttpStatus.CONFLICT) && !violations.isEmpty()) {
            List<Map<String, String>> safeViolations = violations.stream()
                                                                 .map(RestProblems::safeViolation)
                                                                 .toList();
            problem = Map.of("type", "about:blank", "title", status.getReasonPhrase(), "status", status.value(),
                    "category", category(status, violations), "violations", safeViolations);
        } else {
            problem = Map.of("type", "about:blank", "title", status.getReasonPhrase(), "status", status.value(),
                    "category", category(status, violations));
        }
        return ResponseEntity.status(status)
                             .contentType(MediaType.parseMediaType("application/problem+json"))
                             .body(problem);
    }

    private static String category(HttpStatus status, List<ValidationViolation> violations) {
        return switch (status) {
            case BAD_REQUEST -> violations.isEmpty() ? "PROTOCOL" : "USER_INPUT";
            case UNAUTHORIZED, FORBIDDEN -> "ACCESS";
            case NOT_FOUND -> "NOT_FOUND";
            case CONFLICT -> violations.isEmpty() ? "CONFLICT" : "USER_INPUT";
            default -> status.is4xxClientError() ? "PROTOCOL" : "SERVER";
        };
    }

    private static Map<String, String> safeViolation(ValidationViolation violation) {
        String code = violation.code();
        String path = violation.path();
        String message = violation.message();
        if (code == null || !code.matches("[A-Z][A-Z0-9_]{0,99}")) {
            code = "REQUEST_INVALID";
        }
        if (path == null || !path.matches("(?:/[A-Za-z0-9_-]+)*") || path.isEmpty()) {
            path = "/";
        }
        // Validation messages originate in request validators; never pass arbitrary long diagnostics to clients.
        if (message == null || message.isBlank() || message.length() > 200 || message.matches(".*[\\r\\n<>].*")) {
            message = "Correct the indicated field and try again.";
        }
        return Map.of("code", code, "path", path, "message", message);
    }

}
