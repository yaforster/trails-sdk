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

    private static TestRunExecutor withExecutor(WebdriverConfigurationFactory browser,
            TestPlanDatabaseService testPlans, TestStepArrangementService testSteps, TimeSource time,
            TestRunResultDatabaseService results, Executor runExecutor) {
        ExecutorService testSetExecutor = new DirectExecutorService();
        ExecutorService testPathExecutor = new DirectExecutorService();
        return new TestRunExecutor(browser, testPlans, testSteps, time, results, runExecutor, testSetExecutor,
                testPathExecutor);
    }

    private static TestPlanDatabaseService testPlans(TestPlan plan) {
        TestPlanDatabaseService testPlans = mock();
        when(testPlans.getExecutableTestPlan(plan.getId())).thenReturn(Optional.of(plan));
        return testPlans;
    }

    private static TestPlan plan() {
        return new TestPlan(77L, 123L, 456L, "Plan label", List.of());
    }

    private static TestPlanRunDefinition definition() {
        return new TestPlanRunDefinition(77L, List.of(Browser.CHROME));
    }

    private static TestExecutionData executionData() {
        return new TestExecutionData(List.of(new WebDriverData(mock(DriverProvider.class), null, Browser.CHROME)),
                List.of(), 123L, 456L, 77L, "Plan label");
    }

    private static TimeSource time() {
        return () -> 1700000000000L;
    }

    private static TestSet testSet(Success actionResult) {
        TestCase testCase = mock();
        DriverProvider driver = mock();
        when(testCase.run(eq(driver), eq(Browser.CHROME), any(ExecutorService.class))).thenReturn(new TestCaseResult(
                new Timestamp(1L), Browser.CHROME, List.of(new TestPathResult(List.of(actionResult), List.of()))));
        return new TestSet(testCase, driver, Browser.CHROME, "Plan label");
    }

    private static TestSetResult testSetResult(Result... actionResults) {
        return new TestSetResult(
                new TestCaseResult(new Timestamp(1L), Browser.CHROME,
                        List.of(new TestPathResult(List.of(actionResults), List.of()))),
                0, Browser.CHROME, "Plan label");
    }

    private static Success success() {
        return Success.builder()
                      .actionID(1L)
                      .label("action")
                      .resultMessage("ok")
                      .build();
    }

    private static ValidationFailure failure() {
        return ValidationFailure.builder()
                                .actionID(1L)
                                .label("action")
                                .resultMessage("failed")
                                .build();
    }

    private static PersistedTestRunResult persisted() {
        return new PersistedTestRunResult(99L, 123L, 456L, 77L, new Timestamp(1700000000000L), ResultIndicator.FAILURE,
                "Plan label");
    }

    private static TestService.TestRunLifecycle lifecycle(AtomicReference<TestRunTerminalOutcome> terminal) {
        return new TestService.TestRunLifecycle(() -> {
        }, terminal::set, ignored -> {
        });
    }

    @DisplayName("Should persist completed result and publish it when browser execution completes")
    @Test
    void shouldPersistCompletedResultAndPublishIt_whenBrowserExecutionCompletes() {
        TestPlanDatabaseService testPlans = testPlans(plan());
        WebdriverConfigurationFactory browser = mock();
        TestStepArrangementService testSteps = mock();
        TestRunResultDatabaseService results = mock();
        TestSet testSet = testSet(success());
        when(browser.getTestExecutionData(definition())).thenReturn(executionData());
        when(testSteps.setUpTestsPerBrowser(executionData())).thenReturn(List.of(testSet));
        PersistedTestRunResult persisted = persisted();
        when(results.storeTestRunResult(org.mockito.ArgumentMatchers.any())).thenReturn(persisted);
        AtomicReference<TestRunTerminalOutcome> terminal = new AtomicReference<>();

        withExecutor(browser, testPlans, testSteps, time(), results, Runnable::run).runTests(
                List.of(new TestService.TestRunExecution(definition(), lifecycle(terminal))));

        ArgumentCaptor<TestRunResult> resultCaptor = ArgumentCaptor.forClass(TestRunResult.class);
        verify(results).storeTestRunResult(resultCaptor.capture());
        assertThat(terminal.get()).isEqualTo(new TestRunTerminalOutcome(persisted, TestRunTerminalStatus.COMPLETED));
    }

    @DisplayName("Should persist safe failed result and publish it when browser setup fails")
    @Test
    void shouldPersistSafeFailedResultAndPublishIt_whenBrowserSetupFails() {
        TestPlanDatabaseService testPlans = testPlans(plan());
        WebdriverConfigurationFactory browser = mock();
        TestStepArrangementService testSteps = mock();
        TestRunResultDatabaseService results = mock();
        when(browser.getTestExecutionData(definition())).thenThrow(new IllegalStateException("browser unavailable"));
        PersistedTestRunResult persisted = persisted();
        when(results.storeTestRunResult(org.mockito.ArgumentMatchers.any())).thenReturn(persisted);
        AtomicReference<TestRunTerminalOutcome> terminal = new AtomicReference<>();

        withExecutor(browser, testPlans, testSteps, time(), results, Runnable::run).runTests(
                List.of(new TestService.TestRunExecution(definition(), lifecycle(terminal))));

        ArgumentCaptor<TestRunResult> resultCaptor = ArgumentCaptor.forClass(TestRunResult.class);
        verify(results).storeTestRunResult(resultCaptor.capture());
        assertThat(resultCaptor.getValue()).extracting(TestRunResult::indicator, TestRunResult::testResults)
                                           .containsExactly(ResultIndicator.FAILURE, List.of());
        assertThat(terminal.get()).isEqualTo(new TestRunTerminalOutcome(persisted, TestRunTerminalStatus.FAILED));
    }

    @DisplayName("Should reject unexpected executor failure and release admission capacity")
    @Test
    void shouldRejectUnexpectedExecutorFailureAndReleaseAdmissionCapacity() {
        TestPlanDatabaseService testPlans = testPlans(plan());
        TestRunResultDatabaseService results = mock();
        PersistedTestRunResult persisted = persisted();
        when(results.storeTestRunResult(org.mockito.ArgumentMatchers.any())).thenReturn(persisted);
        AtomicReference<TestRunTerminalOutcome> terminal = new AtomicReference<>();
        Executor rejectingExecutor = ignored -> {
            throw new RejectedExecutionException("queue is full");
        };

        TestRunExecutor executor = withExecutor(mock(), testPlans, mock(), time(), results, rejectingExecutor);
        TestService.TestRunExecution request = new TestService.TestRunExecution(definition(), lifecycle(terminal));
        assertThatThrownBy(() -> executor.runTests(List.of(request))).isInstanceOf(RejectedExecutionException.class);
        assertThatThrownBy(() -> executor.runTests(List.of(request))).isInstanceOf(RejectedExecutionException.class);
        verifyNoInteractions(results);
    }

    @DisplayName("Should report unpersisted failure when test plan does not exist before admission")
    @Test
    void shouldReportUnpersistedFailure_whenTestPlanDoesNotExistBeforeAdmission() {
        TestPlanDatabaseService testPlans = mock();
        TestRunResultDatabaseService results = mock();
        when(testPlans.getExecutableTestPlan(definition().testPlanID())).thenReturn(Optional.empty());
        AtomicReference<Exception> failure = new AtomicReference<>();
        TestService.TestRunLifecycle lifecycle = new TestService.TestRunLifecycle(() -> {
        }, ignored -> {
        }, failure::set);

        assertThatThrownBy(() -> withExecutor(mock(), testPlans, mock(), time(), results, Runnable::run).runTests(
                List.of(new TestService.TestRunExecution(definition(), lifecycle)))).isInstanceOf(
                        EntityMissingException.class);

        assertThat(failure.get()).isNull();
        verifyNoInteractions(results);
    }

    @DisplayName("Should validate every plan before admitting any run")
    @Test
    void shouldValidateEveryPlanBeforeAdmittingAnyRun() {
        TestPlanDatabaseService plans = mock();
        when(plans.getExecutableTestPlan(1L)).thenReturn(Optional.of(plan()));
        when(plans.getExecutableTestPlan(2L)).thenReturn(Optional.empty());
        AtomicInteger scheduledRuns = new AtomicInteger();
        Executor scheduler = ignored -> scheduledRuns.incrementAndGet();
        TestRunExecutor executor = withExecutor(mock(), plans, mock(), time(), mock(), scheduler);

        assertThatThrownBy(() -> executor.runTests(List.of(
                new TestService.TestRunExecution(new TestPlanRunDefinition(1L, List.of(Browser.CHROME)),
                        lifecycle(new AtomicReference<>())),
                new TestService.TestRunExecution(new TestPlanRunDefinition(2L, List.of(Browser.CHROME)),
                        lifecycle(new AtomicReference<>()))))).isInstanceOf(EntityMissingException.class);

        assertThat(scheduledRuns).hasValue(0);
    }

    @DisplayName("Should reject oversized batch before loading any plan")
    @Test
    void shouldRejectOversizedBatchBeforeLoadingAnyPlan() {
        TestPlanDatabaseService plans = mock();
        AtomicInteger scheduledRuns = new AtomicInteger();
        TestRunExecutor executor = withExecutor(mock(), plans, mock(), time(), mock(),
                ignored -> scheduledRuns.incrementAndGet());
        List<TestService.TestRunExecution> oversizedBatch = java.util.stream.IntStream.rangeClosed(1, 81)
                                                                                      .mapToObj(
                                                                                              id -> new TestService.TestRunExecution(
                                                                                                      new TestPlanRunDefinition(
                                                                                                              (long) id,
                                                                                                              List.of(Browser.CHROME)),
                                                                                                      lifecycle(
                                                                                                              new AtomicReference<>())))
                                                                                      .toList();

        assertThatThrownBy(() -> executor.runTests(oversizedBatch)).isInstanceOfSatisfying(
                TestRunCapacityException.class, exception -> assertThat(exception.exceedsMaximumCapacity()).isTrue());

        verifyNoInteractions(plans);
        assertThat(scheduledRuns).hasValue(0);
    }

    @DisplayName("Should report unpersisted failure when safe failure result cannot be stored")
    @Test
    void shouldReportUnpersistedFailure_whenSafeFailureResultCannotBeStored() {
        TestPlanDatabaseService testPlans = testPlans(plan());
        WebdriverConfigurationFactory browser = mock();
        TestRunResultDatabaseService results = mock();
        IllegalStateException browserFailure = new IllegalStateException("browser unavailable");
        IllegalStateException persistenceFailure = new IllegalStateException("database unavailable");
        when(browser.getTestExecutionData(definition())).thenThrow(browserFailure);
        when(results.storeTestRunResult(org.mockito.ArgumentMatchers.any())).thenThrow(persistenceFailure);
        AtomicReference<TestRunTerminalOutcome> terminal = new AtomicReference<>();
        AtomicReference<Exception> unpersistedFailure = new AtomicReference<>();
        TestService.TestRunLifecycle lifecycle = new TestService.TestRunLifecycle(() -> {
        }, terminal::set, unpersistedFailure::set);

        withExecutor(browser, testPlans, mock(), time(), results, Runnable::run).runTests(
                List.of(new TestService.TestRunExecution(definition(), lifecycle)));

        assertThat(unpersistedFailure.get()).isSameAs(persistenceFailure);
        assertThat(unpersistedFailure.get()
                                     .getSuppressed()).containsExactly(browserFailure);
        assertThat(terminal.get()).isNull();
    }

    @DisplayName("Should classify mixed action results as partial success")
    @Test
    void shouldClassifyMixedActionResultsAsPartialSuccess() {
        TestSetResult result = testSetResult(success(), failure());

        assertThat(TestRunExecutor.determineResultIndicator(List.of(result))).isEqualTo(
                ResultIndicator.PARTIAL_SUCCESS);
    }

    @DisplayName("Should classify absent action results as failure")
    @Test
    void shouldClassifyAbsentActionResultsAsFailure() {
        TestSetResult result = testSetResult();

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
