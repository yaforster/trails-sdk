package io.github.yaforster.trails.sdk.host.execution;

import io.github.yaforster.trails.app.services.TestPlanDatabaseService;
import io.github.yaforster.trails.app.services.TestRunResultDatabaseService;
import io.github.yaforster.trails.app.services.TestRunTerminalOutcome;
import io.github.yaforster.trails.app.services.TestService;
import io.github.yaforster.trails.app.services.TestStepArrangementService;
import io.github.yaforster.trails.app.services.TimeSource;
import io.github.yaforster.trails.app.services.WebdriverConfigurationFactory;
import io.github.yaforster.trails.core.EntityMissingException;
import io.github.yaforster.trails.core.data.ResultIndicator;
import io.github.yaforster.trails.core.data.TestPlan;
import io.github.yaforster.trails.core.data.TestRunTerminalStatus;
import io.github.yaforster.trails.core.persisted.PersistedTestRunResult;
import io.github.yaforster.trails.core.test.ActionGraphLimits;
import io.github.yaforster.trails.core.test.TestExecutionData;
import io.github.yaforster.trails.core.test.TestPlanRunDefinition;
import io.github.yaforster.trails.core.test.TestRunResult;
import io.github.yaforster.trails.core.test.TestSet;
import io.github.yaforster.trails.core.test.TestSetResult;
import io.github.yaforster.trails.core.test.result.Success;
import io.github.yaforster.trails.core.timing.ExecutionTiming;
import io.github.yaforster.trails.core.timing.TimedOperation;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Executes complete browser test runs with separate, bounded admission and test-set executor
 */
public final class TestRunExecutor implements TestService, AutoCloseable {

    private static final Logger LOGGER = LoggerFactory.getLogger(TestRunExecutor.class);
    private final WebdriverConfigurationFactory browser;
    private final TestPlanDatabaseService testPlans;
    private final TestStepArrangementService testSteps;
    private final TimeSource time;
    private final TestRunResultDatabaseService results;
    private final Executor runExecutor;
    private final ExecutorService testSetExecutor;
    private final ExecutorService testPathExecutor;
    private final TestRunCapacity runCapacity;
    private final Runnable closeExecutors;

    public TestRunExecutor(WebdriverConfigurationFactory browser, TestPlanDatabaseService testPlans,
            TestStepArrangementService testSteps, TimeSource time, TestRunResultDatabaseService results,
            TestExecutionLimits limits) {
        this(browser, testPlans, testSteps, time, results, limits, ActionGraphLimits.DEFAULTS);
    }

    public TestRunExecutor(WebdriverConfigurationFactory browser, TestPlanDatabaseService testPlans,
            TestStepArrangementService testSteps, TimeSource time, TestRunResultDatabaseService results,
            TestExecutionLimits limits, ActionGraphLimits graphLimits) {
        this(browser, testPlans, testSteps, time, results, TestExecutionExecutors.create(limits, graphLimits));
    }

    private TestRunExecutor(WebdriverConfigurationFactory browser, TestPlanDatabaseService testPlans,
            TestStepArrangementService testSteps, TimeSource time, TestRunResultDatabaseService results,
            TestExecutionExecutors executors) {
        this(browser, testPlans, testSteps, time, results, executors.runs(), executors.testSets(),
                executors.testPaths(), executors::close, executors.runCapacity());
    }

    TestRunExecutor(WebdriverConfigurationFactory browser, TestPlanDatabaseService testPlans,
            TestStepArrangementService testSteps, TimeSource time, TestRunResultDatabaseService results,
            Executor runExecutor, ExecutorService testSetExecutor, ExecutorService testPathExecutor) {
        this(browser, testPlans, testSteps, time, results, runExecutor, testSetExecutor, testPathExecutor, () -> {
        }, new TestRunCapacity(16, 64));
    }

