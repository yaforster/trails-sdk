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
import org.junit.jupiter.api.DisplayName;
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
import org.mockito.InOrder;
import org.slf4j.MDC;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class TestCaseTest {

    @DisplayName("Should propagate run and path identity to concurrent browser workers")
    @Test
    void shouldPropagateRunAndPathIdentityToConcurrentBrowserWorkers() throws Exception {
        ExplicitWaitAction wait = ExplicitWaitAction.builder()
                                                    .actionID(2L)
                                                    .label("wait")
                                                    .delayMillis(0L)
                                                    .build();
        CheckExistenceAction first = CheckExistenceAction.builder()
                                                         .actionID(1L)
                                                         .label("exists")
                                                         .locatorForElementToActOn(
                                                                 new Locator(LocatorType.CSS, "#target"))
                                                         .build();
        CheckExistenceAction second = CheckExistenceAction.builder()
                                                          .actionID(1L)
                                                          .label("exists")
                                                          .locatorForElementToActOn(
                                                                  new Locator(LocatorType.CSS, "#target"))
                                                          .build();
        TestStep root = new TestStep(wait, List.of(new TestStep(first, List.of()), new TestStep(second, List.of())));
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

    @DisplayName("Should defer initial document parsing when first action already waits")
    @Test
    void shouldDeferInitialDocumentParsing_whenFirstActionAlreadyWaits() throws Exception {
        ExplicitWaitAction wait = ExplicitWaitAction.builder()
                                                    .actionID(2L)
                                                    .label("wait")
                                                    .delayMillis(0L)
                                                    .build();
        TestStep waitStep = new TestStep(wait, List.of());
        DriverProvider provider = mock(DriverProvider.class);
        BrowserExecution execution = new BrowserExecution(mock(BrowserSession.class),
                new TestExecutionContexts.FakeDocumentExecution());
        when(provider.createDriver(true)).thenReturn(Optional.of(execution));
        TestCase testCase = new TestCase(new URL("https://example.test"), waitStep);

        testCase.runTestsUntilFailure(provider, List.of(waitStep));

        verify(provider).createDriver(true);
    }

    @DisplayName("Should keep normal navigation when first action does not wait")
    @Test
    void shouldKeepNormalNavigation_whenFirstActionDoesNotWait() throws Exception {
        CheckExistenceAction existence = CheckExistenceAction.builder()
                                                             .actionID(1L)
                                                             .label("exists")
                                                             .locatorForElementToActOn(
                                                                     new Locator(LocatorType.CSS, "#target"))
                                                             .build();
        TestStep step = new TestStep(existence, List.of());
        DriverProvider provider = mock(DriverProvider.class);
        BrowserExecution execution = new BrowserExecution(mock(BrowserSession.class),
                new TestExecutionContexts.FakeDocumentExecution());
        when(provider.createDriver(false)).thenReturn(Optional.of(execution));
        TestCase testCase = new TestCase(new URL("https://example.test"), step);

        testCase.runTestsUntilFailure(provider, List.of(step));

        verify(provider).createDriver(false);
    }

    @DisplayName("Should record technical failure when browser provider has no session")
    @Test
    void shouldRecordTechnicalFailure_whenBrowserProviderHasNoSession() throws Exception {
        CheckExistenceAction existence = CheckExistenceAction.builder()
                                                             .actionID(1L)
                                                             .label("exists")
                                                             .locatorForElementToActOn(
                                                                     new Locator(LocatorType.CSS, "#target"))
                                                             .build();
        TestStep step = new TestStep(existence, List.of());
        TestCase testCase = new TestCase(new URL("https://example.test"), step);

        TestPathResult result = testCase.runTestsUntilFailure(() -> Optional.empty(), List.of(step));

        assertInstanceOf(TechnicalFailure.class, result.results()
                                                       .getFirst());
    }

    @DisplayName("Run tests until failure records technical failure when navigation fails")
    @Test
    void runTestsUntilFailure_recordsTechnicalFailure_whenNavigationFails() throws Exception {
        CheckExistenceAction existence = CheckExistenceAction.builder()
                                                             .actionID(1L)
                                                             .label("exists")
                                                             .locatorForElementToActOn(
                                                                     new Locator(LocatorType.CSS, "#target"))
                                                             .build();
        TestStep step = new TestStep(existence, List.of());
        TestExecutionContexts.FakeBrowserSession browser = new TestExecutionContexts.FakeBrowserSession().operationFailure(
                new IllegalStateException("unavailable"));
        BrowserExecution execution = new BrowserExecution(browser, new TestExecutionContexts.FakeDocumentExecution());
        TestCase testCase = new TestCase(new URL("https://example.test"), step);

        TestPathResult result = testCase.runTestsUntilFailure(() -> Optional.of(execution), List.of(step));

        assertInstanceOf(TechnicalFailure.class, result.results()
                                                       .getFirst());
    }

    @DisplayName("Run tests until failure cleans up downloads and browser when navigation fails")
    @Test
    void runTestsUntilFailure_cleansUpDownloadsAndBrowser_whenNavigationFails() throws Exception {
        CheckExistenceAction existence = CheckExistenceAction.builder()
                                                             .actionID(1L)
                                                             .label("exists")
                                                             .locatorForElementToActOn(
                                                                     new Locator(LocatorType.CSS, "#target"))
                                                             .build();
        TestStep step = new TestStep(existence, List.of());
        TestExecutionContexts.FakeBrowserSession browser = new TestExecutionContexts.FakeBrowserSession().operationFailure(
                new IllegalStateException("unavailable"));
        BrowserExecution execution = new BrowserExecution(browser, new TestExecutionContexts.FakeDocumentExecution());
        TestCase testCase = new TestCase(new URL("https://example.test"), step);

        testCase.runTestsUntilFailure(() -> Optional.of(execution), List.of(step));

        assertTrue(browser.downloadsCleared() && browser.closed());
    }

    @DisplayName("Run tests until failure opens the configured application URL")
    @Test
    void runTestsUntilFailure_opensTheConfiguredApplicationUrl() throws Exception {
        CheckExistenceAction existence = CheckExistenceAction.builder()
                                                             .actionID(1L)
                                                             .label("exists")
                                                             .locatorForElementToActOn(
                                                                     new Locator(LocatorType.CSS, "#target"))
                                                             .build();
        TestStep step = new TestStep(existence, List.of());
        TestExecutionContexts.FakeBrowserSession browser = new TestExecutionContexts.FakeBrowserSession();
        BrowserExecution execution = new BrowserExecution(browser, new TestExecutionContexts.FakeDocumentExecution());
        TestCase testCase = new TestCase(new URL("https://example.test"), step);

        testCase.runTestsUntilFailure(() -> Optional.of(execution), List.of(step));

        assertEquals(List.of("https://example.test"), browser.openedUrls());
    }

    @DisplayName("Should use injected clock when recording case result")
    @Test
    void shouldUseInjectedClock_whenRecordingCaseResult() throws Exception {
        CheckExistenceAction existence = CheckExistenceAction.builder()
                                                             .actionID(1L)
                                                             .label("exists")
                                                             .locatorForElementToActOn(
                                                                     new Locator(LocatorType.CSS, "#target"))
                                                             .build();
        TestStep step = new TestStep(existence, List.of());
        Instant instant = Instant.parse("2026-11-02T10:15:30Z");
        TestCase testCase = new TestCase(new URL("https://example.test"), step, Clock.fixed(instant, ZoneOffset.UTC));

        TestCaseResult result = testCase.run(() -> Optional.empty(), Browser.CHROME);

        assertEquals(Timestamp.from(instant), result.timestamp());
    }

    @DisplayName("Should compute action values with injected execution clock")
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

    @DisplayName("Should close browser when download cleanup fails")
    @Test
    void shouldCloseBrowser_whenDownloadCleanupFails() throws Exception {
        CheckExistenceAction existence = CheckExistenceAction.builder()
                                                             .actionID(1L)
                                                             .label("exists")
                                                             .locatorForElementToActOn(
                                                                     new Locator(LocatorType.CSS, "#target"))
                                                             .build();
        TestStep step = new TestStep(existence, List.of());
        BrowserSession browser = mock(BrowserSession.class);
        doCallRealMethod().when(browser)
                          .closeAndCleanUp();
        doThrow(new IllegalStateException("cleanup failed")).when(browser)
                                                            .clearDownloadedFiles();
        TestCase testCase = new TestCase(new URL("https://example.test"), step);

        testCase.runTestsUntilFailure(
                () -> Optional.of(new BrowserExecution(browser, new TestExecutionContexts.FakeDocumentExecution())),
                List.of(step));

        InOrder cleanup = inOrder(browser);
        cleanup.verify(browser)
               .clearDownloadedFiles();
        cleanup.verify(browser)
               .close();
    }

    @DisplayName("Should retain earlier paths when later browser creation fails")
    @Test
    void shouldRetainEarlierPaths_whenLaterBrowserCreationFails() throws Exception {
        CheckExistenceAction existence = CheckExistenceAction.builder()
                                                             .actionID(1L)
                                                             .label("exists")
                                                             .locatorForElementToActOn(
                                                                     new Locator(LocatorType.CSS, "#target"))
                                                             .build();
        TestStep step = new TestStep(existence, List.of());
        TestStep first = step;
        TestStep second = step;
        TestStep start = new TestStep(step.action(), List.of(first, second));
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

    @DisplayName("Should preserve completed actions when later action throws")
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

    @DisplayName("Should record failure when download inventory fails for a path that checks downloads")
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

    @DisplayName("Should skip download collection when path does not check downloaded files")
    @Test
    void shouldSkipDownloadCollection_whenPathDoesNotCheckDownloadedFiles() throws Exception {
        CheckExistenceAction existence = CheckExistenceAction.builder()
                                                             .actionID(1L)
                                                             .label("exists")
                                                             .locatorForElementToActOn(
                                                                     new Locator(LocatorType.CSS, "#target"))
                                                             .build();
        TestStep step = new TestStep(existence, List.of());
        BrowserSession browser = mock(BrowserSession.class);
        TestCase testCase = new TestCase(new URL("https://example.test"), step);

        testCase.runTestsUntilFailure(
                () -> Optional.of(new BrowserExecution(browser, new TestExecutionContexts.FakeDocumentExecution())),
                List.of(step));

        verify(browser, never()).refreshDownloadedFiles();
    }

}
