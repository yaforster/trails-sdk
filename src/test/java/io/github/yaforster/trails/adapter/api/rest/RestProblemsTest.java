package io.github.yaforster.trails.adapter.api.rest;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.yaforster.trails.core.ValidationViolation;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class RestProblemsTest {

    @Test
    void shouldReturnSafeProblemWithActionableViolations_whenRequestIsInvalid() {
        ResponseEntity<Map<String, Object>> response = RestProblems.response(HttpStatus.BAD_REQUEST,
                List.of(new ValidationViolation("LABEL_EMPTY", "Label must not be empty.", "/label")));

        assertThat(response.getBody()).satisfies(problem -> {
            assertThat(problem).containsEntry("type", "about:blank")
                               .containsEntry("status", 400)
                               .containsEntry("title", "Bad Request")
                               .doesNotContainKeys("instance", "detail")
                               .containsEntry("category", "USER_INPUT")
                               .containsEntry("violations", List.of(java.util.Map.of("code", "LABEL_EMPTY", "path",
                                       "/label", "message", "Label must not be empty.")));
        });
        assertThat(response.getHeaders()
                           .getContentType()).hasToString("application/problem+json");
    }

    @Test
    void shouldNotExposeViolationData_whenFailureIsNotActionable() {
        ResponseEntity<Map<String, Object>> response = RestProblems.response(HttpStatus.INTERNAL_SERVER_ERROR,
                List.of(new ValidationViolation("SECRET", "password=secret", "/private")));

        assertThat(response.getBody()).containsOnlyKeys("type", "title", "status", "category")
                                      .containsEntry("category", "SERVER");
    }

    @Test
    void shouldSeparateFixableFromUnfixableConflict() {
        assertThat(RestProblems.response(HttpStatus.CONFLICT)
                               .getBody()).containsEntry("category", "CONFLICT");
        assertThat(RestProblems
                               .response(HttpStatus.CONFLICT,
                                       List.of(new ValidationViolation("DUPLICATE_LABEL", "Choose another label.",
                                               "/label")))
                               .getBody()).containsEntry("category", "USER_INPUT");
    }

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
