package io.github.yaforster.trails.core.test;

import io.github.yaforster.trails.core.test.result.Success;
import io.github.yaforster.trails.core.test.result.TechnicalFailure;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TestCaseParallelExecutionTest {

    @Test
    void shouldRunIndependentPathsConcurrentlyAndKeepGraphOrder() throws Exception {
        CountDownLatch bothSessionsStarted = new CountDownLatch(2);
        CountDownLatch secondPathActionCompleted = new CountDownLatch(1);
        AtomicInteger sessionsStarted = new AtomicInteger();
        DriverProvider provider = () -> {
            sessionsStarted.incrementAndGet();
            bothSessionsStarted.countDown();
            try {
                assertTrue(bothSessionsStarted.await(2, TimeUnit.SECONDS));
            } catch (InterruptedException exception) {
                Thread.currentThread()
                      .interrupt();
                throw new IllegalStateException("Parallel browser session startup was interrupted", exception);
            }
            return Optional.of(new BrowserExecution(mock(BrowserSession.class),
                    new TestExecutionContexts.FakeDocumentExecution()));
        };

        Action sharedAction = mock(Action.class);
        Action firstBranch = mock(Action.class);
        Action secondBranch = mock(Action.class);
        Success sharedResult = success(1L);
        Success firstResult = success(2L);
        Success secondResult = success(3L);
        when(sharedAction.execute(any())).thenReturn(sharedResult);
        when(firstBranch.execute(any())).thenAnswer(invocation -> {
            assertTrue(secondPathActionCompleted.await(2, TimeUnit.SECONDS));
            return firstResult;
        });
        when(secondBranch.execute(any())).thenAnswer(invocation -> {
            secondPathActionCompleted.countDown();
            return secondResult;
        });
        TestStep startingStep = new TestStep(sharedAction,
                List.of(new TestStep(firstBranch, List.of()), new TestStep(secondBranch, List.of())));
        TestCase testCase = new TestCase(new URL("https://example.test"), startingStep);

        TestCaseResult result;
        try (ExecutorService pathExecutor = Executors.newFixedThreadPool(2)) {
            result = testCase.run(provider, Browser.CHROME, pathExecutor);
        }

        assertEquals(2, sessionsStarted.get());
        assertEquals(List.of(sharedResult, firstResult), result.results()
                                                               .getFirst()
                                                               .results());
        assertEquals(List.of(sharedResult, secondResult), result.results()
                                                                .getLast()
                                                                .results());
    }

    @Test
    void shouldKeepActionFailureWithinItsPath() throws Exception {
        Action sharedAction = mock(Action.class);
        Action failingBranch = mock(Action.class);
        Action successfulBranch = mock(Action.class);
        Success sharedResult = success(1L);
        Success successfulResult = success(3L);
        when(sharedAction.execute(any())).thenReturn(sharedResult);
        when(failingBranch.execute(any())).thenThrow(new IllegalStateException("path failed"));
        when(successfulBranch.execute(any())).thenReturn(successfulResult);
        TestStep startingStep = new TestStep(sharedAction,
                List.of(new TestStep(failingBranch, List.of()), new TestStep(successfulBranch, List.of())));
        TestCase testCase = new TestCase(new URL("https://example.test"), startingStep);
        DriverProvider provider = () -> Optional.of(
                new BrowserExecution(mock(BrowserSession.class), new TestExecutionContexts.FakeDocumentExecution()));

        TestCaseResult result;
        try (ExecutorService pathExecutor = Executors.newFixedThreadPool(2)) {
            result = testCase.run(provider, Browser.CHROME, pathExecutor);
        }

        assertInstanceOf(TechnicalFailure.class, result.results()
                                                       .getFirst()
                                                       .results()
                                                       .getLast());
        assertEquals(List.of(sharedResult, successfulResult), result.results()
                                                                    .getLast()
                                                                    .results());
    }

    private static Success success(long actionId) {
        return Success.builder()
                      .actionID(actionId)
                      .label("action " + actionId)
                      .resultMessage("ok")
                      .build();
    }

}
