package io.github.yaforster.trails.sdk.host.execution;

import io.github.yaforster.trails.app.TestExecutionEventPublisher;
import io.github.yaforster.trails.app.services.TestExecutionFacadeService;
import io.github.yaforster.trails.app.services.TestRunTerminalOutcome;
import io.github.yaforster.trails.app.services.TestService;
import io.github.yaforster.trails.core.timing.ExecutionTiming;
import io.github.yaforster.trails.core.timing.TimedOperation;
import io.github.yaforster.trails.sdk.notification.NotifierDispatcher;
import io.github.yaforster.trails.sdk.notification.TerminalRunNotification;
import java.net.URI;
import java.util.Objects;
import java.util.Optional;
import java.util.List;

/**
 * Coordinates lifecycle events and notification admission around SDK-owned test execution.
 */
public final class TestExecutionCoordinator implements TestExecutionFacadeService {

    private final TestService testService;
    private final TestExecutionEventPublisher eventPublisher;
    private final NotifierDispatcher notifiers;

    public TestExecutionCoordinator(TestService testService, TestExecutionEventPublisher eventPublisher,
            NotifierDispatcher notifiers) {
        this.testService = Objects.requireNonNull(testService, "Test service is required");
        this.eventPublisher = Objects.requireNonNull(eventPublisher, "Test execution event publisher is required");
        this.notifiers = Objects.requireNonNull(notifiers, "Notifier dispatcher is required");
    }

    @Override
    public void executeTests(List<TestExecution> executions) {
        testService.runTests(executions.stream()
                                       .map(this::executionWithLifecycle)
                                       .toList());
    }

    private TestService.TestRunExecution executionWithLifecycle(TestExecution execution) {
        TestService.TestRunLifecycle lifecycle = new TestService.TestRunLifecycle(
                () -> eventPublisher.publishStarted(execution.executionId()),
                outcome -> publishTerminalOutcome(execution, outcome),
                exception -> eventPublisher.publishUnpersistedFailure(execution.executionId()));
        return new TestService.TestRunExecution(execution.executionId(), execution.runDefinition(), lifecycle);
    }

    private void publishTerminalOutcome(TestExecution execution, TestRunTerminalOutcome outcome) {
        Optional<URI> resultUri = ExecutionTiming.measure(TimedOperation.TERMINAL_PUBLICATION,
                () -> eventPublisher.publishTerminal(execution.executionId(), outcome));
        ExecutionTiming.measure(TimedOperation.NOTIFICATION_DISPATCH,
                () -> dispatchNotification(execution, outcome, resultUri));
    }

    private void dispatchNotification(TestExecution execution, TestRunTerminalOutcome outcome,
            Optional<URI> resultUri) {
        Long resultId = outcome.result()
                               .id();
        var resultIndicator = outcome.result()
                                     .status();
        TerminalRunNotification notification = new TerminalRunNotification(execution.executionId(), resultId,
                outcome.status(), resultIndicator, resultUri, execution.emailRecipients());
        notifiers.dispatch(notification);
    }

}
