package io.github.yaforster.trails.core.test.action.browser;

import io.github.yaforster.trails.core.test.Result;
import io.github.yaforster.trails.core.test.TestExecutionContexts;
import io.github.yaforster.trails.core.test.result.TechnicalFailure;
import io.github.yaforster.trails.core.test.result.Success;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CoordinateClickActionTest {

    @DisplayName("Execute clicks coordinates and captures full page proof")
    @Test
    void execute_clicksCoordinatesAndCapturesFullPageProof() {
        TestExecutionContexts.FakeBrowserSession browser = new TestExecutionContexts.FakeBrowserSession().screenshot(
                "proof");

        Result result = CoordinateClickAction.builder()
                                             .actionID(1L)
                                             .label("coordinate click")
                                             .viewportCoordinates(new ViewportCoordinates(12, 34))
                                             .build()
                                             .execute(TestExecutionContexts.withBrowser(browser));

        Success success = assertInstanceOf(Success.class, result);
        assertEquals(new ViewportCoordinates(12, 34), browser.coordinateClicks()
                                                             .getFirst());
        assertEquals("proof", success.getBase64Screenshot());
        assertEquals("Viewport coordinates (12, 34) were successfully clicked.", success.getResultMessage());
    }

    @DisplayName("Execute returns success when proof capture fails")
    @Test
    void execute_returnsSuccessWhenProofCaptureFails() {
        Result result = CoordinateClickAction.builder()
                                             .actionID(1L)
                                             .label("coordinate click")
                                             .viewportCoordinates(new ViewportCoordinates(12, 34))
                                             .build()
                                             .execute(TestExecutionContexts.withBrowser(
                                                     new TestExecutionContexts.FakeBrowserSession().screenshotFailure(
                                                             new IllegalStateException("proof failed"))));

        Success success = assertInstanceOf(Success.class, result);
        assertNull(success.getBase64Screenshot());
    }

    @DisplayName("Execute returns technical failure when browser click fails")
    @Test
    void execute_returnsTechnicalFailureWhenBrowserClickFails() {
        Result result = CoordinateClickAction.builder()
                                             .actionID(1L)
                                             .label("coordinate click")
                                             .viewportCoordinates(new ViewportCoordinates(12, 34))
                                             .build()
                                             .execute(TestExecutionContexts.withBrowser(
                                                     new TestExecutionContexts.FakeBrowserSession().operationFailure(
                                                             new IllegalStateException("click failed"))));

        TechnicalFailure failure = assertInstanceOf(TechnicalFailure.class, result);
        assertEquals("Could not click viewport coordinates (12, 34).", failure.getResultMessage());
    }

    @DisplayName("Execute returns technical failure when click and proof capture fail")
    @Test
    void execute_returnsTechnicalFailureWhenClickAndProofCaptureFail() {
        Result result = CoordinateClickAction.builder()
                                             .actionID(1L)
                                             .label("coordinate click")
                                             .viewportCoordinates(new ViewportCoordinates(12, 34))
                                             .build()
                                             .execute(TestExecutionContexts.withBrowser(
                                                     new TestExecutionContexts.FakeBrowserSession().operationFailure(
                                                             new IllegalStateException("click failed"))
                                                                                                   .screenshotFailure(
                                                                                                           new IllegalStateException(
                                                                                                                   "proof failed"))));

        TechnicalFailure failure = assertInstanceOf(TechnicalFailure.class, result);
        assertNull(failure.getBase64Screenshot());
    }

}
