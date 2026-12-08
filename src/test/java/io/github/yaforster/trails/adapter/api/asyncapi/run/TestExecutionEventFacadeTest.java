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
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TestExecutionEventFacadeTest {

    private final TestExecutionEventFacade facade = new TestExecutionEventFacade(new TestExecutionLinkFactory());

    @Test
    void shouldPublishCompletedEventWithPersistedResultLink() {
        UUID executionId = UUID.randomUUID();

        TestExecutionEventFacade.TerminalEvent event = facade.terminalEvent(executionId,
                outcome(TestRunTerminalStatus.COMPLETED));

        assertThat(event.payload()).isInstanceOfSatisfying(TestExecutionCompletedEventAsyncDTO.class, completed -> {
            assertThat(completed.status()).isEqualTo(TestExecutionCompletedEventAsyncDTO.Status.COMPLETED);
            assertThat(completed.outcome()).isEqualTo(TestExecutionCompletedEventAsyncDTO.Outcome.TEST_COMPLETED);
            assertThat(completed.testRunId()).isEqualTo(99L);
            assertThat(completed.links()
                                .get("result")
                                .href()).isEqualTo("/api/testruns/1/2/99");
        });
        assertThat(event.resultUri()).hasToString("/api/testruns/1/2/99");
    }

    @Test
    void shouldPublishSafeFailedEventWithPersistedResultLink() {
        UUID executionId = UUID.randomUUID();

        TestExecutionEventFacade.TerminalEvent event = facade.terminalEvent(executionId,
                outcome(TestRunTerminalStatus.FAILED));

        assertThat(event.payload()).isInstanceOfSatisfying(TestExecutionFailedEventAsyncDTO.class, failed -> {
            assertThat(failed.status()).isEqualTo(TestExecutionFailedEventAsyncDTO.Status.FAILED);
            assertThat(failed.outcome()).isEqualTo(TestExecutionFailedEventAsyncDTO.Outcome.TECHNICAL_FAILURE);
            assertThat(failed.error()).isEqualTo(new TestExecutionFailedEventAsyncDTO.TechnicalError());
            assertThat(failed.links()
                             .get("result")
                             .href()).isEqualTo("/api/testruns/1/2/99");
        });
    }

    @Test
    void shouldOmitPersistedResultLink_whenTechnicalFailureCouldNotBePersisted() {
        TestExecutionFailedEventAsyncDTO failed = facade.unpersistedFailureEvent(UUID.randomUUID());

        assertThat(failed.links()).doesNotContainKey("result");
        assertThat(failed.error()).isEqualTo(new TestExecutionFailedEventAsyncDTO.TechnicalError());
    }

    @Test
    void shouldSerializeSafeTerminalFailureWithoutInternalDiagnosticFields() {
        UUID executionId = UUID.randomUUID();
        TestExecutionFailedEventAsyncDTO failed = facade.unpersistedFailureEvent(executionId);
        String json = new tools.jackson.databind.ObjectMapper().writeValueAsString(failed);

        assertThat(json).contains("\"executionId\":\"" + executionId + "\"", "\"outcome\":\"TECHNICAL_FAILURE\"",
                "\"code\":\"TECHNICAL_FAILURE\"", "\"message\":\"Test execution could not be completed.\"")
                        .doesNotContain("stacktrace", "problematicElement", "testRunId", "\"result\"");
    }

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

    @Test
    void shouldSerializeCompletedAssertionFailureAsCompletedRatherThanTechnicalError() {
        UUID executionId = UUID.randomUUID();
        TestExecutionEventFacade.TerminalEvent event = facade.terminalEvent(executionId,
                outcome(TestRunTerminalStatus.COMPLETED));

        String json = new tools.jackson.databind.ObjectMapper().writeValueAsString(event.payload());

        assertThat(json).contains("\"outcome\":\"TEST_COMPLETED\"", "\"testRunId\":99", "/api/testruns/1/2/99")
                        .doesNotContain("TECHNICAL_FAILURE", "\"error\"", "stacktrace", "problematicElement");
    }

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
