package io.github.yaforster.trails.core.test.action.value;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class EnvInstructionTest {

    private static final String ENV_VAR_NAME = "TEST_ENV_VAR";
    private static final String SYS_PROP_NAME = "TEST_SYS_PROP";

    @DisplayName("Should return environment variable value if present")
    @Test
    void shouldReturnEnvironmentVariableValueIfPresent() {
        String expectedValue = "envValue";
        System.setProperty(ENV_VAR_NAME, expectedValue);
        EnvInstruction instruction = new EnvInstruction(ENV_VAR_NAME, "default");
        String value = instruction.computeValue();

        Assertions.assertEquals(expectedValue, value);
        System.clearProperty(ENV_VAR_NAME);
    }

    @DisplayName("Should return system property value if env is not present")
    @Test
    void shouldReturnSystemPropertyValueIfEnvIsNotPresent() {
        String expectedValue = "sysPropValue";
        System.clearProperty(SYS_PROP_NAME); // ensure clean state
        System.setProperty(SYS_PROP_NAME, expectedValue);
        EnvInstruction instruction = new EnvInstruction(SYS_PROP_NAME, "default");
        String value = instruction.computeValue();

        Assertions.assertEquals(expectedValue, value);
        System.clearProperty(SYS_PROP_NAME);
    }

    @DisplayName("Should return default value if neither env nor system property present")
    @Test
    void shouldReturnDefaultValueIfNeitherEnvNorSystemPropertyPresent() {
        String name = "NON_EXISTENT_VAR";
        String defaultValue = "fallback";
        EnvInstruction instruction = new EnvInstruction(name, defaultValue);
        String value = instruction.computeValue();

        Assertions.assertEquals(defaultValue, value);
    }

}
