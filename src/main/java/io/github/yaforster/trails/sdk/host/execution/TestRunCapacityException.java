package io.github.yaforster.trails.sdk.host.execution;

/** Signals whether a start request can never fit or only cannot fit at the moment. */
public final class TestRunCapacityException extends RuntimeException {
    private final boolean exceedsMaximumCapacity;

    private TestRunCapacityException(String message, boolean exceedsMaximumCapacity) {
        super(message);
        this.exceedsMaximumCapacity = exceedsMaximumCapacity;
    }

    public static TestRunCapacityException exceedsMaximum(int requested, int maximum) {
        return new TestRunCapacityException("Requested " + requested + " runs exceeds configured maximum " + maximum,
                true);
    }

    public static TestRunCapacityException temporarilyFull() {
        return new TestRunCapacityException("Test execution capacity is temporarily full", false);
    }

    public boolean exceedsMaximumCapacity() {
        return exceedsMaximumCapacity;
    }
}
