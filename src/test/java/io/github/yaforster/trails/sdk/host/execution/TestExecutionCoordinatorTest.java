package io.github.yaforster.trails.sdk.host.execution;

import io.github.yaforster.trails.app.TestExecutionEventPublisher;
import io.github.yaforster.trails.app.services.TestExecutionFacadeService;
import io.github.yaforster.trails.app.services.TestRunTerminalOutcome;
import io.github.yaforster.trails.app.services.TestService;
import io.github.yaforster.trails.core.data.ResultIndicator;
import io.github.yaforster.trails.core.data.TestRunTerminalStatus;
import io.github.yaforster.trails.core.persisted.PersistedTestRunResult;
import io.github.yaforster.trails.core.test.Browser;
import io.github.yaforster.trails.core.test.TestPlanRunDefinition;
import io.github.yaforster.trails.core.notification.EmailRecipients;
import io.github.yaforster.trails.sdk.notification.NotifierDispatcher;
import io.github.yaforster.trails.sdk.notification.TerminalRunNotification;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import java.net.URI;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class TestExecutionCoordinatorTest {

    @Test
    @DisplayName("Terminal event is published before notification dispatch")
    void shouldPublishTerminalEventBeforeDispatchingNotification() {
        TestService testService = mock();
        TestExecutionEventPublisher events = mock();
        NotifierDispatcher notifiers = mock();
        TestExecutionCoordinator coordinator = new TestExecutionCoordinator(testService, events, notifiers);
        UUID executionId = UUID.randomUUID();
        TestExecutionFacadeService.TestExecution execution = new TestExecutionFacadeService.TestExecution(executionId,
                new TestPlanRunDefinition(1L, List.of(Browser.CHROME)),
                Optional.of(new EmailRecipients(List.of("alice@example.test"))));

        coordinator.executeTests(List.of(execution));
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<TestService.TestRunExecution>> executions = ArgumentCaptor.forClass(List.class);
        verify(testService).runTests(executions.capture());
        TestService.TestRunLifecycle lifecycle = executions.getValue()
                                                           .getFirst()
                                                           .lifecycle();
        TestRunTerminalOutcome outcome = new TestRunTerminalOutcome(
                new PersistedTestRunResult(99L, 1L, 2L, 3L, new Timestamp(1L), ResultIndicator.SUCCESS, "Plan label"),
                TestRunTerminalStatus.COMPLETED);
        URI resultUri = URI.create("/api/testruns/1/2/99");
        when(events.publishTerminal(executionId, outcome)).thenReturn(Optional.of(resultUri));
        lifecycle.onStart()
                 .run();
        lifecycle.onTerminal()
                 .accept(outcome);

        InOrder order = inOrder(events, notifiers);
        order.verify(events)
             .publishStarted(executionId);
        order.verify(events)
             .publishTerminal(executionId, outcome);
        order.verify(notifiers)
             .dispatch(org.mockito.ArgumentMatchers.any(TerminalRunNotification.class));
    }

    @Test
    @DisplayName("Notification contains the persisted result and recipients")
    void shouldDispatchNotificationWithPersistedResult() {
        TestService testService = mock();
        TestExecutionEventPublisher events = mock();
        NotifierDispatcher notifiers = mock();
        TestExecutionCoordinator coordinator = new TestExecutionCoordinator(testService, events, notifiers);
        UUID executionId = UUID.randomUUID();
        TestExecutionFacadeService.TestExecution execution = new TestExecutionFacadeService.TestExecution(executionId,
                new TestPlanRunDefinition(1L, List.of(Browser.CHROME)),
                Optional.of(new EmailRecipients(List.of("alice@example.test"))));

        coordinator.executeTests(List.of(execution));
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<TestService.TestRunExecution>> executions = ArgumentCaptor.forClass(List.class);
        verify(testService).runTests(executions.capture());
        TestService.TestRunLifecycle lifecycle = executions.getValue()
                                                           .getFirst()
                                                           .lifecycle();
        TestRunTerminalOutcome outcome = new TestRunTerminalOutcome(
                new PersistedTestRunResult(99L, 1L, 2L, 3L, new Timestamp(1L), ResultIndicator.SUCCESS, "Plan label"),
                TestRunTerminalStatus.COMPLETED);
        URI resultUri = URI.create("/api/testruns/1/2/99");
        when(events.publishTerminal(executionId, outcome)).thenReturn(Optional.of(resultUri));
        lifecycle.onStart()
                 .run();
        lifecycle.onTerminal()
                 .accept(outcome);

        ArgumentCaptor<TerminalRunNotification> notification = ArgumentCaptor.forClass(TerminalRunNotification.class);
        verify(notifiers).dispatch(notification.capture());
        assertThat(notification.getValue()).isEqualTo(
                new TerminalRunNotification(executionId, 99L, TestRunTerminalStatus.COMPLETED, ResultIndicator.SUCCESS,
                        Optional.of(resultUri), execution.emailRecipients()));
    }

    @DisplayName("Should publish unpersisted failure without dispatching notification when result cannot be persisted")
    @Test
    void shouldPublishUnpersistedFailureWithoutDispatchingNotification_whenResultCannotBePersisted() {
        TestService testService = mock();
        TestExecutionEventPublisher events = mock();
        NotifierDispatcher notifiers = mock();
        TestExecutionCoordinator coordinator = new TestExecutionCoordinator(testService, events, notifiers);
        UUID executionId = UUID.randomUUID();

        coordinator.executeTests(List.of(new TestExecutionFacadeService.TestExecution(executionId,
                new TestPlanRunDefinition(1L, List.of(Browser.CHROME)))));
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<TestService.TestRunExecution>> executions = ArgumentCaptor.forClass(List.class);
        verify(testService).runTests(executions.capture());
        TestService.TestRunLifecycle lifecycle = executions.getValue()
                                                           .getFirst()
                                                           .lifecycle();
        lifecycle.onUnpersistedFailure()
                 .accept(new IllegalStateException("database unavailable"));

        verify(events).publishUnpersistedFailure(executionId);
        verifyNoInteractions(notifiers);
    }

    @DisplayName("Should dispatch failed terminal status when execution fails after persistence")
    @Test
    void shouldDispatchFailedTerminalStatus_whenExecutionFailsAfterPersistence() {
        TestService testService = mock();
        TestExecutionEventPublisher events = mock();
        NotifierDispatcher notifiers = mock();
        TestExecutionCoordinator coordinator = new TestExecutionCoordinator(testService, events, notifiers);
        UUID executionId = UUID.randomUUID();

        coordinator.executeTests(List.of(new TestExecutionFacadeService.TestExecution(executionId,
                new TestPlanRunDefinition(1L, List.of(Browser.CHROME)))));
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<TestService.TestRunExecution>> executions = ArgumentCaptor.forClass(List.class);
        verify(testService).runTests(executions.capture());
        TestService.TestRunLifecycle lifecycle = executions.getValue()
                                                           .getFirst()
                                                           .lifecycle();
        lifecycle.onTerminal()
                 .accept(new TestRunTerminalOutcome(new PersistedTestRunResult(99L, 1L, 2L, 3L, new Timestamp(1L),
                         ResultIndicator.SUCCESS, "Plan label"), TestRunTerminalStatus.FAILED));

        ArgumentCaptor<TerminalRunNotification> notification = ArgumentCaptor.forClass(TerminalRunNotification.class);
        verify(notifiers).dispatch(notification.capture());
        assertThat(notification.getValue()
                               .status()).isEqualTo(TestRunTerminalStatus.FAILED);
    }

    @DisplayName("Should preserve persisted test outcome when execution completes")
    @ParameterizedTest
    @EnumSource(ResultIndicator.class)
    void shouldPreservePersistedTestOutcome_whenExecutionCompletes(ResultIndicator indicator) {
        TestService testService = mock();
        TestExecutionEventPublisher events = mock();
        NotifierDispatcher notifiers = mock();
        TestExecutionCoordinator coordinator = new TestExecutionCoordinator(testService, events, notifiers);
        coordinator.executeTests(List.of(new TestExecutionFacadeService.TestExecution(UUID.randomUUID(),
                new TestPlanRunDefinition(1L, List.of(Browser.CHROME)))));
        PersistedTestRunResult result = new PersistedTestRunResult(99L, 1L, 2L, 3L, new Timestamp(1L), indicator,
                "Plan");

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<TestService.TestRunExecution>> executions = ArgumentCaptor.forClass(List.class);
        verify(testService).runTests(executions.capture());
        TestService.TestRunLifecycle lifecycle = executions.getValue()
                                                           .getFirst()
                                                           .lifecycle();
        lifecycle.onTerminal()
                 .accept(new TestRunTerminalOutcome(result, TestRunTerminalStatus.COMPLETED));

        ArgumentCaptor<TerminalRunNotification> notification = ArgumentCaptor.forClass(TerminalRunNotification.class);
        verify(notifiers).dispatch(notification.capture());
        assertThat(notification.getValue()
                               .resultIndicator()).isEqualTo(indicator);
    }

}