    private TestRunExecutor(WebdriverConfigurationFactory browser, TestPlanDatabaseService testPlans,
            TestStepArrangementService testSteps, TimeSource time, TestRunResultDatabaseService results,
            Executor runExecutor, ExecutorService testSetExecutor, ExecutorService testPathExecutor,
            Runnable closeExecutors, TestRunCapacity runCapacity) {
        this.browser = Objects.requireNonNull(browser, "Browser configuration factory is required");
        this.testPlans = Objects.requireNonNull(testPlans, "Test plan persistence is required");
        this.testSteps = Objects.requireNonNull(testSteps, "Test step arrangement is required");
        this.time = Objects.requireNonNull(time, "Time source is required");
        this.results = Objects.requireNonNull(results, "Test result persistence is required");
        this.runExecutor = Objects.requireNonNull(runExecutor, "Test run executor is required");
        this.testSetExecutor = Objects.requireNonNull(testSetExecutor, "Test set executor is required");
        this.testPathExecutor = Objects.requireNonNull(testPathExecutor, "Test path executor is required");
        this.runCapacity = Objects.requireNonNull(runCapacity, "Test run capacity is required");
        this.closeExecutors = Objects.requireNonNull(closeExecutors, "Executor shutdown is required");
    }

    @Override
    public void runTests(List<TestRunExecution> executions) {
        Objects.requireNonNull(executions, "Test executions are required");
        runCapacity.ensureWithinMaximum(executions.size());
        List<ExecutionTarget> targets = resolveAllExecutionTargets(executions);
        runCapacity.reserve(executions.size());
        admitAllExecutions(executions, targets);
    }

    @Override
    public void close() {
        closeExecutors.run();
    }

    static ResultIndicator determineResultIndicator(List<TestSetResult> testSetResults) {
        ResultStats resultStats = summarizeResultStats(testSetResults);
        if (resultStats.total() == 0 || resultStats.successes() == 0) {
            return ResultIndicator.FAILURE;
        }
        if (resultStats.total() == resultStats.successes()) {
            return ResultIndicator.SUCCESS;
        }
        return ResultIndicator.PARTIAL_SUCCESS;
    }

    private List<ExecutionTarget> resolveAllExecutionTargets(List<TestRunExecution> executions) {
        Objects.requireNonNull(executions, "Test executions are required");
        if (executions.isEmpty()) {
            throw new IllegalArgumentException("At least one test execution is required");
        }
        return executions.stream()
                         .map(execution -> resolveExecutionTarget(execution.runDefinition()
                                                                           .testPlanID()))
                         .toList();
    }

    private ExecutionTarget resolveExecutionTarget(Long testPlanId) {
        TestPlan testPlan = testPlans.getExecutableTestPlan(testPlanId)
                                     .orElseThrow(() -> new EntityMissingException(
                                             "Test plan with id " + testPlanId + " could not be found."));
        return ExecutionTarget.from(testPlan);
    }

    private void admitAllExecutions(List<TestRunExecution> executions, List<ExecutionTarget> targets) {
        int admittedCount = 0;
        try {
            for (; admittedCount < executions.size(); admittedCount++) {
                admitExecution(executions.get(admittedCount), targets.get(admittedCount));
            }
        } catch (RuntimeException exception) {
            int notAdmittedCount = executions.size() - admittedCount;
            for (int index = 0; index < notAdmittedCount; index++) {
                runCapacity.release();
            }
            throw exception;
        }
    }

    private void admitExecution(TestRunExecution execution, ExecutionTarget target) {
        AdmittedTestRun admitted = new AdmittedTestRun(() -> executeAdmittedRun(execution, target),
                () -> ExecutionTiming.run(execution.executionId(), target.applicationId(), target.stageId(),
                        target.testPlanId(),
                        () -> persistAndPublishFailure(execution, target,
                                new RejectedExecutionException(
                                        "Test execution cancelled before start during shutdown"))),
                runCapacity::release);
        runExecutor.execute(admitted);
    }

    private void executeAdmittedRun(TestRunExecution execution, ExecutionTarget target) {
        ExecutionTiming.run(execution.executionId(), target.applicationId(), target.stageId(), target.testPlanId(),
                () -> executeTimedRun(execution, target));
    }

    private void executeTimedRun(TestRunExecution execution, ExecutionTarget target) {
        TestRunTerminalOutcome terminalOutcome;
        try {
            execution.lifecycle()
                     .onStart()
                     .run();
            terminalOutcome = completedOutcome(target, execution.runDefinition());
        } catch (RuntimeException exception) {
            persistAndPublishFailure(execution, target, exception);
            return;
        }
        publishTerminalOutcome(execution, terminalOutcome);
    }

