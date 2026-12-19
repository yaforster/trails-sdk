package io.github.yaforster.trails.adapter.api.asyncapi.run;

import io.github.yaforster.trails.adapter.api.asyncapi.model.TestExecutionCompletedEventAsyncDTO;
import io.github.yaforster.trails.adapter.api.asyncapi.model.TestExecutionFailedEventAsyncDTO;
import io.github.yaforster.trails.adapter.api.rest.run.TestExecutionLinkFactory;
import io.github.yaforster.trails.app.services.TestRunTerminalOutcome;
import io.github.yaforster.trails.core.data.ResultIndicator;
import io.github.yaforster.trails.core.data.TestRunTerminalStatus;
import io.github.yaforster.trails.core.persisted.PersistedTestRunResult;
import java.sql.Timestamp;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TestExecutionEventFacadeTest {

    private final TestExecutionEventFacade facade = new TestExecutionEventFacade(new TestExecutionLinkFactory());

    @DisplayName("Completed events expose the completion status")
    @Test
    void shouldPublishCompletedStatus() {
        UUID executionId = UUID.randomUUID();

        TestExecutionEventFacade.TerminalEvent event = facade.terminalEvent(executionId,
                outcome(TestRunTerminalStatus.COMPLETED));

        TestExecutionCompletedEventAsyncDTO completed = (TestExecutionCompletedEventAsyncDTO) event.payload();
        assertThat(completed.status()).isEqualTo(TestExecutionCompletedEventAsyncDTO.Status.COMPLETED);
    }

    @Test
    @DisplayName("Terminal event exposes completed outcome")
    void shouldExposeCompletedOutcome() {
        UUID executionId = UUID.randomUUID();
        TestExecutionEventFacade.TerminalEvent event = facade.terminalEvent(executionId,
                outcome(TestRunTerminalStatus.COMPLETED));
        TestExecutionCompletedEventAsyncDTO completed = (TestExecutionCompletedEventAsyncDTO) event.payload();

        assertThat(completed.outcome()).isEqualTo(TestExecutionCompletedEventAsyncDTO.Outcome.TEST_COMPLETED);
    }

    @Test
    @DisplayName("Terminal event exposes completed run id")
    void shouldExposeCompletedRunId() {
        UUID executionId = UUID.randomUUID();
        TestExecutionEventFacade.TerminalEvent event = facade.terminalEvent(executionId,
                outcome(TestRunTerminalStatus.COMPLETED));
        TestExecutionCompletedEventAsyncDTO completed = (TestExecutionCompletedEventAsyncDTO) event.payload();

        assertThat(completed.testRunId()).isEqualTo(99L);
    }

    @Test
    @DisplayName("Terminal event exposes completed result link")
    void shouldExposeCompletedResultLink() {
        UUID executionId = UUID.randomUUID();
        TestExecutionEventFacade.TerminalEvent event = facade.terminalEvent(executionId,
                outcome(TestRunTerminalStatus.COMPLETED));
        TestExecutionCompletedEventAsyncDTO completed = (TestExecutionCompletedEventAsyncDTO) event.payload();

        assertThat(completed.links()
                            .get("result")
                            .href()).isEqualTo("/api/testruns/1/2/99");
    }

    @Test
    @DisplayName("Terminal event exposes completed result uri")
    void shouldExposeCompletedResultUri() {
        UUID executionId = UUID.randomUUID();
        TestExecutionEventFacade.TerminalEvent event = facade.terminalEvent(executionId,
                outcome(TestRunTerminalStatus.COMPLETED));
        TestExecutionCompletedEventAsyncDTO completed = (TestExecutionCompletedEventAsyncDTO) event.payload();

        assertThat(event.resultUri()).hasToString("/api/testruns/1/2/99");
    }

    @Test
    @DisplayName("Terminal event exposes failed status")
    void shouldExposeFailedStatus() {
        UUID executionId = UUID.randomUUID();
        TestExecutionEventFacade.TerminalEvent event = facade.terminalEvent(executionId,
                outcome(TestRunTerminalStatus.FAILED));
        TestExecutionFailedEventAsyncDTO failed = (TestExecutionFailedEventAsyncDTO) event.payload();

        assertThat(failed.status()).isEqualTo(TestExecutionFailedEventAsyncDTO.Status.FAILED);
    }

    @Test
    @DisplayName("Terminal event exposes failed outcome")
    void shouldExposeFailedOutcome() {
        UUID executionId = UUID.randomUUID();
        TestExecutionEventFacade.TerminalEvent event = facade.terminalEvent(executionId,
                outcome(TestRunTerminalStatus.FAILED));
        TestExecutionFailedEventAsyncDTO failed = (TestExecutionFailedEventAsyncDTO) event.payload();

        assertThat(failed.outcome()).isEqualTo(TestExecutionFailedEventAsyncDTO.Outcome.TECHNICAL_FAILURE);
    }

    @Test
    @DisplayName("Terminal event exposes failed error")
    void shouldExposeFailedError() {
        UUID executionId = UUID.randomUUID();
        TestExecutionEventFacade.TerminalEvent event = facade.terminalEvent(executionId,
                outcome(TestRunTerminalStatus.FAILED));
        TestExecutionFailedEventAsyncDTO failed = (TestExecutionFailedEventAsyncDTO) event.payload();

        assertThat(failed.error()).isEqualTo(new TestExecutionFailedEventAsyncDTO.TechnicalError());
    }

    @Test
    @DisplayName("Terminal event exposes failed result link")
    void shouldExposeFailedResultLink() {
        UUID executionId = UUID.randomUUID();
        TestExecutionEventFacade.TerminalEvent event = facade.terminalEvent(executionId,
                outcome(TestRunTerminalStatus.FAILED));
        TestExecutionFailedEventAsyncDTO failed = (TestExecutionFailedEventAsyncDTO) event.payload();

        assertThat(failed.links()
                         .get("result")
                         .href()).isEqualTo("/api/testruns/1/2/99");
    }

    @DisplayName("Should omit persisted result link when technical failure could not be persisted")
    @Test
    void shouldOmitPersistedResultLink_whenTechnicalFailureCouldNotBePersisted() {
        TestExecutionFailedEventAsyncDTO failed = facade.unpersistedFailureEvent(UUID.randomUUID());

        assertThat(failed.links()).doesNotContainKey("result");
        assertThat(failed.error()).isEqualTo(new TestExecutionFailedEventAsyncDTO.TechnicalError());
    }

    @DisplayName("Should serialize safe terminal failure without internal diagnostic fields")
    @Test
    void shouldSerializeSafeTerminalFailureWithoutInternalDiagnosticFields() {
        UUID executionId = UUID.randomUUID();
        TestExecutionFailedEventAsyncDTO failed = facade.unpersistedFailureEvent(executionId);
        String json = new tools.jackson.databind.ObjectMapper().writeValueAsString(failed);

        assertThat(json).contains("\"executionId\":\"" + executionId + "\"", "\"outcome\":\"TECHNICAL_FAILURE\"",
                "\"code\":\"TECHNICAL_FAILURE\"", "\"message\":\"Test execution could not be completed.\"")
                        .doesNotContain("stacktrace", "problematicElement", "testRunId", "\"result\"");
    }

    @DisplayName("Should serialize persisted failure with safe result reference and no sensitive details")
    @Test
    void shouldSerializePersistedFailureWithSafeResultReferenceAndNoSensitiveDetails() {
        UUID executionId = UUID.randomUUID();
        TestExecutionEventFacade.TerminalEvent event = facade.terminalEvent(executionId,
                outcome(TestRunTerminalStatus.FAILED));

        String json = new tools.jackson.databind.ObjectMapper().writeValueAsString(event.payload());

        assertThat(json)
                        .contains("\"outcome\":\"TECHNICAL_FAILURE\"", "\"code\":\"TECHNICAL_FAILURE\"",
                                "/api/testruns/1/2/99")
                        .doesNotContain("stacktrace", "problematicElement", "secret element value");
    }

    @DisplayName("Should serialize completed assertion failure as completed rather than technical error")
    @Test
    void shouldSerializeCompletedAssertionFailureAsCompletedRatherThanTechnicalError() {
        UUID executionId = UUID.randomUUID();
        TestExecutionEventFacade.TerminalEvent event = facade.terminalEvent(executionId,
                outcome(TestRunTerminalStatus.COMPLETED));

        String json = new tools.jackson.databind.ObjectMapper().writeValueAsString(event.payload());

        assertThat(json).contains("\"outcome\":\"TEST_COMPLETED\"", "\"testRunId\":99", "/api/testruns/1/2/99")
                        .doesNotContain("TECHNICAL_FAILURE", "\"error\"", "stacktrace", "problematicElement");
    }

    @DisplayName("Should reject untrusted technical error message")
    @Test
    void shouldRejectUntrustedTechnicalErrorMessage() {
        assertThatThrownBy(() -> new TestExecutionFailedEventAsyncDTO.TechnicalError("TECHNICAL_FAILURE",
                "secret element value")).isInstanceOf(IllegalArgumentException.class);
    }

    private TestRunTerminalOutcome outcome(TestRunTerminalStatus status) {
        return new TestRunTerminalOutcome(
                new PersistedTestRunResult(99L, 1L, 2L, 3L, new Timestamp(1L), ResultIndicator.FAILURE, "Plan"),
                status);
    }

}
