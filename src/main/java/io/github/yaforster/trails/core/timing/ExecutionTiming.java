package io.github.yaforster.trails.core.timing;

import io.github.yaforster.trails.core.test.Browser;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.Supplier;
import java.util.function.LongSupplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Measures execution without exposing action arguments or browser data. */
public final class ExecutionTiming {
    private static final Logger LOGGER = LoggerFactory.getLogger(ExecutionTiming.class);
    private static final long SLOW_OPERATION_MILLIS = 5_000;
    private static final ThreadLocal<Context> CURRENT = new ThreadLocal<>();

    private ExecutionTiming() {}

    /** Captures the current context for explicit propagation to another worker. */
    public static Optional<Context> capture() {
        return Optional.ofNullable(CURRENT.get());
    }

    /** Restores the previous context even when a worker fails or is reused. */
    public static <T> T inContext(Optional<Context> context, Supplier<T> action) {
        Context previous = CURRENT.get();
        setContext(context.orElse(null));
        try {
            return ExecutionLogContext.inContext(context, action);
        } finally {
            setContext(previous);
        }
    }

    /** Owns the summary for one run, including failed runs. */
    public static void run(UUID executionId, Long testPlanId, Runnable action) {
        run(executionId, null, null, testPlanId, action);
    }

    /** Owns the summary and log identity for one admitted run. */
    public static void run(UUID executionId, Long applicationId, Long stageId, Long testPlanId, Runnable action) {
        RunMeasurements measurements = new RunMeasurements();
        Context context = new Context(executionId, Optional.ofNullable(applicationId), Optional.ofNullable(stageId),
                Optional.ofNullable(testPlanId), Optional.empty(), OptionalInt.empty(), OptionalInt.empty(),
                measurements);
        long start = System.nanoTime();
        inContext(Optional.of(context), () -> {
            try {
                action.run();
                return null;
            } finally {
                LOGGER.info("Execution timing executionId={} testPlanId={} wallMs={} inclusiveOperationTotalsMs={}",
                        executionId, testPlanId, elapsedMillis(start), measurements.totals());
            }
        });
    }

    /** Adds the browser and path identity while preserving the run context. */
    public static <T> T inPath(Browser browser, int path, Supplier<T> action) {
        Optional<Context> context = capture().map(current -> new Context(current.executionId(), current.applicationId(),
                current.stageId(), current.testPlanId(), Optional.of(browser), OptionalInt.of(path),
                OptionalInt.empty(), current.measurements()));
        return inContext(context, action);
    }

    /** Identifies an action by its position without logging its label or input. */
    public static <T> T inAction(int position, Supplier<T> action) {
        Optional<Context> context = capture().map(current -> new Context(current.executionId(), current.applicationId(),
                current.stageId(), current.testPlanId(), current.browser(), current.path(), OptionalInt.of(position),
                current.measurements()));
        return inContext(context, action);
    }

    public static <T> T measure(TimedOperation operation, Supplier<T> action) {
        return measure(operation, action, System::nanoTime);
    }

    static <T> T measure(TimedOperation operation, Supplier<T> action, LongSupplier nanoTime) {
        long start = nanoTime.getAsLong();
        boolean completed = false;
        try {
            T result = action.get();
            completed = true;
            return result;
        } finally {
            record(operation, nanoTime.getAsLong() - start, completed);
        }
    }

    public static void measure(TimedOperation operation, Runnable action) {
        measure(operation, () -> {
            action.run();
            return null;
        });
    }

    private static void record(TimedOperation operation, long nanos, boolean completed) {
        Context context = CURRENT.get();
        if (context != null && operation.includeInRunSummary()) {
            context.measurements()
                   .add(operation, nanos);
        }
        long millis = TimeUnit.NANOSECONDS.toMillis(nanos);
        String executionId = context == null
                ? "unavailable"
                : context.executionId()
                         .toString();
        String browser = context == null
                ? "unavailable"
                : context.browser()
                         .map(Enum::name)
                         .orElse("unavailable");
        String path = context == null || context.path()
                                                .isEmpty()
                                                        ? "unavailable"
                                                        : Integer.toString(context.path()
                                                                                  .getAsInt());
        String action = context == null || context.action()
                                                  .isEmpty()
                                                          ? "unavailable"
                                                          : Integer.toString(context.action()
                                                                                    .getAsInt());
        if (millis >= SLOW_OPERATION_MILLIS) {
            LOGGER.warn(
                    "Execution timing executionId={} browser={} path={} action={} operation={} durationMs={} returnedNormally={}",
                    executionId, browser, path, action, operation, millis, completed);
        } else {
            LOGGER.debug(
                    "Execution timing executionId={} browser={} path={} action={} operation={} durationMs={} returnedNormally={}",
                    executionId, browser, path, action, operation, millis, completed);
        }
    }

    private static long elapsedMillis(long start) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
    }

    private static void setContext(Context context) {
        if (context == null) {
            CURRENT.remove();
        } else {
            CURRENT.set(context);
        }
    }

    /** An opaque, transferable context for work belonging to an execution. */
    public record Context(UUID executionId, Optional<Long> applicationId, Optional<Long> stageId,
            Optional<Long> testPlanId, Optional<Browser> browser, OptionalInt path, OptionalInt action,
            RunMeasurements measurements) {
        /** Creates a context without application, stage, or plan metadata. */
        public Context(UUID executionId, Optional<Browser> browser, OptionalInt path, OptionalInt action,
                RunMeasurements measurements) {
            this(executionId, Optional.empty(), Optional.empty(), Optional.empty(), browser, path, action,
                    measurements);
        }
    }

    /** Thread-safe totals are accumulated work and may exceed the run's wall time. */
    public static final class RunMeasurements {
        private final Map<TimedOperation, OperationTotals> totals = new EnumMap<>(TimedOperation.class);

        private RunMeasurements() {
            for (TimedOperation operation : TimedOperation.values()) {
                totals.put(operation, new OperationTotals());
            }
        }

        private void add(TimedOperation operation, long nanos) {
            totals.get(operation)
                  .add(nanos);
        }

        private Map<TimedOperation, Measurement> totals() {
            Map<TimedOperation, Measurement> result = new EnumMap<>(TimedOperation.class);
            totals.forEach((operation, duration) -> {
                if (operation.includeInRunSummary() && duration.count.sum() > 0) {
                    result.put(operation,
                            new Measurement(duration.count.sum(), TimeUnit.NANOSECONDS.toMillis(duration.nanos.sum())));
                }
            });
            return result;
        }
    }

    private record Measurement(long count, long millis) {
    }

    private static final class OperationTotals {
        private final LongAdder count = new LongAdder();
        private final LongAdder nanos = new LongAdder();

        private void add(long duration) {
            nanos.add(duration);
            count.increment();
        }
    }
}
