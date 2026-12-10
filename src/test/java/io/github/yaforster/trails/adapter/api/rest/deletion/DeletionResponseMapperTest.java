package io.github.yaforster.trails.adapter.api.rest.deletion;

import io.github.yaforster.trails.adapter.api.rest.model.LinkDTO;
import io.github.yaforster.trails.core.deletion.DeletionFailure;
import io.github.yaforster.trails.core.deletion.DeletionNotFound;
import io.github.yaforster.trails.core.deletion.DeletionSuccess;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DeletionResponseMapperTest {

    private static final Map<String, LinkDTO> NOT_FOUND_LINKS = Map.of("collection",
            new LinkDTO().href("/api/applications?page=0&size=20&includeRetired=false")
                         .method("GET")
                         .templated(false));

    @Test
    void shouldMapSuccessfulDeletionWithoutRecoveryLinks() {
        var response = DeletionResponseMapper.toDto(new DeletionSuccess(12L), NOT_FOUND_LINKS);

        assertTrue(response.getDeletionResult());
        assertEquals(12L, response.getDeletionRequestedForID());
        assertEquals("Database entry was successfully deleted.", response.getMessage());
        assertTrue(response.getLinks()
                           .isEmpty());
        assertEquals(HttpStatus.OK, DeletionResponseMapper.status(new DeletionSuccess(12L)));
    }

    @Test
    void shouldRaiseNotFoundInsteadOfSendingDeletionDtoWhenResourceIsMissing() {
        assertThatThrownBy(() -> DeletionResponseMapper.status(new DeletionNotFound(12L))).isInstanceOfSatisfying(
                ResponseStatusException.class,
                exception -> assertEquals(HttpStatus.NOT_FOUND.value(), exception.getStatusCode()
                                                                                 .value()));
    }

    @Test
    void shouldRaiseNonActionableConflictInsteadOfSendingFailureMessage() {
        assertThatThrownBy(
                () -> DeletionResponseMapper.status(new DeletionFailure(12L, "secret", null))).isInstanceOfSatisfying(
                        ResponseStatusException.class,
                        exception -> assertEquals(HttpStatus.CONFLICT.value(), exception.getStatusCode()
                                                                                        .value()));
    }

    @Test
    void shouldRaiseSafeServerFailureWhenDeletionFailsTechnically() {
        assertThatThrownBy(() -> DeletionResponseMapper.status(
                new DeletionFailure(12L, new IllegalStateException("secret")))).isInstanceOfSatisfying(
                        ResponseStatusException.class,
                        exception -> assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), exception.getStatusCode()
                                                                                                     .value()));
    }

}
