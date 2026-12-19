package io.github.yaforster.trails.sdk.notification;

import org.junit.jupiter.api.DisplayName;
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
    @DisplayName("Associate concurrent action logs with their test plan")
    void shouldAssociateConcurrentActionLogsWithTheirTestPlan() throws Exception {
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        CyclicBarrier overlap = new CyclicBarrier(2);
        try (LogCapture logs = new LogCapture(); var workers = Executors.newFixedThreadPool(2)) {
            var tasks = List.of(first, second)
                            .stream()
                            .map(id -> workers.submit(() -> {
                                ExecutionTiming.run(id, 10L, 20L, 30L, () -> ExecutionTiming.inPath(Browser.FIREFOX, 2,
                                        () -> ExecutionTiming.inAction(3, () -> {
                                            try {
                                                overlap.await(5, TimeUnit.SECONDS);
                                            } catch (Exception exception) {
                                                throw new AssertionError(exception);
                                            }
                                            LOG.info("action");
                                            return true;
                                        })));
                                return null;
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
                Map<String, String> expectedContext = Map.of("applicationId", "10", "stageId", "20", "testPlanId",
                        "30");
                assertThat(action).singleElement()
                                  .satisfies(values -> assertThat(values).containsAllEntriesOf(expectedContext));
            }
        }
    }

    @Test
    @DisplayName("Associate concurrent action logs with their browser and path")
    void shouldAssociateConcurrentActionLogsWithTheirBrowserAndPath() throws Exception {
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        CyclicBarrier overlap = new CyclicBarrier(2);
        try (LogCapture logs = new LogCapture(); var workers = Executors.newFixedThreadPool(2)) {
            var tasks = List.of(first, second)
                            .stream()
                            .map(id -> workers.submit(() -> {
                                ExecutionTiming.run(id, 10L, 20L, 30L, () -> ExecutionTiming.inPath(Browser.FIREFOX, 2,
                                        () -> ExecutionTiming.inAction(3, () -> {
                                            try {
                                                overlap.await(5, TimeUnit.SECONDS);
                                            } catch (Exception exception) {
                                                throw new AssertionError(exception);
                                            }
                                            LOG.info("action");
                                            return true;
                                        })));
                                return null;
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
                Map<String, String> expectedContext = Map.of("browser", "FIREFOX", "path", "2", "action", "3");
                assertThat(action).singleElement()
                                  .satisfies(values -> assertThat(values).containsAllEntriesOf(expectedContext));
            }
        }
    }

    @Test
    @DisplayName("Preserve the host context in concurrent action logs")
    void shouldPreserveHostContextInConcurrentActionLogs() throws Exception {
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        CyclicBarrier overlap = new CyclicBarrier(2);
        try (LogCapture logs = new LogCapture(); var workers = Executors.newFixedThreadPool(2)) {
            var tasks = List.of(first, second)
                            .stream()
                            .map(id -> workers.submit(() -> {
                                MDC.put("host", "preserved");
                                try {
                                    ExecutionTiming.run(id, 10L, 20L, 30L, () -> ExecutionTiming.inPath(Browser.FIREFOX,
                                            2, () -> ExecutionTiming.inAction(3, () -> {
                                                try {
                                                    overlap.await(5, TimeUnit.SECONDS);
                                                } catch (Exception exception) {
                                                    throw new AssertionError(exception);
                                                }
                                                LOG.info("action");
                                                return true;
                                            })));
                                } finally {
                                    MDC.remove("host");
                                }
                                return null;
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
                Map<String, String> expectedContext = Map.of("host", "preserved");
                assertThat(action).singleElement()
                                  .satisfies(values -> assertThat(values).containsAllEntriesOf(expectedContext));
            }
        }
    }

    @Test
    @DisplayName("Restore the run context after an action fails")
    void shouldRestoreTheRunContextAfterAnActionFails() {
        UUID id = UUID.randomUUID();
        try (LogCapture logs = new LogCapture()) {
            ExecutionTiming.run(id, 10L, 20L, 30L, () -> {
                assertThatThrownBy(
                        () -> ExecutionTiming.inPath(Browser.FIREFOX, 2, () -> ExecutionTiming.inAction(3, () -> {
                            throw new IllegalStateException();
                        }))).isInstanceOf(IllegalStateException.class);
                LOG.info("after action");
            });
            var afterAction = logs.events()
                                  .stream()
                                  .filter(event -> event.getMessage()
                                                        .equals("after action"))
                                  .map(ILoggingEvent::getMDCPropertyMap)
                                  .toList();
            assertThat(afterAction).singleElement()
                                   .satisfies(values -> assertThat(values).doesNotContainKeys("browser", "path",
                                           "action"));
        }
    }

    @Test
    @DisplayName("Keep run summaries associated with the test plan")
    void shouldKeepRunSummariesAssociatedWithTheTestPlan() {
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        try (LogCapture logs = new LogCapture()) {
            ExecutionTiming.run(first, 10L, 20L, 30L, () -> LOG.info("first run"));
            ExecutionTiming.run(second, 10L, 20L, 30L, () -> LOG.info("second run"));
            var summaries = logs.events()
                                .stream()
                                .filter(event -> event.getMessage()
                                                      .startsWith("Execution timing"))
                                .map(ILoggingEvent::getMDCPropertyMap)
                                .toList();
            assertThat(summaries).hasSize(2)
                                 .allSatisfy(values -> assertThat(values).containsEntry("testPlanId", "30"));
        }
    }

    @Test
    @DisplayName("Restore the host context after each run")
    void shouldRestoreTheHostContextAfterEachRun() {
        UUID id = UUID.randomUUID();
        MDC.put("host", "preserved");
        MDC.put("executionId", "previous");
        try (LogCapture logs = new LogCapture()) {
            ExecutionTiming.run(id, 10L, 20L, 30L, () -> LOG.info("run"));
            assertThat(MDC.getCopyOfContextMap()).containsExactlyInAnyOrderEntriesOf(
                    Map.of("host", "preserved", "executionId", "previous"));
        } finally {
            MDC.remove("executionId");
            MDC.remove("host");
        }
    }

    @DisplayName("Propagate the execution context to a notification")
    @Test
    void shouldPropagateContextToNotification() throws Exception {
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
            ExecutionTiming.run(id, 10L, 20L, 30L, () -> dispatcher.dispatch(new TerminalRunNotification(id, 1,
                    TestRunTerminalStatus.COMPLETED, ResultIndicator.SUCCESS, Optional.empty(), Optional.empty())));
            if (!delivered.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Notification was not delivered");
            }
            dispatcher.close();
            var deliveries = logs.events()
                                 .stream()
                                 .filter(event -> event.getMessage()
                                                       .equals("delivery"))
                                 .map(ILoggingEvent::getMDCPropertyMap)
                                 .toList();
            assertThat(deliveries.getFirst()).containsEntry("executionId", id.toString())
                                             .containsEntry("testPlanId", "30");
        }
    }

    @Test
    @DisplayName("Clear the execution context from a reused notification worker")
    void shouldClearContextFromReusedNotificationWorker() throws Exception {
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
            ExecutionTiming.run(id, 10L, 20L, 30L, () -> dispatcher.dispatch(new TerminalRunNotification(id, 1,
                    TestRunTerminalStatus.COMPLETED, ResultIndicator.SUCCESS, Optional.empty(), Optional.empty())));
            if (!delivered.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Notification was not delivered");
            }
            dispatcher.dispatch(new TerminalRunNotification(UUID.randomUUID(), 1, TestRunTerminalStatus.COMPLETED,
                    ResultIndicator.SUCCESS, Optional.empty(), Optional.empty()));
            dispatcher.close();
            var deliveries = logs.events()
                                 .stream()
                                 .filter(event -> event.getMessage()
                                                       .equals("delivery"))
                                 .map(ILoggingEvent::getMDCPropertyMap)
                                 .toList();
            assertThat(deliveries.getLast()).doesNotContainKeys("executionId", "testPlanId", "browser", "path");
        }
    }

    @DisplayName("Logs notifier failures with the original execution identity")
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
                ExecutionTiming.run(id, 10L, 20L, 30L, () -> dispatcher.dispatch(new TerminalRunNotification(id, 1,
                        TestRunTerminalStatus.COMPLETED, ResultIndicator.SUCCESS, Optional.empty(), Optional.empty())));
            }
            var failure = logs.events()
                              .stream()
                              .filter(event -> event.getMessage()
                                                    .startsWith("Terminal notifier failed"))
                              .toList();
            ILoggingEvent event = failure.getFirst();
            assertThat(event.getMDCPropertyMap()).containsEntry("executionId", id.toString())
                                                 .containsEntry("testPlanId", "30");
        }
    }

    @Test
    @DisplayName("Log notifier failures as warnings")
    void shouldLogNotifierFailuresAsWarnings() {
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
                ExecutionTiming.run(id, 10L, 20L, 30L, () -> dispatcher.dispatch(new TerminalRunNotification(id, 1,
                        TestRunTerminalStatus.COMPLETED, ResultIndicator.SUCCESS, Optional.empty(), Optional.empty())));
            }
            var failures = logs.events()
                               .stream()
                               .filter(event -> event.getMessage()
                                                     .startsWith("Terminal notifier failed"))
                               .map(ILoggingEvent::getLevel)
                               .toList();
            assertThat(failures).containsExactly(Level.WARN);
        }
    }

    @Test
    @DisplayName("Omit private details from notifier failure logs")
    void shouldOmitPrivateNotifierFailureDetails() {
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
                ExecutionTiming.run(id, 10L, 20L, 30L, () -> dispatcher.dispatch(new TerminalRunNotification(id, 1,
                        TestRunTerminalStatus.COMPLETED, ResultIndicator.SUCCESS, Optional.empty(), Optional.empty())));
            }
            var failures = logs.events()
                               .stream()
                               .filter(event -> event.getMessage()
                                                     .startsWith("Terminal notifier failed"))
                               .map(ILoggingEvent::getFormattedMessage)
                               .toList();
            assertThat(failures).singleElement()
                                .asString()
                                .doesNotContain("private details");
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
