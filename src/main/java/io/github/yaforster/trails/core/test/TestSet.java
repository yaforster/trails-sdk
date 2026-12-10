package io.github.yaforster.trails.core.test;

import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.function.Supplier;

public record TestSet(TestCase testCase, DriverProvider webdriverProvider, Browser browserToRunIn,
        String testPlanLabel) {

    public static final int DIVISOR_FOR_MILLISECONDS = 1000000;

    public TestSetResult runTests() {
        return collectTimedResult(() -> testCase.run(webdriverProvider, browserToRunIn));
    }

    public TestSetResult runTests(ExecutorService pathExecutor) {
        Objects.requireNonNull(pathExecutor, "Test path executor is required");
        return collectTimedResult(() -> testCase.run(webdriverProvider, browserToRunIn, pathExecutor));
    }

    private TestSetResult collectTimedResult(Supplier<TestCaseResult> executeTestCase) {
        long startTime = System.nanoTime();
        TestCaseResult result = executeTestCase.get();
        long runtime = (System.nanoTime() - startTime) / DIVISOR_FOR_MILLISECONDS;
        return new TestSetResult(result, Math.round(runtime), browserToRunIn, testPlanLabel);
    }
}
