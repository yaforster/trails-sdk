package io.github.yaforster.trails.core.test.action.browser;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ViewportCoordinatesTest {

    @DisplayName("Constructor accepts non negative coordinates")
    @Test
    void constructor_acceptsNonNegativeCoordinates() {
        assertDoesNotThrow(() -> new ViewportCoordinates(0, Integer.MAX_VALUE));
    }

    @DisplayName("Constructor rejects negative coordinates")
    @Test
    void constructor_rejectsNegativeCoordinates() {
        assertThrows(IllegalArgumentException.class, () -> new ViewportCoordinates(-1, 0));
    }

}
