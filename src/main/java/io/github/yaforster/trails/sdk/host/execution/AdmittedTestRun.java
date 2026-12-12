package io.github.yaforster.trails.sdk.host.execution;

import java.util.concurrent.atomic.AtomicBoolean;

/** Gives an admitted run exactly one owner: execution or cancellation before start. */
final class AdmittedTestRun implements Runnable {
    private final AtomicBoolean claimed = new AtomicBoolean();
    private final Runnable execute;
    private final Runnable cancel;
    private final Runnable releaseCapacity;

    AdmittedTestRun(Runnable execute, Runnable cancel, Runnable releaseCapacity) {
        this.execute = execute;
        this.cancel = cancel;
        this.releaseCapacity = releaseCapacity;
    }

    @Override
    public void run() {
        if (claimed.compareAndSet(false, true)) {
            try {
                execute.run();
            } finally {
                releaseCapacity.run();
            }
        }
    }

    void cancelBeforeStart() {
        if (claimed.compareAndSet(false, true)) {
            try {
                cancel.run();
            } finally {
                releaseCapacity.run();
            }
        }
    }
}
