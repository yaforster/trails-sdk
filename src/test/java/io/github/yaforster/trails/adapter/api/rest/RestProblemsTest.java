package io.github.yaforster.trails.adapter.api.rest;

import org.junit.jupiter.api.DisplayName;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.yaforster.trails.core.ValidationViolation;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class RestProblemsTest {

    @DisplayName("Return standard fields for an invalid request")
    @Test
    void shouldReturnStandardFieldsForInvalidRequest() {
        ResponseEntity<Map<String, Object>> response = RestProblems.response(HttpStatus.BAD_REQUEST,
                List.of(new ValidationViolation("LABEL_EMPTY", "Label must not be empty.", "/label")));

        assertThat(response.getBody()).containsEntry("type", "about:blank")
                                      .containsEntry("status", 400)
                                      .containsEntry("title", "Bad Request");
    }

    @Test
    @DisplayName("Omit internal details from an invalid request")
    void shouldOmitInternalDetailsForInvalidRequest() {
        ResponseEntity<Map<String, Object>> response = RestProblems.response(HttpStatus.BAD_REQUEST,
                List.of(new ValidationViolation("LABEL_EMPTY", "Label must not be empty.", "/label")));

        assertThat(response.getBody()).doesNotContainKeys("instance", "detail");
    }

    @Test
    @DisplayName("Classify an invalid request as user input")
    void shouldClassifyInvalidRequestAsUserInput() {
        ResponseEntity<Map<String, Object>> response = RestProblems.response(HttpStatus.BAD_REQUEST,
                List.of(new ValidationViolation("LABEL_EMPTY", "Label must not be empty.", "/label")));

        assertThat(response.getBody()).containsEntry("category", "USER_INPUT");
    }

    @Test
    @DisplayName("Include actionable violations in an invalid request")
    void shouldIncludeActionableViolations() {
        ResponseEntity<Map<String, Object>> response = RestProblems.response(HttpStatus.BAD_REQUEST,
                List.of(new ValidationViolation("LABEL_EMPTY", "Label must not be empty.", "/label")));

        assertThat(response.getBody()).containsEntry("violations",
                List.of(Map.of("code", "LABEL_EMPTY", "path", "/label", "message", "Label must not be empty.")));
    }

    @Test
    @DisplayName("Use problem JSON for an invalid request")
    void shouldUseProblemJsonForInvalidRequest() {
        ResponseEntity<Map<String, Object>> response = RestProblems.response(HttpStatus.BAD_REQUEST,
                List.of(new ValidationViolation("LABEL_EMPTY", "Label must not be empty.", "/label")));

        assertThat(response.getHeaders()
                           .getContentType()).hasToString("application/problem+json");
    }

    @DisplayName("Should not expose violation data when failure is not actionable")
    @Test
    void shouldNotExposeViolationData_whenFailureIsNotActionable() {
        ResponseEntity<Map<String, Object>> response = RestProblems.response(HttpStatus.INTERNAL_SERVER_ERROR,
                List.of(new ValidationViolation("SECRET", "password=secret", "/private")));

        assertThat(response.getBody()).containsOnlyKeys("type", "title", "status", "category")
                                      .containsEntry("category", "SERVER");
    }

    @DisplayName("Classify a conflict without violations as a conflict")
    @Test
    void shouldClassifyUnfixableConflict() {
        assertThat(RestProblems.response(HttpStatus.CONFLICT)
                               .getBody()).containsEntry("category", "CONFLICT");
    }

    @Test
    @DisplayName("Classify a fixable conflict as user input")
    void shouldClassifyFixableConflict() {
        assertThat(RestProblems
                               .response(HttpStatus.CONFLICT,
                                       List.of(new ValidationViolation("DUPLICATE_LABEL", "Choose another label.",
                                               "/label")))
                               .getBody()).containsEntry("category", "USER_INPUT");
    }

    @DisplayName("Should categorize protocol failures without inventing field violations")
    @Test
    void shouldCategorizeProtocolFailuresWithoutInventingFieldViolations() {
        for (HttpStatus status : List.of(HttpStatus.BAD_REQUEST, HttpStatus.METHOD_NOT_ALLOWED,
                HttpStatus.UNSUPPORTED_MEDIA_TYPE, HttpStatus.NOT_ACCEPTABLE, HttpStatus.TOO_MANY_REQUESTS)) {
            Map<String, Object> problem = RestProblems.response(status)
                                                      .getBody();
            assertThat(problem).containsEntry("status", status.value())
                               .containsEntry("category", "PROTOCOL")
                               .containsOnlyKeys("type", "title", "status", "category");
        }
    }

}