    private void persistAndPublishFailure(TestRunExecution execution, ExecutionTarget target,
            RuntimeException failure) {
        LOGGER.warn("Test execution failed applicationId={} stageId={} testPlanId={} error={} cause={}",
                target.applicationId(), target.stageId(), target.testPlanId(), failure.getClass()
                                                                                      .getSimpleName(),
                exceptionCauseType(failure));
        TestRunTerminalOutcome terminalOutcome;
        try {
            terminalOutcome = failedOutcome(target);
        } catch (RuntimeException persistenceFailure) {
            persistenceFailure.addSuppressed(failure);
            execution.lifecycle()
                     .onUnpersistedFailure()
                     .accept(persistenceFailure);
            return;
        }
        publishTerminalOutcome(execution, terminalOutcome);
    }

    private TestRunTerminalOutcome completedOutcome(ExecutionTarget target, TestPlanRunDefinition runDefinition) {
        TestExecutionData executionData = browser.getTestExecutionData(runDefinition);
        target.requireMatching(executionData);
        List<TestSetResult> testSetResults = executeTestSets(executionData);
        TestRunResult result = new TestRunResult(testSetResults, timestamp(), determineResultIndicator(testSetResults),
                target.applicationId(), target.stageId(), target.testPlanId(), target.label(), target.tagIds());
        return new TestRunTerminalOutcome(storeResult(result), TestRunTerminalStatus.COMPLETED);
    }

    private TestRunTerminalOutcome failedOutcome(ExecutionTarget target) {
        TestRunResult result = new TestRunResult(List.of(), timestamp(), ResultIndicator.FAILURE,
                target.applicationId(), target.stageId(), target.testPlanId(), target.label(), target.tagIds());
        return new TestRunTerminalOutcome(storeResult(result), TestRunTerminalStatus.FAILED);
    }

    private PersistedTestRunResult storeResult(TestRunResult result) {
        return ExecutionTiming.measure(TimedOperation.PERSISTENCE, () -> results.storeTestRunResult(result));
    }

    private List<TestSetResult> executeTestSets(TestExecutionData executionData) {
        List<Future<TestSetResult>> submittedTestSets = new ArrayList<>();
        var context = ExecutionTiming.capture();
        try {
            for (TestSet testSet : testSteps.setUpTestsPerBrowser(executionData)) {
                submittedTestSets.add(testSetExecutor.submit(
                        () -> ExecutionTiming.inContext(context, () -> testSet.runTests(testPathExecutor))));
            }
            return submittedTestSets.stream()
                                    .map(this::awaitTestSetResult)
                                    .toList();
        } catch (RuntimeException exception) {
            submittedTestSets.forEach(testSet -> testSet.cancel(true));
            throw exception;
        }
    }

    private void publishTerminalOutcome(TestRunExecution execution, TestRunTerminalOutcome outcome) {
        execution.lifecycle()
                 .onTerminal()
                 .accept(outcome);
    }

    private Timestamp timestamp() {
        return new Timestamp(time.currentTimeMillis());
    }

    private String exceptionCauseType(RuntimeException failure) {
        return java.util.Optional.ofNullable(failure.getCause())
                                 .map(cause -> cause.getClass()
                                                    .getSimpleName())
                                 .orElse("none");
    }

    private TestSetResult awaitTestSetResult(Future<TestSetResult> submittedTestSet) {
        try {
            return submittedTestSet.get();
        } catch (InterruptedException exception) {
            Thread.currentThread()
                  .interrupt();
            throw new IllegalStateException("Interrupted while waiting for browser test execution", exception);
        } catch (Exception exception) {
            throw new IllegalStateException("Browser test execution failed", exception.getCause());
        }
    }

    private static ResultStats summarizeResultStats(List<TestSetResult> testSetResults) {
        return testSetResults.stream()
                             .flatMap(testSetResult -> testSetResult.testCaseResult()
                                                                    .results()
                                                                    .stream())
                             .flatMap(testPathResult -> testPathResult.results()
                                                                      .stream())
                             .collect(Collectors.teeing(Collectors.counting(),
                                     Collectors.filtering(Success.class::isInstance, Collectors.counting()),
                                     ResultStats::new));
    }

}
