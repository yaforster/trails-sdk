package io.github.yaforster.trails.core.test.action.value;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FixedValueInstructionTest {

    @DisplayName("Should return same string when given regular string")
    @Test
    void givenRegularString_shouldReturnSameString() {
        var input = "hello-world";
        var instruction = new FixedValueInstruction(input);
        String result = instruction.computeValue();
        Assertions.assertEquals(input, result);
    }

    @DisplayName("Should return empty string when given empty string")
    @Test
    void givenEmptyString_shouldReturnEmptyString() {
        var instruction = new FixedValueInstruction("");
        String result = instruction.computeValue();
        Assertions.assertEquals("", result);
    }

    @DisplayName("Should return same whitespace when given whitespace string")
    @Test
    void givenWhitespaceString_shouldReturnSameWhitespace() {
        var instruction = new FixedValueInstruction("   ");
        String result = instruction.computeValue();
        Assertions.assertEquals("   ", result);
    }

    @DisplayName("Should return same unicode string when given unicode string")
    @Test
    void givenUnicodeString_shouldReturnSameUnicodeString() {
        var input = "ÃƒÂ¤Ã‚Â½Ã‚Â ÃƒÂ¥Ã‚Â¥Ã‚Â½ÃƒÂ¤Ã‚Â¸Ã¢â‚¬â€œÃƒÂ§Ã¢â‚¬Â¢Ã…â€™ÃƒÂ°Ã…Â¸Ã…â€™Ã‚Â";
        var instruction = new FixedValueInstruction(input);
        String result = instruction.computeValue();
        Assertions.assertEquals(input, result);
    }

    @DisplayName("Should return null when given null")
    @Test
    void givenNull_shouldReturnNull() {
        var instruction = new FixedValueInstruction(null);
        String result = instruction.computeValue();
        Assertions.assertNull(result);
    }

}
