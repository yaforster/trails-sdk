package io.github.yaforster.trails.adapter.api.rest.deletion;

import io.github.yaforster.trails.adapter.api.rest.model.LinkDTO;
import io.github.yaforster.trails.core.deletion.DeletionFailure;
import io.github.yaforster.trails.core.deletion.DeletionNotFound;
import io.github.yaforster.trails.core.deletion.DeletionSuccess;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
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
    @DisplayName("Successful deletion returns success flag")
    void shouldReturnSuccessFlagForSuccessfulDeletion() {
        var response = DeletionResponseMapper.toDto(new DeletionSuccess(12L), NOT_FOUND_LINKS);

        assertTrue(response.getDeletionResult());
    }

    @Test
    @DisplayName("Successful deletion returns requested identifier")
    void shouldReturnRequestedIdentifierForSuccessfulDeletion() {
        var response = DeletionResponseMapper.toDto(new DeletionSuccess(12L), NOT_FOUND_LINKS);

        assertEquals(12L, response.getDeletionRequestedForID());
    }

    @Test
    @DisplayName("Successful deletion returns message")
    void shouldReturnMessageForSuccessfulDeletion() {
        var response = DeletionResponseMapper.toDto(new DeletionSuccess(12L), NOT_FOUND_LINKS);

        assertEquals("Database entry was successfully deleted.", response.getMessage());
    }

    @Test
    @DisplayName("Successful deletion returns no recovery links")
    void shouldReturnNoRecoveryLinksForSuccessfulDeletion() {
        var response = DeletionResponseMapper.toDto(new DeletionSuccess(12L), NOT_FOUND_LINKS);

        assertTrue(response.getLinks()
                           .isEmpty());
    }

    @Test
    @DisplayName("Successful deletion returns HTTP status")
    void shouldReturnHTTPStatusForSuccessfulDeletion() {
        var response = DeletionResponseMapper.toDto(new DeletionSuccess(12L), NOT_FOUND_LINKS);

        assertEquals(HttpStatus.OK, DeletionResponseMapper.status(new DeletionSuccess(12L)));
    }

    @DisplayName("Should raise not found instead of sending deletion DTO when resource is missing")
    @Test
    void shouldRaiseNotFoundInsteadOfSendingDeletionDtoWhenResourceIsMissing() {
        assertThatThrownBy(() -> DeletionResponseMapper.status(new DeletionNotFound(12L))).isInstanceOfSatisfying(
                ResponseStatusException.class,
                exception -> assertEquals(HttpStatus.NOT_FOUND.value(), exception.getStatusCode()
                                                                                 .value()));
    }

    @DisplayName("Should raise non actionable conflict instead of sending failure message")
    @Test
    void shouldRaiseNonActionableConflictInsteadOfSendingFailureMessage() {
        assertThatThrownBy(
                () -> DeletionResponseMapper.status(new DeletionFailure(12L, "secret", null))).isInstanceOfSatisfying(
                        ResponseStatusException.class,
                        exception -> assertEquals(HttpStatus.CONFLICT.value(), exception.getStatusCode()
                                                                                        .value()));
    }

    @DisplayName("Should raise safe server failure when deletion fails technically")
    @Test
    void shouldRaiseSafeServerFailureWhenDeletionFailsTechnically() {
        assertThatThrownBy(() -> DeletionResponseMapper.status(
                new DeletionFailure(12L, new IllegalStateException("secret")))).isInstanceOfSatisfying(
                        ResponseStatusException.class,
                        exception -> assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), exception.getStatusCode()
                                                                                                     .value()));
    }

}
