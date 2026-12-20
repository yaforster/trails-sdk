package io.github.yaforster.trails.core.deletion;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DeletionFailureTest {

    @DisplayName("Should use safe message when created from exception")
    @Test
    void shouldUseSafeMessage_whenCreatedFromException() {
        DeletionFailure failure = new DeletionFailure(1L,
                new IllegalStateException("io.github.yaforster.trails.DatabaseService failed"));

        assertEquals("The requested item could not be deleted.", failure.message());
    }

}
