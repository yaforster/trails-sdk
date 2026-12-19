package io.github.yaforster.trails.core.test;

import io.github.yaforster.trails.core.timing.ExecutionTiming;
import java.net.URL;
import java.sql.Timestamp;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.stream.IntStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Aggregates the independent execution paths of one test case. */
public class TestCase {
    private static final Logger LOGGER = LoggerFactory.getLogger(TestCase.class);
    private final TestStep startStep;
    private final TestPathRunner pathRunner;
    private final Clock clock;

    public TestCase(URL applicationURL, TestStep startStep) {
        this(applicationURL, startStep, Clock.systemDefaultZone());
    }

    public TestCase(URL applicationURL, TestStep startStep, Clock clock) {
        this.startStep = Objects.requireNonNull(startStep, "Starting test step is required");
        this.clock = Objects.requireNonNull(clock, "Clock is required");
        this.pathRunner = new TestPathRunner(Objects.requireNonNull(applicationURL, "Application URL is required"),
                this.clock);
    }

    public TestCaseResult run(DriverProvider webdriverProvider, Browser browserToRunIn) {
        List<TestPathResult> pathResults = executePaths(webdriverProvider, browserToRunIn);
        return resultFor(browserToRunIn, pathResults);
    }

    public TestCaseResult run(DriverProvider webdriverProvider, Browser browserToRunIn, ExecutorService pathExecutor) {
        Objects.requireNonNull(pathExecutor, "Test path executor is required");
        List<TestPathResult> pathResults = executePaths(webdriverProvider, browserToRunIn, pathExecutor);
        return resultFor(browserToRunIn, pathResults);
    }

    private TestCaseResult resultFor(Browser browserToRunIn, List<TestPathResult> pathResults) {
        Timestamp executedAt = Timestamp.from(clock.instant());
        return new TestCaseResult(executedAt, browserToRunIn, pathResults);
    }

    List<TestPathResult> runActionsAndCollectResults(DriverProvider webdriverProvider) {
        return executeActionsAndCollectResults(webdriverProvider);
    }

    List<TestPathResult> executeActionsAndCollectResults(DriverProvider webdriverProvider) {
        return startStep.getTestPathsFromThisStep()
                        .stream()
                        .map(steps -> runTestsUntilFailure(webdriverProvider, steps))
                        .toList();
    }

    private List<TestPathResult> executePaths(DriverProvider webdriverProvider, Browser browser) {
        List<List<TestStep>> executionPaths = startStep.getTestPathsFromThisStep();
        List<TestPathResult> results = new ArrayList<>(executionPaths.size());
        for (int index = 0; index < executionPaths.size(); index++) {
            int pathPosition = index + 1;
            List<TestStep> steps = executionPaths.get(index);
            TestPathResult result = ExecutionTiming.inPath(browser, pathPosition,
                    () -> runTestsUntilFailure(webdriverProvider, steps));
            results.add(result);
        }
        return List.copyOf(results);
    }

    private List<TestPathResult> executePaths(DriverProvider webdriverProvider, Browser browser,
            ExecutorService pathExecutor) {
        List<List<TestStep>> paths = startStep.getTestPathsFromThisStep();
        var context = ExecutionTiming.capture();
        List<Callable<TestPathResult>> pathTasks = IntStream.range(0, paths.size())
                                                            .mapToObj(index -> pathTask(webdriverProvider, browser,
                                                                    paths.get(index), index + 1, context))
                                                            .toList();
        try {
            List<Future<TestPathResult>> completedPaths = pathExecutor.invokeAll(pathTasks);
            return pathResultsInExecutionOrder(completedPaths);
        } catch (InterruptedException exception) {
            Thread.currentThread()
                  .interrupt();
            throw new IllegalStateException("Parallel test path execution was interrupted", exception);
        }
    }

    private Callable<TestPathResult> pathTask(DriverProvider webdriverProvider, Browser browser, List<TestStep> steps,
            int position, Optional<ExecutionTiming.Context> context) {
        return () -> ExecutionTiming.inContext(context,
                () -> ExecutionTiming.inPath(browser, position, () -> runTestsUntilFailure(webdriverProvider, steps)));
    }

    private List<TestPathResult> pathResultsInExecutionOrder(List<Future<TestPathResult>> completedPaths) {
        return completedPaths.stream()
                             .map(this::completedPathResult)
                             .toList();
    }

    private TestPathResult completedPathResult(Future<TestPathResult> completedPath) {
        try {
            return completedPath.get();
        } catch (InterruptedException exception) {
            Thread.currentThread()
                  .interrupt();
            throw new IllegalStateException("Interrupted while collecting test path results", exception);
        } catch (ExecutionException exception) {
            throw new IllegalStateException("Test path execution failed", exception.getCause());
        }
    }

    TestPathResult runTestsUntilFailure(DriverProvider webdriverProvider, List<TestStep> steps) {
        return pathRunner.run(webdriverProvider, steps);
    }
}
