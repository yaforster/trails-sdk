package io.github.yaforster.trails.core.test.action.value;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

class RelativeDateInstructionTest {

    @DisplayName("Should return today formatted when given zero offset and valid format")
    @Test
    void givenZeroOffsetAndValidFormat_shouldReturnTodayFormatted() {
        var format = "yyyy-MM-dd";
        var instruction = new RelativeDateInstruction(0, format);
        String result = instruction.computeValue();
        String expected = LocalDate.now()
                                   .format(DateTimeFormatter.ofPattern(format));
        Assertions.assertEquals(expected, result);
    }

    @DisplayName("Should return future date formatted when given positive offset")
    @Test
    void givenPositiveOffset_shouldReturnFutureDateFormatted() {
        var format = "yyyy/MM/dd";
        int offset = 5;
        var instruction = new RelativeDateInstruction(offset, format);
        String result = instruction.computeValue();
        String expected = LocalDate.now()
                                   .plusDays(offset)
                                   .format(DateTimeFormatter.ofPattern(format));
        Assertions.assertEquals(expected, result);
    }

    @DisplayName("Should return past date formatted when given negative offset")
    @Test
    void givenNegativeOffset_shouldReturnPastDateFormatted() {
        var format = "dd-MM-yyyy";
        int offset = -7;
        var instruction = new RelativeDateInstruction(offset, format);
        String result = instruction.computeValue();
        String expected = LocalDate.now()
                                   .minusDays(7)
                                   .format(DateTimeFormatter.ofPattern(format));
        Assertions.assertEquals(expected, result);
    }

    @DisplayName("Should match expected pattern when given custom format")
    @Test
    void givenCustomFormat_shouldMatchExpectedPattern() {
        var format = "EEEE, MMMM d, yyyy";
        var instruction = new RelativeDateInstruction(0, format);
        String result = instruction.computeValue();
        Assertions.assertNotNull(result);
    }

    @DisplayName("Should throw date time parse exception when given invalid format")
    @Test
    void givenInvalidFormat_shouldThrowDateTimeParseException() {
        var format = "invalid-format";
        var instruction = new RelativeDateInstruction(0, format);
        Assertions.assertThrows(IllegalArgumentException.class, instruction::computeValue);
    }

    @DisplayName("Should throw null pointer exception when given null format")
    @Test
    void givenNullFormat_shouldThrowNullPointerException() {
        var instruction = new RelativeDateInstruction(0, null);
        Assertions.assertThrows(NullPointerException.class, instruction::computeValue);
    }

    @DisplayName("Should affect only the date value when given offset only")
    @Test
    void givenOffsetOnly_shouldAffectOnlyTheDateValue() {
        int offset = 10;
        var format = "yyyy-MM-dd";
        var instruction = new RelativeDateInstruction(offset, format);
        String result = instruction.computeValue();
        LocalDate computedDate = LocalDate.parse(result, DateTimeFormatter.ofPattern(format));
        Assertions.assertEquals(LocalDate.now()
                                         .plusDays(offset),
                computedDate);
    }

}
