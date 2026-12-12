package io.github.yaforster.trails.sdk.host.execution;

import java.util.concurrent.Semaphore;

/** Reserves the bounded active-plus-queued run capacity as one admission decision. */
final class TestRunCapacity {
    private final int maximumOutstandingRuns;
    private final Semaphore permits;

    TestRunCapacity(int maximumConcurrentRuns, int queueCapacity) {
        this.maximumOutstandingRuns = Math.addExact(maximumConcurrentRuns, queueCapacity);
        this.permits = new Semaphore(maximumOutstandingRuns, true);
    }

    void reserve(int runCount) {
        ensureWithinMaximum(runCount);
        if (!permits.tryAcquire(runCount)) {
            throw TestRunCapacityException.temporarilyFull();
        }
    }

    void ensureWithinMaximum(int runCount) {
        if (runCount > maximumOutstandingRuns) {
            throw TestRunCapacityException.exceedsMaximum(runCount, maximumOutstandingRuns);
        }
    }

    void release() {
        permits.release();
    }
}
