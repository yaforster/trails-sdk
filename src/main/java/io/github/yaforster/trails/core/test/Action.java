package io.github.yaforster.trails.core.test;

import io.github.yaforster.trails.core.timing.ExecutionTiming;
import io.github.yaforster.trails.core.timing.TimedOperation;
import io.github.yaforster.trails.core.test.result.TechnicalFailure;
import lombok.Getter;
import lombok.Singular;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Getter
@SuperBuilder
public abstract class Action {

    private final Long actionID;
    private final String label;
    @Singular(value = "nextAction", ignoreNullCollections = true)
    private final List<Long> nextActions;
    private final Position position;

    public abstract Result execute(TestExecutionContext context);

    protected TechnicalFailure generateTechnicalFailureResult(Exception exception, String message,
            TestExecutionContext context) {
        String exceptionMessage = exception.getMessage();
        String screenshot = captureScreenshotIfAvailable(context);
        TechnicalFailure.TechnicalFailureBuilder<?, ?> builder = TechnicalFailure.builder();
        builder.actionID(actionID)
               .resultMessage(message)
               .label(getLabel())
               .exceptionMessageFromAction(exceptionMessage)
               .base64Screenshot(screenshot);
        return builder.build();
    }

    protected String captureScreenshotIfAvailable(TestExecutionContext context) {
        try {
            return getPageScreenshot(context);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    protected String getPageScreenshot(TestExecutionContext context) {
        return ExecutionTiming.measure(TimedOperation.SCREENSHOT, () -> context.browser()
                                                                               .captureScreenshot());
    }

}
