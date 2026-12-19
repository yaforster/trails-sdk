package io.github.yaforster.trails.sdk.notification;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import io.github.yaforster.trails.core.data.ResultIndicator;
import io.github.yaforster.trails.core.data.TestRunTerminalStatus;
import io.github.yaforster.trails.core.test.Browser;
import io.github.yaforster.trails.core.timing.ExecutionTiming;
import io.github.yaforster.trails.sdk.composition.AdapterId;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExecutionLogContextTest {
    private static final org.slf4j.Logger LOG = LoggerFactory.getLogger(ExecutionLogContextTest.class);

    @Test
    void isolatesConcurrentRunsAndRestoresWorkerContextAfterExceptions() throws Exception {
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        CyclicBarrier overlap = new CyclicBarrier(2);
        try (LogCapture logs = new LogCapture(); var workers = Executors.newFixedThreadPool(2)) {
            var tasks = List.of(first, second)
                            .stream()
                            .map(id -> workers.submit(() -> {
                                MDC.put("host", "preserved");
                                MDC.put("executionId", "previous");
                                try {
                                    ExecutionTiming.run(id, 10L, 20L, 30L, () -> {
                                        await(overlap);
                                        LOG.info("run");
                                        assertThatThrownBy(() -> ExecutionTiming.inPath(Browser.FIREFOX, 2,
                                                () -> ExecutionTiming.inAction(3, () -> {
                                                    LOG.info("action");
                                                    throw new IllegalStateException();
                                                }))).isInstanceOf(IllegalStateException.class);
                                        LOG.info("after action");
                                    });
                                    assertThat(MDC.get("executionId")).isEqualTo("previous");
                                    assertThat(MDC.get("host")).isEqualTo("preserved");
                                    assertThat(MDC.get("browser")).isNull();
                                    LOG.info("after run");
                                } finally {
                                    MDC.remove("executionId");
                                    MDC.remove("host");
                                }
                            }))
                            .toList();
            for (var task : tasks) {
                task.get(10, TimeUnit.SECONDS);
            }
            for (UUID id : List.of(first, second)) {
                var action = logs.events()
                                 .stream()
                                 .filter(event -> event.getMessage()
                                                       .equals("action"))
                                 .map(ILoggingEvent::getMDCPropertyMap)
                                 .filter(values -> id.toString()
                                                     .equals(values.get("executionId")))
                                 .toList();
                assertThat(action).singleElement()
                                  .satisfies(values -> assertThat(values).containsEntry("applicationId", "10")
                                                                         .containsEntry("stageId", "20")
                                                                         .containsEntry("testPlanId", "30")
                                                                         .containsEntry("browser", "FIREFOX")
                                                                         .containsEntry("path", "2")
                                                                         .containsEntry("action", "3")
                                                                         .containsEntry("host", "preserved"));
            }
            assertThat(logs.events()
                           .stream()
                           .filter(event -> event.getMessage()
                                                 .equals("after action"))
                           .map(ILoggingEvent::getMDCPropertyMap)).allSatisfy(
                                   values -> assertThat(values).doesNotContainKeys("browser", "path", "action")
                                                               .containsKey("executionId"));
            assertThat(logs.events()
                           .stream()
                           .filter(event -> event.getMessage()
                                                 .startsWith("Execution timing"))
                           .map(ILoggingEvent::getMDCPropertyMap)).hasSize(2)
                                                                  .allSatisfy(
                                                                          values -> assertThat(values).containsEntry(
                                                                                  "testPlanId", "30"));
            assertThat(logs.events()
                           .stream()
                           .filter(event -> event.getMessage()
                                                 .equals("after run"))
                           .map(ILoggingEvent::getMDCPropertyMap)).allSatisfy(
                                   values -> assertThat(values).containsEntry("executionId", "previous")
                                                               .doesNotContainKeys("testPlanId", "path"));
        }
    }

    @Test
    void propagatesToNotificationAfterRunAndClearsReusedWorker() throws Exception {
        UUID id = UUID.randomUUID();
        CountDownLatch delivered = new CountDownLatch(1);
        Notifier notifier = new Notifier() {
            @Override
            public AdapterId adapterId() {
                return new AdapterId("test");
            }

            @Override
            public void notify(TerminalRunNotification notification) {
                LOG.info("delivery");
                delivered.countDown();
            }
        };
        try (LogCapture logs = new LogCapture();
                NotifierDispatcher dispatcher = new NotifierDispatcher(List.of(notifier),
                        new NotifierDispatchLimits(1, 2, Duration.ofSeconds(2)))) {
            ExecutionTiming.run(id, 10L, 20L, 30L, () -> dispatcher.dispatch(notification(id)));
            assertThat(delivered.await(5, TimeUnit.SECONDS)).isTrue();
            dispatcher.dispatch(notification(UUID.randomUUID()));
            dispatcher.close();
            var deliveries = logs.events()
                                 .stream()
                                 .filter(event -> event.getMessage()
                                                       .equals("delivery"))
                                 .map(ILoggingEvent::getMDCPropertyMap)
                                 .toList();
            assertThat(deliveries).hasSize(2);
            assertThat(deliveries.getFirst()).containsEntry("executionId", id.toString())
                                             .containsEntry("testPlanId", "30");
            assertThat(deliveries.getLast()).doesNotContainKeys("executionId", "testPlanId", "browser", "path");
        }
    }

    @Test
    void logsNotifierFailuresWithTheOriginalExecutionIdentity() {
        UUID id = UUID.randomUUID();
        Notifier notifier = new Notifier() {
            @Override
            public AdapterId adapterId() {
                return new AdapterId("failing");
            }

            @Override
            public void notify(TerminalRunNotification notification) {
                throw new IllegalStateException("private details");
            }
        };
        try (LogCapture logs = new LogCapture()) {
            try (NotifierDispatcher dispatcher = new NotifierDispatcher(List.of(notifier),
                    new NotifierDispatchLimits(1, 2, Duration.ofSeconds(2)))) {
                ExecutionTiming.run(id, 10L, 20L, 30L, () -> dispatcher.dispatch(notification(id)));
            }
            var failure = logs.events()
                              .stream()
                              .filter(event -> event.getMessage()
                                                    .startsWith("Terminal notifier failed"))
                              .toList();
            assertThat(failure).singleElement()
                               .satisfies(event -> {
                                   assertThat(event.getLevel()).isEqualTo(Level.WARN);
                                   assertThat(event.getMDCPropertyMap()).containsEntry("executionId", id.toString())
                                                                        .containsEntry("testPlanId", "30");
                                   assertThat(event.getFormattedMessage()).doesNotContain("private details");
                               });
        }
    }

    private static TerminalRunNotification notification(UUID id) {
        return new TerminalRunNotification(id, 1, TestRunTerminalStatus.COMPLETED, ResultIndicator.SUCCESS,
                Optional.empty(), Optional.empty());
    }

    private static void await(CyclicBarrier barrier) {
        try {
            barrier.await(5, TimeUnit.SECONDS);
        } catch (Exception exception) {
            throw new AssertionError(exception);
        }
    }

    private static final class LogCapture implements AutoCloseable {
        private final Logger logger = (Logger) LOG;
        private final Logger timing = (Logger) LoggerFactory.getLogger(ExecutionTiming.class);
        private final Logger notifier = (Logger) LoggerFactory.getLogger(NotifierDispatcher.class);
        private final Level previousLevel = logger.getLevel();
        private final List<ILoggingEvent> events = new ArrayList<>();
        private final AppenderBase<ILoggingEvent> appender = new AppenderBase<>() {
            @Override
            protected void append(ILoggingEvent event) {
                event.prepareForDeferredProcessing();
                synchronized (events) {
                    events.add(event);
                }
            }
        };

        private LogCapture() {
            logger.setLevel(Level.INFO);
            appender.start();
            logger.addAppender(appender);
            timing.addAppender(appender);
            notifier.addAppender(appender);
        }

        private List<ILoggingEvent> events() {
            synchronized (events) {
                return List.copyOf(events);
            }
        }

        @Override
        public void close() {
            logger.detachAppender(appender);
            timing.detachAppender(appender);
            notifier.detachAppender(appender);
            appender.stop();
            logger.setLevel(previousLevel);
        }
    }
}
