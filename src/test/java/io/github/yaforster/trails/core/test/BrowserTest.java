package io.github.yaforster.trails.core.test;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BrowserTest {

    @DisplayName("Should map valid value when parse")
    @Test
    void parse_ShouldMapValidValue() {
        assertEquals(Browser.CHROME, Browser.parse("CHROME"));
        assertEquals(Browser.FIREFOX, Browser.parse("firefox"));
        assertEquals(Browser.EDGE, Browser.parse(" edge "));
    }

    @DisplayName("Should throw for null when parse")
    @Test
    void parse_ShouldThrowForNull() {
        assertThrows(IllegalArgumentException.class, () -> Browser.parse(null));
    }

    @DisplayName("Should throw for blank when parse")
    @Test
    void parse_ShouldThrowForBlank() {
        assertThrows(IllegalArgumentException.class, () -> Browser.parse(" "));
    }

    @DisplayName("Should throw for unsupported value when parse")
    @Test
    void parse_ShouldThrowForUnsupportedValue() {
        assertThrows(IllegalArgumentException.class, () -> Browser.parse("SAFARI"));
    }

}
