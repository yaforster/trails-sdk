package io.github.yaforster.trails.core.timing;

/** Fixed operation names keep timing logs free of browser data and unbounded labels. */
public enum TimedOperation {
    TEST_PATH,
    ACTION,
    SESSION_CREATION,
    NAVIGATION,
    SCREENSHOT,
    DOWNLOADS,
    BROWSER_CLEANUP,
    BROWSER_QUIT,
    DOWNLOAD_CLEANUP,
    PERSISTENCE,
    TERMINAL_PUBLICATION,
    NOTIFICATION_DISPATCH,
    NOTIFICATION_DELIVERY;

    boolean includeInRunSummary() {
        // Delivery happens asynchronously and may finish after the run summary.
        return this != NOTIFICATION_DELIVERY;
    }
}
