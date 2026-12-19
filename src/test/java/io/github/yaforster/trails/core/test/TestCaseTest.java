package io.github.yaforster.trails.core.test;

import io.github.yaforster.trails.core.test.action.element.CheckExistenceAction;
import io.github.yaforster.trails.core.test.action.element.Locator;
import io.github.yaforster.trails.core.test.action.element.LocatorType;
import io.github.yaforster.trails.core.test.action.element.TypingAction;
import io.github.yaforster.trails.core.test.action.browser.ExplicitWaitAction;
import io.github.yaforster.trails.core.test.action.download.CheckDownloadedFileAction;
import io.github.yaforster.trails.core.test.action.value.RelativeDateInstruction;
import io.github.yaforster.trails.core.test.result.TechnicalFailure;
import io.github.yaforster.trails.core.timing.ExecutionTiming;
import org.junit.jupiter.api.Test;

import java.net.URL;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.mockito.InOrder;
import org.slf4j.MDC;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class TestCaseTest {

    @Test
    void shouldPropagateRunAndPathIdentityToConcurrentBrowserWorkers() throws Exception {
        TestStep root = new TestStep(explicitWaitStep().action(), List.of(steps(), steps()));
        TestCase testCase = new TestCase(new URL("https://example.test"), root);
        CyclicBarrier overlap = new CyclicBarrier(2);
        var contexts = new ConcurrentLinkedQueue<ExecutionTiming.Context>();
        var logContexts = new ConcurrentLinkedQueue<java.util.Map<String, String>>();
        DriverProvider provider = () -> {
            contexts.add(ExecutionTiming.capture()
                                        .orElseThrow());
            logContexts.add(MDC.getCopyOfContextMap());
            try {
                overlap.await(5, TimeUnit.SECONDS);
            } catch (Exception exception) {
                throw new IllegalStateException(exception);
            }
            return Optional.of(new BrowserExecution(new TestExecutionContexts.FakeBrowserSession(),
                    new TestExecutionContexts.FakeDocumentExecution()));
        };
        UUID executionId = UUID.randomUUID();
        try (var workers = Executors.newFixedThreadPool(2)) {
            ExecutionTiming.run(executionId, 10L, 20L, 42L, () -> testCase.run(provider, Browser.FIREFOX, workers));
        }
        assertEquals(2, contexts.size());
        assertTrue(contexts.stream()
                           .allMatch(context -> context.executionId()
                                                       .equals(executionId)
                                   && context.browser()
                                             .orElseThrow() == Browser.FIREFOX));
        assertEquals(List.of(1, 2), contexts.stream()
                                            .map(context -> context.path()
                                                                   .orElseThrow())
                                            .sorted()
                                            .toList());
        assertTrue(logContexts.stream()
                              .allMatch(values -> executionId.toString()
                                                             .equals(values.get("executionId"))
                                      && "10".equals(values.get("applicationId")) && "20".equals(values.get("stageId"))
                                      && "42".equals(values.get("testPlanId"))
                                      && "FIREFOX".equals(values.get("browser")) && values.containsKey("path")));
    }

    @Test
    void shouldDeferInitialDocumentParsing_whenFirstActionAlreadyWaits() throws Exception {
        AtomicReference<Boolean> deferParsing = new AtomicReference<>();
        DriverProvider provider = providerRecordingDeferredParsing(deferParsing);
        TestCase testCase = new TestCase(new URL("https://example.test"), explicitWaitStep());

        testCase.runTestsUntilFailure(provider, List.of(explicitWaitStep()));

        assertEquals(Boolean.TRUE, deferParsing.get());
    }

    @Test
    void shouldKeepNormalNavigation_whenFirstActionDoesNotWait() throws Exception {
        AtomicReference<Boolean> deferParsing = new AtomicReference<>();
        DriverProvider provider = providerRecordingDeferredParsing(deferParsing);
        TestCase testCase = new TestCase(new URL("https://example.test"), steps());

        testCase.runTestsUntilFailure(provider, List.of(steps()));

        assertEquals(Boolean.FALSE, deferParsing.get());
    }

    @Test
    void shouldRecordTechnicalFailure_whenBrowserProviderHasNoSession() throws Exception {
        TestCase testCase = new TestCase(new URL("https://example.test"), steps());

        TestPathResult result = testCase.runTestsUntilFailure(() -> Optional.empty(), List.of(steps()));

        assertInstanceOf(TechnicalFailure.class, result.results()
                                                       .getFirst());
    }

    @Test
    void runTestsUntilFailure_recordsTechnicalFailure_whenNavigationFails() throws Exception {
        TestExecutionContexts.FakeBrowserSession browser = new TestExecutionContexts.FakeBrowserSession().operationFailure(
                new IllegalStateException("unavailable"));
        BrowserExecution execution = new BrowserExecution(browser, new TestExecutionContexts.FakeDocumentExecution());
        TestCase testCase = new TestCase(new URL("https://example.test"), steps());

        TestPathResult result = testCase.runTestsUntilFailure(() -> Optional.of(execution), List.of(steps()));

        assertInstanceOf(TechnicalFailure.class, result.results()
                                                       .getFirst());
    }

    @Test
    void runTestsUntilFailure_cleansUpDownloadsAndBrowser_whenNavigationFails() throws Exception {
        TestExecutionContexts.FakeBrowserSession browser = new TestExecutionContexts.FakeBrowserSession().operationFailure(
                new IllegalStateException("unavailable"));
        BrowserExecution execution = new BrowserExecution(browser, new TestExecutionContexts.FakeDocumentExecution());
        TestCase testCase = new TestCase(new URL("https://example.test"), steps());

        testCase.runTestsUntilFailure(() -> Optional.of(execution), List.of(steps()));

        assertTrue(browser.downloadsCleared() && browser.closed());
    }

    @Test
    void runTestsUntilFailure_opensTheConfiguredApplicationUrl() throws Exception {
        TestExecutionContexts.FakeBrowserSession browser = new TestExecutionContexts.FakeBrowserSession();
        BrowserExecution execution = new BrowserExecution(browser, new TestExecutionContexts.FakeDocumentExecution());
        TestCase testCase = new TestCase(new URL("https://example.test"), steps());

        testCase.runTestsUntilFailure(() -> Optional.of(execution), List.of(steps()));

        assertEquals(List.of("https://example.test"), browser.openedUrls());
    }

    @Test
    void shouldUseInjectedClock_whenRecordingCaseResult() throws Exception {
        Instant instant = Instant.parse("2026-11-02T10:15:30Z");
        TestCase testCase = new TestCase(new URL("https://example.test"), steps(),
                Clock.fixed(instant, ZoneOffset.UTC));

        TestCaseResult result = testCase.run(() -> Optional.empty(), Browser.CHROME);

        assertEquals(Timestamp.from(instant), result.timestamp());
    }

    @Test
    void shouldComputeActionValuesWithInjectedExecutionClock() throws Exception {
        Locator locator = new Locator(LocatorType.CSS, "#date");
        TypingAction action = TypingAction.builder()
                                          .actionID(1L)
                                          .label("date")
                                          .nextActions(List.of())
                                          .locatorForElementToActOn(locator)
                                          .computationInstruction(new RelativeDateInstruction(0, "uuuu-MM-dd"))
                                          .build();
        TestStep step = new TestStep(action, List.of());
        Clock clock = Clock.fixed(Instant.parse("2026-11-05T23:30:00Z"), ZoneId.of("Asia/Tokyo"));
        TestCase testCase = new TestCase(new URL("https://example.test"), step, clock);
        BrowserSession browser = mock(BrowserSession.class);

        testCase.runTestsUntilFailure(
                () -> Optional.of(new BrowserExecution(browser, new TestExecutionContexts.FakeDocumentExecution())),
                List.of(step));

        verify(browser).type(locator, "2026-11-06", false, 0L);
    }

    @Test
    void shouldCloseBrowser_whenDownloadCleanupFails() throws Exception {
        BrowserSession browser = mock(BrowserSession.class);
        doCallRealMethod().when(browser)
                          .closeAndCleanUp();
        doThrow(new IllegalStateException("cleanup failed")).when(browser)
                                                            .clearDownloadedFiles();
        TestCase testCase = new TestCase(new URL("https://example.test"), steps());

        testCase.runTestsUntilFailure(
                () -> Optional.of(new BrowserExecution(browser, new TestExecutionContexts.FakeDocumentExecution())),
                List.of(steps()));

        InOrder cleanup = inOrder(browser);
        cleanup.verify(browser)
               .clearDownloadedFiles();
        cleanup.verify(browser)
               .close();
    }

    @Test
    void shouldRetainEarlierPaths_whenLaterBrowserCreationFails() throws Exception {
        TestStep first = steps();
        TestStep second = steps();
        TestStep start = new TestStep(steps().action(), List.of(first, second));
        TestCase testCase = new TestCase(new URL("https://example.test"), start);
        BrowserSession browser = mock(BrowserSession.class);
        DriverProvider provider = mock(DriverProvider.class);
        when(provider.createDriver()).thenReturn(
                Optional.of(new BrowserExecution(browser, new TestExecutionContexts.FakeDocumentExecution())))
                                     .thenThrow(new IllegalStateException("unavailable"));

        TestCaseResult result = testCase.run(provider, Browser.CHROME);

        assertEquals(2, result.results()
                              .size());
        assertInstanceOf(TechnicalFailure.class, result.results()
                                                       .getLast()
                                                       .results()
                                                       .getFirst());
    }

    @Test
    void shouldPreserveCompletedActions_whenLaterActionThrows() throws Exception {
        Action completed = mock(Action.class);
        Action failing = mock(Action.class);
        Result completedResult = mock(Result.class);
        when(completed.execute(any())).thenReturn(completedResult);
        when(failing.execute(any())).thenThrow(new IllegalStateException("unavailable"));
        TestStep last = new TestStep(failing, List.of());
        TestStep first = new TestStep(completed, List.of(last));
        TestCase testCase = new TestCase(new URL("https://example.test"), first);
        BrowserSession browser = mock(BrowserSession.class);
        DriverProvider provider = () -> Optional.of(
                new BrowserExecution(browser, new TestExecutionContexts.FakeDocumentExecution()));

        TestPathResult result = testCase.runTestsUntilFailure(provider, List.of(first, last));

        assertEquals(completedResult, result.results()
                                            .getFirst());
        assertInstanceOf(TechnicalFailure.class, result.results()
                                                       .getLast());
    }

    @Test
    void shouldRecordFailure_whenDownloadInventoryFailsForAPathThatChecksDownloads() throws Exception {
        Action action = CheckDownloadedFileAction.builder()
                                                 .actionID(2L)
                                                 .label("check download")
                                                 .fileName("report.pdf")
                                                 .build();
        TestStep step = new TestStep(action, List.of());
        TestCase testCase = new TestCase(new URL("https://example.test"), step);
        BrowserSession browser = mock(BrowserSession.class);
        when(browser.refreshDownloadedFiles()).thenThrow(new IllegalStateException("download inventory unavailable"));
        DriverProvider provider = () -> Optional.of(
                new BrowserExecution(browser, new TestExecutionContexts.FakeDocumentExecution()));

        TestPathResult result = testCase.runTestsUntilFailure(provider, List.of(step));

        assertInstanceOf(TechnicalFailure.class, result.results()
                                                       .getFirst());
        verify(browser, times(2)).refreshDownloadedFiles();
    }

    @Test
    void shouldSkipDownloadCollection_whenPathDoesNotCheckDownloadedFiles() throws Exception {
        BrowserSession browser = mock(BrowserSession.class);
        TestCase testCase = new TestCase(new URL("https://example.test"), steps());

        testCase.runTestsUntilFailure(
                () -> Optional.of(new BrowserExecution(browser, new TestExecutionContexts.FakeDocumentExecution())),
                List.of(steps()));

        verify(browser, never()).refreshDownloadedFiles();
    }

    private static TestStep steps() {
        CheckExistenceAction action = CheckExistenceAction.builder()
                                                          .actionID(1L)
                                                          .label("exists")
                                                          .nextActions(List.of())
                                                          .locatorForElementToActOn(
                                                                  new Locator(LocatorType.CSS, "#target"))
                                                          .build();
        return new TestStep(action, List.of());
    }

    private static TestStep explicitWaitStep() {
        ExplicitWaitAction action = ExplicitWaitAction.builder()
                                                      .actionID(2L)
                                                      .label("wait")
                                                      .delayMillis(0L)
                                                      .build();
        return new TestStep(action, List.of());
    }

    private static DriverProvider providerRecordingDeferredParsing(AtomicReference<Boolean> deferParsing) {
        BrowserSession browser = mock(BrowserSession.class);
        return new DriverProvider() {
            @Override
            public Optional<BrowserExecution> createDriver() {
                return browserExecution(browser);
            }

            @Override
            public Optional<BrowserExecution> createDriver(boolean deferInitialDocumentParsing) {
                deferParsing.set(deferInitialDocumentParsing);
                return browserExecution(browser);
            }

            private Optional<BrowserExecution> browserExecution(BrowserSession browser) {
                return Optional.of(new BrowserExecution(browser, new TestExecutionContexts.FakeDocumentExecution()));
            }
        };
    }

}
