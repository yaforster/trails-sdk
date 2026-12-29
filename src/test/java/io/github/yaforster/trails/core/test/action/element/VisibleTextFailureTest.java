package io.github.yaforster.trails.core.test.action.element;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.yaforster.trails.core.test.BrowserExecution;
import io.github.yaforster.trails.core.test.BrowserSession;
import io.github.yaforster.trails.core.test.Result;
import io.github.yaforster.trails.core.test.TestExecutionContext;
import io.github.yaforster.trails.core.test.result.TechnicalFailure;
import io.github.yaforster.trails.core.test.result.ValidationFailure;
import org.junit.jupiter.api.Test;

class VisibleTextFailureTest {

    private final Locator locator = new Locator(LocatorType.VISIBLE_TEXT, "Weiter");
    private final BrowserSession browser = mock();
    private final BrowserExecution execution = mock();

    @Test
    void shouldReportMissingVisibleText() {
        when(execution.browser()).thenReturn(browser);
        when(browser.elementExists(locator)).thenReturn(false);
        CheckExistenceAction action = CheckExistenceAction.builder().locatorForElementToActOn(locator).build();

        Result result = action.execute(new TestExecutionContext(execution));

        assertThat(result).isInstanceOf(ValidationFailure.class);
        assertThat(result.getResultMessage()).isEqualTo("No visible element matches text: Weiter");
    }

    @Test
    void shouldExposeAmbiguityInTheResult() {
        when(execution.browser()).thenReturn(browser);
        when(browser.click(locator)).thenThrow(ElementInteractionException.ambiguous("Weiter", 2));
        ClickAction action = ClickAction.builder().locatorForElementToActOn(locator).build();

        Result result = action.execute(new TestExecutionContext(execution));

        assertThat(result).isInstanceOf(TechnicalFailure.class);
        assertThat(result.getResultMessage()).contains("2 equally ranked elements");
    }

    @Test
    void shouldDistinguishActionFailureFromLookupFailure() {
        when(execution.browser()).thenReturn(browser);
        when(browser.click(locator))
                .thenThrow(ElementInteractionException.actionFailed("click", new IllegalStateException("disabled")));
        ClickAction action = ClickAction.builder().locatorForElementToActOn(locator).build();

        Result result = action.execute(new TestExecutionContext(execution));

        assertThat(result.getResultMessage()).isEqualTo("Element was found, but click failed: disabled");
    }
}
