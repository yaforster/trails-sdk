package io.github.yaforster.trails.core.timing;

import org.junit.jupiter.api.DisplayName;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import io.github.yaforster.trails.core.test.Browser;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExecutionTimingTest {

    @Test
    @DisplayName("Timing preserves the original failure")
    void shouldPreserveOriginalFailure() {
        RuntimeException failure = new IllegalStateException("private-sentinel");
        AtomicLong nanos = new AtomicLong(Long.MAX_VALUE - 500_000);
        try (LogCapture logs = new LogCapture()) {
            assertThatThrownBy(() -> ExecutionTiming.measure(TimedOperation.NAVIGATION, () -> {
                nanos.addAndGet(6_000_000_000L);
                throw failure;
            }, nanos::get)).isSameAs(failure);
        }
    }

    @Test
    @DisplayName("Timing warns for slow failure")
    void shouldWarnForSlowFailure() {
        AtomicLong nanos = new AtomicLong();
        try (LogCapture logs = new LogCapture()) {
            assertThatThrownBy(() -> ExecutionTiming.measure(TimedOperation.NAVIGATION, () -> {
                nanos.addAndGet(6_000_000_000L);
                throw new IllegalStateException("private-sentinel");
            }, nanos::get)).isInstanceOf(IllegalStateException.class);

            assertThat(logs.events).anyMatch(event -> event.getLevel() == Level.WARN);
        }
    }

    @Test
    @DisplayName("Timing records the operation name")
    void shouldRecordOperationName() {
        AtomicLong nanos = new AtomicLong();
        try (LogCapture logs = new LogCapture()) {
            assertThatThrownBy(() -> ExecutionTiming.measure(TimedOperation.NAVIGATION, () -> {
                nanos.addAndGet(6_000_000_000L);
                throw new IllegalStateException("private-sentinel");
            }, nanos::get)).isInstanceOf(IllegalStateException.class);

            assertThat(logs.events).anySatisfy(event -> assertThat(event.getFormattedMessage()).contains("NAVIGATION"));
        }
    }

    @Test
    @DisplayName("Timing records operation duration in milliseconds")
    void shouldRecordOperationDuration() {
        AtomicLong nanos = new AtomicLong();
        try (LogCapture logs = new LogCapture()) {
            assertThatThrownBy(() -> ExecutionTiming.measure(TimedOperation.NAVIGATION, () -> {
                nanos.addAndGet(6_000_000_000L);
                throw new IllegalStateException("private-sentinel");
            }, nanos::get)).isInstanceOf(IllegalStateException.class);

            assertThat(logs.events).anySatisfy(
                    event -> assertThat(event.getFormattedMessage()).contains("durationMs=6000"));
        }
    }

    @Test
    @DisplayName("Timing records abnormal return")
    void shouldRecordAbnormalReturn() {
        AtomicLong nanos = new AtomicLong();
        try (LogCapture logs = new LogCapture()) {
            assertThatThrownBy(() -> ExecutionTiming.measure(TimedOperation.NAVIGATION, () -> {
                nanos.addAndGet(6_000_000_000L);
                throw new IllegalStateException("private-sentinel");
            }, nanos::get)).isInstanceOf(IllegalStateException.class);

            assertThat(logs.events).anySatisfy(
                    event -> assertThat(event.getFormattedMessage()).contains("returnedNormally=false"));
        }
    }

    @Test
    @DisplayName("Timing omits the private failure message")
    void shouldOmitPrivateFailureMessage() {
        AtomicLong nanos = new AtomicLong();
        try (LogCapture logs = new LogCapture()) {
            assertThatThrownBy(() -> ExecutionTiming.measure(TimedOperation.NAVIGATION, () -> {
                nanos.addAndGet(6_000_000_000L);
                throw new IllegalStateException("private-sentinel");
            }, nanos::get)).isInstanceOf(IllegalStateException.class);

            assertThat(logs.events).anySatisfy(
                    event -> assertThat(event.getFormattedMessage()).doesNotContain("private-sentinel"));
        }
    }

    @Test
    @DisplayName("Timing omits the failure throwable")
    void shouldOmitFailureThrowable() {
        AtomicLong nanos = new AtomicLong();
        try (LogCapture logs = new LogCapture()) {
            assertThatThrownBy(() -> ExecutionTiming.measure(TimedOperation.NAVIGATION, () -> {
                nanos.addAndGet(6_000_000_000L);
                throw new IllegalStateException("private-sentinel");
            }, nanos::get)).isInstanceOf(IllegalStateException.class);

            assertThat(logs.events).anySatisfy(event -> assertThat(event.getThrowableProxy()).isNull());
        }
    }

    @Test
    @DisplayName("Timing propagates run identity to worker")
    void shouldPropagateRunIdentityToWorker() throws Exception {
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        ExecutorService worker = Executors.newSingleThreadExecutor();
        AtomicInteger completed = new AtomicInteger();
        try (LogCapture logs = new LogCapture()) {
            for (UUID id : List.of(first, second)) {
                ExecutionTiming.run(id, 12L, () -> {
                    var context = ExecutionTiming.capture();
                    try {
                        worker.submit(
                                () -> ExecutionTiming.inContext(context, () -> ExecutionTiming.inPath(Browser.FIREFOX,
                                        2, () -> ExecutionTiming.inAction(3, () -> {
                                            assertThat(ExecutionTiming.capture()
                                                                      .orElseThrow()
                                                                      .executionId()).isEqualTo(id);
                                            ExecutionTiming.measure(TimedOperation.SCREENSHOT,
                                                    completed::incrementAndGet);
                                            return null;
                                        }))))
                              .get();
                    } catch (Exception exception) {
                        throw new AssertionError(exception);
                    }
                });
            }
            assertThat(completed).hasValue(2);
        } finally {
            worker.shutdownNow();
        }
    }

    @Test
    @DisplayName("Timing restores reused worker context")
    void shouldRestoreReusedWorkerContext() throws Exception {
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        ExecutorService worker = Executors.newSingleThreadExecutor();
        AtomicInteger completed = new AtomicInteger();
        try (LogCapture logs = new LogCapture()) {
            for (UUID id : List.of(first, second)) {
                ExecutionTiming.run(id, 12L, () -> {
                    var context = ExecutionTiming.capture();
                    try {
                        worker.submit(
                                () -> ExecutionTiming.inContext(context, () -> ExecutionTiming.inPath(Browser.FIREFOX,
                                        2, () -> ExecutionTiming.inAction(3, () -> {
                                            ExecutionTiming.measure(TimedOperation.SCREENSHOT,
                                                    completed::incrementAndGet);
                                            return null;
                                        }))))
                              .get();
                        assertThat(worker.submit(() -> ExecutionTiming.capture()
                                                                      .isEmpty())
                                         .get()).isTrue();
                    } catch (Exception exception) {
                        throw new AssertionError(exception);
                    }
                });
            }
            assertThat(completed).hasValue(2);
        } finally {
            worker.shutdownNow();
        }
    }

    @Test
    @DisplayName("Timing records separate run summaries")
    void shouldRecordSeparateRunSummaries() throws Exception {
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        ExecutorService worker = Executors.newSingleThreadExecutor();
        AtomicInteger completed = new AtomicInteger();
        try (LogCapture logs = new LogCapture()) {
            for (UUID id : List.of(first, second)) {
                ExecutionTiming.run(id, 12L, () -> {
                    var context = ExecutionTiming.capture();
                    try {
                        worker.submit(
                                () -> ExecutionTiming.inContext(context, () -> ExecutionTiming.inPath(Browser.FIREFOX,
                                        2, () -> ExecutionTiming.inAction(3, () -> {
                                            ExecutionTiming.measure(TimedOperation.SCREENSHOT,
                                                    completed::incrementAndGet);
                                            return null;
                                        }))))
                              .get();
                    } catch (Exception exception) {
                        throw new AssertionError(exception);
                    }
                });
            }
            assertThat(completed).hasValue(2);
            for (UUID id : List.of(first, second)) {
                assertThat(logs.events.stream()
                                      .filter(event -> event.getLevel() == Level.INFO)
                                      .map(ILoggingEvent::getFormattedMessage)
                                      .filter(message -> message.contains(id.toString()))
                                      .toList()).singleElement()
                                                .asString()
                                                .contains("wallMs=", "SCREENSHOT", "count=1");
            }
        } finally {
            worker.shutdownNow();
        }
    }

    @Test
    @DisplayName("Timing logs action path identity")
    void shouldLogActionPathIdentity() throws Exception {
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        ExecutorService worker = Executors.newSingleThreadExecutor();
        AtomicInteger completed = new AtomicInteger();
        try (LogCapture logs = new LogCapture()) {
            for (UUID id : List.of(first, second)) {
                ExecutionTiming.run(id, 12L, () -> {
                    var context = ExecutionTiming.capture();
                    try {
                        worker.submit(
                                () -> ExecutionTiming.inContext(context, () -> ExecutionTiming.inPath(Browser.FIREFOX,
                                        2, () -> ExecutionTiming.inAction(3, () -> {
                                            ExecutionTiming.measure(TimedOperation.SCREENSHOT,
                                                    completed::incrementAndGet);
                                            return null;
                                        }))))
                              .get();
                    } catch (Exception exception) {
                        throw new AssertionError(exception);
                    }
                });
            }
            assertThat(completed).hasValue(2);
            for (UUID id : List.of(first, second)) {
                assertThat(logs.events.stream()
                                      .map(ILoggingEvent::getFormattedMessage)
                                      .filter(message -> message.contains(id.toString()))
                                      .toList()).anyMatch(
                                              message -> message.contains(
                                                      "browser=FIREFOX path=2 action=3 operation=SCREENSHOT"));
            }
        } finally {
            worker.shutdownNow();
        }
    }

    @Test
    @DisplayName("Timing clears caller context after run")
    void shouldClearCallerContextAfterRun() throws Exception {
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        ExecutorService worker = Executors.newSingleThreadExecutor();
        AtomicInteger completed = new AtomicInteger();
        try (LogCapture logs = new LogCapture()) {
            for (UUID id : List.of(first, second)) {
                ExecutionTiming.run(id, 12L, () -> {
                    var context = ExecutionTiming.capture();
                    try {
                        worker.submit(
                                () -> ExecutionTiming.inContext(context, () -> ExecutionTiming.inPath(Browser.FIREFOX,
                                        2, () -> ExecutionTiming.inAction(3, () -> {
                                            ExecutionTiming.measure(TimedOperation.SCREENSHOT,
                                                    completed::incrementAndGet);
                                            return null;
                                        }))))
                              .get();
                    } catch (Exception exception) {
                        throw new AssertionError(exception);
                    }
                });
            }
            assertThat(completed).hasValue(2);
        } finally {
            worker.shutdownNow();
        }
        assertThat(ExecutionTiming.capture()).isEmpty();
    }

    @DisplayName("Isolates overlapping runs and their path totals")
    @Test
    void isolatesOverlappingRunsAndTheirPathTotals() throws Exception {
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        CyclicBarrier overlap = new CyclicBarrier(2);
        ExecutorService workers = Executors.newFixedThreadPool(2);
        try (LogCapture logs = new LogCapture()) {
            var tasks = List.of(first, second)
                            .stream()
                            .map(id -> workers.submit(() -> ExecutionTiming.run(id, 1L, () -> {
                                try {
                                    overlap.await(5, TimeUnit.SECONDS);
                                    ExecutionTiming.inPath(Browser.CHROME, 1,
                                            () -> ExecutionTiming.measure(TimedOperation.ACTION, () -> 1));
                                } catch (Exception exception) {
                                    throw new AssertionError(exception);
                                }
                            })))
                            .toList();
            for (var task : tasks) {
                task.get(10, TimeUnit.SECONDS);
            }
            for (UUID id : List.of(first, second)) {
                assertThat(logs.events.stream()
                                      .filter(event -> event.getLevel() == Level.INFO)
                                      .map(ILoggingEvent::getFormattedMessage)
                                      .filter(message -> message.contains(id.toString()))
                                      .toList()).singleElement()
                                                .asString()
                                                .contains("ACTION=Measurement[count=1");
            }
        } finally {
            workers.shutdownNow();
        }
    }

    @DisplayName("Restores context when nested work throws")
    @Test
    void restoresContextWhenNestedWorkThrows() {
        ExecutionTiming.run(UUID.randomUUID(), 1L, () -> {
            var original = ExecutionTiming.capture();
            assertThatThrownBy(() -> ExecutionTiming.inContext(java.util.Optional.empty(), () -> {
                throw new IllegalArgumentException();
            })).isInstanceOf(IllegalArgumentException.class);
            assertThat(ExecutionTiming.capture()).isEqualTo(original);
        });
        assertThat(ExecutionTiming.capture()).isEmpty();
    }

    private static final class LogCapture implements AutoCloseable {
        private final Logger logger = (Logger) LoggerFactory.getLogger(ExecutionTiming.class);
        private final Level previousLevel = logger.getLevel();
        private final List<ILoggingEvent> events = new ArrayList<>();
        private final AppenderBase<ILoggingEvent> appender = new AppenderBase<>() {
            @Override
            protected void append(ILoggingEvent event) {
                synchronized (events) {
                    events.add(event);
                }
            }
        };

        private LogCapture() {
            logger.setLevel(Level.DEBUG);
            appender.start();
            logger.addAppender(appender);
        }

        @Override
        public void close() {
            logger.detachAppender(appender);
            appender.stop();
            logger.setLevel(previousLevel);
        }
    }
}
