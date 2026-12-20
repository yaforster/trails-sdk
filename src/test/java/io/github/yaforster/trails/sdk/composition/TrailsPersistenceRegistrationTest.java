package io.github.yaforster.trails.sdk.composition;

import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TrailsPersistenceRegistrationTest {

    @DisplayName("Should reject an incomplete persistence port set")
    @Test
    void shouldRejectAnIncompletePersistencePortSet() {
        assertThatNullPointerException().isThrownBy(() -> new TrailsPersistenceRegistration.Ports(mock(), mock(),
                mock(), mock(), mock(), mock(), mock(), mock(), mock(), mock(), mock(), mock(), mock(), mock(), mock(),
                mock(), mock(), mock(), mock(), null));
    }

}
