package io.github.yaforster.trails.sdk.composition;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class AdapterIdTest {

    @DisplayName("Should reject identifier outside the published format")
    @Test
    void shouldRejectIdentifierOutsideThePublishedFormat() {
        assertThatIllegalArgumentException().isThrownBy(() -> new AdapterId("SMTP notifier"));
    }

}
