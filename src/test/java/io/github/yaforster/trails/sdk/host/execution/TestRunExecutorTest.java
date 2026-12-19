package io.github.yaforster.trails.sdk.host.execution;

import io.github.yaforster.trails.app.services.*;
import io.github.yaforster.trails.core.EntityMissingException;
import io.github.yaforster.trails.core.data.ResultIndicator;
import io.github.yaforster.trails.core.data.TestPlan;
import io.github.yaforster.trails.core.data.TestRunTerminalStatus;
import io.github.yaforster.trails.core.persisted.PersistedTestRunResult;
import io.github.yaforster.trails.core.test.*;
import io.github.yaforster.trails.core.test.result.ValidationFailure;
import io.github.yaforster.trails.core.test.result.Success;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class TestRunExecutorTest {

    @DisplayName("Should persist completed result and publish it when browser execution completes")
    @Test
    void shouldPersistCompletedResultAndPublishIt_whenBrowserExecutionCompletes() {
        TestPlanDatabaseService testPlans = mock();
        TestPlan plan = new TestPlan(77L, 123L, 456L, "Plan label", List.of());
        when(testPlans.getExecutableTestPlan(plan.getId())).thenReturn(Optional.of(plan));
        WebdriverConfigurationFactory browser = mock();
        TestStepArrangementService testSteps = mock();
        TestRunResultDatabaseService results = mock();
        TestCase testCase = mock();
        DriverProvider driver = mock();
        Success success = Success.builder()
                                 .actionID(1L)
                                 .label("action")
                                 .resultMessage("ok")
                                 .build();
        TestCaseResult caseResult = new TestCaseResult(new Timestamp(1L), Browser.CHROME,
                List.of(new TestPathResult(List.of(success), List.of())));
        when(testCase.run(eq(driver), eq(Browser.CHROME), any(ExecutorService.class))).thenReturn(caseResult);
        TestSet testSet = new TestSet(testCase, driver, Browser.CHROME, "Plan label");
        TestPlanRunDefinition definition = new TestPlanRunDefinition(77L, List.of(Browser.CHROME));
        TestExecutionData executionData = new TestExecutionData(
                List.of(new WebDriverData(driver, null, Browser.CHROME)), List.of(), 123L, 456L, 77L, "Plan label");
        when(browser.getTestExecutionData(definition)).thenReturn(executionData);
        when(testSteps.setUpTestsPerBrowser(executionData)).thenReturn(List.of(testSet));
        PersistedTestRunResult persisted = new PersistedTestRunResult(99L, 123L, 456L, 77L,
                new Timestamp(1700000000000L), ResultIndicator.FAILURE, "Plan label");
        when(results.storeTestRunResult(org.mockito.ArgumentMatchers.any())).thenReturn(persisted);
        AtomicReference<TestRunTerminalOutcome> terminal = new AtomicReference<>();

        new TestRunExecutor(browser, testPlans, testSteps, () -> 1700000000000L, results, Runnable::run,
                new DirectExecutorService(), new DirectExecutorService()).runTests(
                        List.of(new TestService.TestRunExecution(
                                new TestPlanRunDefinition(77L, List.of(Browser.CHROME)),
                                new TestService.TestRunLifecycle(() -> {
                                }, terminal::set, ignored -> {
                                }))));

        ArgumentCaptor<TestRunResult> resultCaptor = ArgumentCaptor.forClass(TestRunResult.class);
        verify(results).storeTestRunResult(resultCaptor.capture());
        assertThat(terminal.get()).isEqualTo(new TestRunTerminalOutcome(persisted, TestRunTerminalStatus.COMPLETED));
    }

    @DisplayName("Should persist safe failed result and publish it when browser setup fails")
    @Test
    void shouldPersistSafeFailedResultAndPublishIt_whenBrowserSetupFails() {
        TestPlanDatabaseService testPlans = mock();
        TestPlan plan = new TestPlan(77L, 123L, 456L, "Plan label", List.of());
        when(testPlans.getExecutableTestPlan(plan.getId())).thenReturn(Optional.of(plan));
        WebdriverConfigurationFactory browser = mock();
        TestStepArrangementService testSteps = mock();
        TestRunResultDatabaseService results = mock();
        when(browser.getTestExecutionData(new TestPlanRunDefinition(77L, List.of(Browser.CHROME)))).thenThrow(
                new IllegalStateException("browser unavailable"));
        PersistedTestRunResult persisted = new PersistedTestRunResult(99L, 123L, 456L, 77L,
                new Timestamp(1700000000000L), ResultIndicator.FAILURE, "Plan label");
        when(results.storeTestRunResult(org.mockito.ArgumentMatchers.any())).thenReturn(persisted);
        AtomicReference<TestRunTerminalOutcome> terminal = new AtomicReference<>();

        new TestRunExecutor(browser, testPlans, testSteps, () -> 1700000000000L, results, Runnable::run,
                new DirectExecutorService(), new DirectExecutorService()).runTests(
                        List.of(new TestService.TestRunExecution(
                                new TestPlanRunDefinition(77L, List.of(Browser.CHROME)),
                                new TestService.TestRunLifecycle(() -> {
                                }, terminal::set, ignored -> {
                                }))));

        ArgumentCaptor<TestRunResult> resultCaptor = ArgumentCaptor.forClass(TestRunResult.class);
        verify(results).storeTestRunResult(resultCaptor.capture());
        assertThat(resultCaptor.getValue()).extracting(TestRunResult::indicator, TestRunResult::testResults)
                                           .containsExactly(ResultIndicator.FAILURE, List.of());
        assertThat(terminal.get()).isEqualTo(new TestRunTerminalOutcome(persisted, TestRunTerminalStatus.FAILED));
    }

    @DisplayName("Should reject unexpected executor failure and release admission capacity")
    @Test
    void shouldRejectUnexpectedExecutorFailureAndReleaseAdmissionCapacity() {
        TestPlanDatabaseService testPlans = mock();
        TestPlan plan = new TestPlan(77L, 123L, 456L, "Plan label", List.of());
        when(testPlans.getExecutableTestPlan(plan.getId())).thenReturn(Optional.of(plan));
        TestRunResultDatabaseService results = mock();
        PersistedTestRunResult persisted = new PersistedTestRunResult(99L, 123L, 456L, 77L,
                new Timestamp(1700000000000L), ResultIndicator.FAILURE, "Plan label");
        when(results.storeTestRunResult(org.mockito.ArgumentMatchers.any())).thenReturn(persisted);
        AtomicReference<TestRunTerminalOutcome> terminal = new AtomicReference<>();
        Executor rejectingExecutor = ignored -> {
            throw new RejectedExecutionException("queue is full");
        };

        TestRunExecutor executor = new TestRunExecutor(mock(), testPlans, mock(), () -> 1700000000000L, results,
                rejectingExecutor, new DirectExecutorService(), new DirectExecutorService());
        TestService.TestRunExecution request = new TestService.TestRunExecution(
                new TestPlanRunDefinition(77L, List.of(Browser.CHROME)), new TestService.TestRunLifecycle(() -> {
                }, terminal::set, ignored -> {
                }));
        assertThatThrownBy(() -> executor.runTests(List.of(request))).isInstanceOf(RejectedExecutionException.class);
        assertThatThrownBy(() -> executor.runTests(List.of(request))).isInstanceOf(RejectedExecutionException.class);
        verifyNoInteractions(results);
    }

    @DisplayName("Should report unpersisted failure when test plan does not exist before admission")
    @Test
    void shouldReportUnpersistedFailure_whenTestPlanDoesNotExistBeforeAdmission() {
        TestPlanDatabaseService testPlans = mock();
        TestRunResultDatabaseService results = mock();
        when(testPlans.getExecutableTestPlan(
                new TestPlanRunDefinition(77L, List.of(Browser.CHROME)).testPlanID())).thenReturn(Optional.empty());
        AtomicReference<Exception> failure = new AtomicReference<>();
        TestService.TestRunLifecycle lifecycle = new TestService.TestRunLifecycle(() -> {
        }, ignored -> {
        }, failure::set);

        assertThatThrownBy(() -> new TestRunExecutor(mock(), testPlans, mock(), () -> 1700000000000L, results,
                Runnable::run, new DirectExecutorService(), new DirectExecutorService()).runTests(
                        List.of(new TestService.TestRunExecution(
                                new TestPlanRunDefinition(77L, List.of(Browser.CHROME)), lifecycle)))).isInstanceOf(
                                        EntityMissingException.class);

        assertThat(failure.get()).isNull();
        verifyNoInteractions(results);
    }

    @DisplayName("Should validate every plan before admitting any run")
    @Test
    void shouldValidateEveryPlanBeforeAdmittingAnyRun() {
        TestPlanDatabaseService plans = mock();
        TestPlan plan = new TestPlan(77L, 123L, 456L, "Plan label", List.of());
        when(plans.getExecutableTestPlan(1L)).thenReturn(Optional.of(plan));
        when(plans.getExecutableTestPlan(2L)).thenReturn(Optional.empty());
        AtomicInteger scheduledRuns = new AtomicInteger();
        Executor scheduler = ignored -> scheduledRuns.incrementAndGet();
        TestRunExecutor executor = new TestRunExecutor(mock(), plans, mock(), () -> 1700000000000L, mock(), scheduler,
                new DirectExecutorService(), new DirectExecutorService());

        assertThatThrownBy(() -> executor.runTests(List.of(new TestService.TestRunExecution(
                new TestPlanRunDefinition(1L, List.of(Browser.CHROME)), new TestService.TestRunLifecycle(() -> {
                }, new AtomicReference<>()::set, ignored -> {
                })), new TestService.TestRunExecution(new TestPlanRunDefinition(2L, List.of(Browser.CHROME)),
                        new TestService.TestRunLifecycle(() -> {
                        }, new AtomicReference<>()::set, ignored -> {
                        }))))).isInstanceOf(EntityMissingException.class);

        assertThat(scheduledRuns).hasValue(0);
    }

    @DisplayName("Should reject oversized batch before loading any plan")
    @Test
    void shouldRejectOversizedBatchBeforeLoadingAnyPlan() {
        TestPlanDatabaseService plans = mock();
        AtomicInteger scheduledRuns = new AtomicInteger();
        TestRunExecutor executor = new TestRunExecutor(mock(), plans, mock(), () -> 1700000000000L, mock(),
                ignored -> scheduledRuns.incrementAndGet(), new DirectExecutorService(), new DirectExecutorService());
        List<TestService.TestRunExecution> oversizedBatch = java.util.stream.IntStream.rangeClosed(1, 81)
                                                                                      .mapToObj(
                                                                                              id -> new TestService.TestRunExecution(
                                                                                                      new TestPlanRunDefinition(
                                                                                                              (long) id,
                                                                                                              List.of(Browser.CHROME)),
                                                                                                      new TestService.TestRunLifecycle(
                                                                                                              () -> {
                                                                                                              },
                                                                                                              ignored -> {
                                                                                                              },
                                                                                                              ignored -> {
                                                                                                              })))
                                                                                      .toList();

        assertThatThrownBy(() -> executor.runTests(oversizedBatch)).isInstanceOfSatisfying(
                TestRunCapacityException.class, exception -> assertThat(exception.exceedsMaximumCapacity()).isTrue());

        verifyNoInteractions(plans);
        assertThat(scheduledRuns).hasValue(0);
    }

    @DisplayName("Should report unpersisted failure when safe failure result cannot be stored")
    @Test
    void shouldReportUnpersistedFailure_whenSafeFailureResultCannotBeStored() {
        TestPlanDatabaseService testPlans = mock();
        TestPlan plan = new TestPlan(77L, 123L, 456L, "Plan label", List.of());
        when(testPlans.getExecutableTestPlan(plan.getId())).thenReturn(Optional.of(plan));
        WebdriverConfigurationFactory browser = mock();
        TestRunResultDatabaseService results = mock();
        IllegalStateException browserFailure = new IllegalStateException("browser unavailable");
        IllegalStateException persistenceFailure = new IllegalStateException("database unavailable");
        when(browser.getTestExecutionData(new TestPlanRunDefinition(77L, List.of(Browser.CHROME)))).thenThrow(
                browserFailure);
        when(results.storeTestRunResult(org.mockito.ArgumentMatchers.any())).thenThrow(persistenceFailure);
        AtomicReference<TestRunTerminalOutcome> terminal = new AtomicReference<>();
        AtomicReference<Exception> unpersistedFailure = new AtomicReference<>();
        TestService.TestRunLifecycle lifecycle = new TestService.TestRunLifecycle(() -> {
        }, terminal::set, unpersistedFailure::set);

        new TestRunExecutor(browser, testPlans, mock(), () -> 1700000000000L, results, Runnable::run,
                new DirectExecutorService(), new DirectExecutorService()).runTests(
                        List.of(new TestService.TestRunExecution(
                                new TestPlanRunDefinition(77L, List.of(Browser.CHROME)), lifecycle)));

        assertThat(unpersistedFailure.get()).isSameAs(persistenceFailure);
        assertThat(unpersistedFailure.get()
                                     .getSuppressed()).containsExactly(browserFailure);
        assertThat(terminal.get()).isNull();
    }

    @DisplayName("Should classify mixed action results as partial success")
    @Test
    void shouldClassifyMixedActionResultsAsPartialSuccess() {
        TestSetResult result = new TestSetResult(new TestCaseResult(new Timestamp(1L), Browser.CHROME,
                List.of(new TestPathResult(List.of(Success.builder()
                                                          .actionID(1L)
                                                          .label("action")
                                                          .resultMessage("ok")
                                                          .build(),
                        ValidationFailure.builder()
                                         .actionID(1L)
                                         .label("action")
                                         .resultMessage("failed")
                                         .build()),
                        List.of()))),
                0, Browser.CHROME, "Plan label");

        assertThat(TestRunExecutor.determineResultIndicator(List.of(result))).isEqualTo(
                ResultIndicator.PARTIAL_SUCCESS);
    }

    @DisplayName("Should classify absent action results as failure")
    @Test
    void shouldClassifyAbsentActionResultsAsFailure() {
        TestSetResult result = new TestSetResult(new TestCaseResult(new Timestamp(1L), Browser.CHROME,
                List.of(new TestPathResult(List.of(), List.of()))), 0, Browser.CHROME, "Plan label");

        assertThat(TestRunExecutor.determineResultIndicator(List.of(result))).isEqualTo(ResultIndicator.FAILURE);
    }

    private static final class DirectExecutorService extends AbstractExecutorService {

        private boolean shutdown;

        @Override
        public void shutdown() {
            shutdown = true;
        }

        @Override
        public List<Runnable> shutdownNow() {
            shutdown = true;
            return List.of();
        }

        @Override
        public boolean isShutdown() {
            return shutdown;
        }

        @Override
        public boolean isTerminated() {
            return shutdown;
        }

        @Override
        public boolean awaitTermination(long timeout, TimeUnit unit) {
            return shutdown;
        }

        @Override
        public void execute(Runnable command) {
            if (shutdown) {
                throw new RejectedExecutionException();
            }
            command.run();
        }

    }

}
