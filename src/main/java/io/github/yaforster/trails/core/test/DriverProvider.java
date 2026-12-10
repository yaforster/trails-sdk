package io.github.yaforster.trails.core.test;

import java.util.Optional;

@FunctionalInterface
public interface DriverProvider {

    Optional<BrowserExecution> createDriver();

    /**
     * Creates a browser session that may defer initial document parsing when the first test step already waits.
     * Providers that do not support this optimization keep their existing behavior.
     */
    default Optional<BrowserExecution> createDriver(boolean deferInitialDocumentParsing) {
        return createDriver();
    }

}
