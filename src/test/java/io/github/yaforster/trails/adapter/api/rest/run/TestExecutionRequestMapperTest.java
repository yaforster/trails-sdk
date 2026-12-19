package io.github.yaforster.trails.adapter.api.rest.run;

import io.github.yaforster.trails.adapter.api.rest.model.BrowserDTO;
import io.github.yaforster.trails.adapter.api.rest.model.TestPlanRunDefinitionDTO;
import io.github.yaforster.trails.adapter.api.rest.model.TestRunCompletionNotificationDTO;
import io.github.yaforster.trails.core.test.Browser;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TestExecutionRequestMapperTest {

    private final TestExecutionRequestMapper mapper = new TestExecutionRequestMapper();

    @DisplayName("Should map validated dynamic recipients when email notification is enabled")
    @Test
    void shouldMapValidatedDynamicRecipients_whenEmailNotificationIsEnabled() {
        TestExecutionRequestMapper.MappedRequest mapped = mapper.map(
                new TestPlanRunDefinitionDTO().testPlanIDs(List.of(42L))
                                              .browsersToTest(List.of(BrowserDTO.CHROME))
                                              .completionNotification(
                                                      new TestRunCompletionNotificationDTO().emailEnabled(true)
                                                                                            .recipientEmails(List.of(
                                                                                                    "Alice@EXAMPLE.test",
                                                                                                    "bob@example.test"))));

        assertThat(mapped.runDefinitions()
                         .get(0)
                         .browsersToTest()).containsExactly(Browser.CHROME);
        assertThat(mapped.emailRecipients()).hasValueSatisfying(
                recipients -> assertThat(recipients.values()).containsExactly("Alice@example.test",
                        "bob@example.test"));
    }

    @DisplayName("Should ignore recipients when email notification is disabled")
    @Test
    void shouldIgnoreRecipients_whenEmailNotificationIsDisabled() {
        TestExecutionRequestMapper.MappedRequest mapped = mapper.map(
                new TestPlanRunDefinitionDTO().testPlanIDs(List.of(42L))
                                              .browsersToTest(List.of(BrowserDTO.CHROME))
                                              .completionNotification(
                                                      new TestRunCompletionNotificationDTO().emailEnabled(false)
                                                                                            .recipientEmails(
                                                                                                    Collections.singletonList(
                                                                                                            null))));

        assertThat(mapped.emailRecipients()).isEmpty();
    }

    @DisplayName("Should reject duplicate normalized recipients before execution")
    @Test
    void shouldRejectDuplicateNormalizedRecipients_beforeExecution() {
        TestPlanRunDefinitionDTO request = new TestPlanRunDefinitionDTO().testPlanIDs(List.of(42L))
                                                                         .browsersToTest(List.of(BrowserDTO.CHROME))
                                                                         .completionNotification(
                                                                                 new TestRunCompletionNotificationDTO().emailEnabled(
                                                                                         true)
                                                                                                                       .recipientEmails(
                                                                                                                               List.of("Alice@EXAMPLE.test",
                                                                                                                                       "Alice@example.test")));

        assertThatThrownBy(() -> mapper.map(request)).isInstanceOfSatisfying(
                TestExecutionRequestValidationException.class,
                exception -> assertThat(exception.violations()).extracting(violation -> violation.code())
                                                               .containsExactly(
                                                                       "COMPLETION_NOTIFICATION_RECIPIENT_DUPLICATE"));
    }

    @DisplayName("Should reject null recipient as invalid when email notification is enabled")
    @Test
    void shouldRejectNullRecipientAsInvalid_whenEmailNotificationIsEnabled() {
        TestPlanRunDefinitionDTO request = new TestPlanRunDefinitionDTO().testPlanIDs(List.of(42L))
                                                                         .browsersToTest(List.of(BrowserDTO.CHROME))
                                                                         .completionNotification(
                                                                                 new TestRunCompletionNotificationDTO().emailEnabled(
                                                                                         true)
                                                                                                                       .recipientEmails(
                                                                                                                               Collections.singletonList(
                                                                                                                                       null)));

        assertThatThrownBy(() -> mapper.map(request)).isInstanceOfSatisfying(
                TestExecutionRequestValidationException.class,
                exception -> assertThat(exception.violations()).extracting(violation -> violation.code())
                                                               .containsExactly(
                                                                       "COMPLETION_NOTIFICATION_RECIPIENT_INVALID"));
    }

    @DisplayName("Should reject surrounding control character before trimming recipient")
    @Test
    void shouldRejectSurroundingControlCharacter_beforeTrimmingRecipient() {
        TestPlanRunDefinitionDTO request = new TestPlanRunDefinitionDTO().testPlanIDs(List.of(42L))
                                                                         .browsersToTest(List.of(BrowserDTO.CHROME))
                                                                         .completionNotification(
                                                                                 new TestRunCompletionNotificationDTO().emailEnabled(
                                                                                         true)
                                                                                                                       .recipientEmails(
                                                                                                                               List.of("\nAlice@example.test")));

        assertThatThrownBy(() -> mapper.map(request)).isInstanceOfSatisfying(
                TestExecutionRequestValidationException.class,
                exception -> assertThat(exception.violations()).extracting(violation -> violation.code())
                                                               .containsExactly(
                                                                       "COMPLETION_NOTIFICATION_RECIPIENT_INVALID"));
    }

    @DisplayName("Should reject explicit null email enabled")
    @Test
    void shouldRejectExplicitNullEmailEnabled() {
        TestPlanRunDefinitionDTO request = new TestPlanRunDefinitionDTO().testPlanIDs(List.of(42L))
                                                                         .browsersToTest(List.of(BrowserDTO.CHROME))
                                                                         .completionNotification(
                                                                                 new TestRunCompletionNotificationDTO().emailEnabled(
                                                                                         null));

        assertThatThrownBy(() -> mapper.map(request)).isInstanceOfSatisfying(
                TestExecutionRequestValidationException.class,
                exception -> assertThat(exception.violations()).extracting(violation -> violation.code())
                                                               .containsExactly(
                                                                       "COMPLETION_NOTIFICATION_EMAIL_ENABLED_NULL"));
    }

    @DisplayName("Should reject missing test plan before execution")
    @Test
    void shouldRejectMissingTestPlanBeforeExecution() {
        assertThatThrownBy(() -> mapper.map(
                new TestPlanRunDefinitionDTO().browsersToTest(List.of(BrowserDTO.CHROME)))).isInstanceOfSatisfying(
                        TestExecutionRequestValidationException.class,
                        exception -> assertThat(exception.violations()).extracting(violation -> violation.code())
                                                                       .containsExactly(
                                                                               "TEST_EXECUTION_TEST_PLAN_IDS_EMPTY"));
    }

    @DisplayName("Should reject duplicate or non positive plan IDS before execution")
    @Test
    void shouldRejectDuplicateOrNonPositivePlanIdsBeforeExecution() {
        assertThatThrownBy(() -> mapper.map(new TestPlanRunDefinitionDTO().testPlanIDs(List.of(42L))
                                                                          .browsersToTest(List.of(BrowserDTO.CHROME))
                                                                          .testPlanIDs(List.of(42L, 42L, 0L))))
                                                                                                               .isInstanceOfSatisfying(
                                                                                                                       TestExecutionRequestValidationException.class,
                                                                                                                       exception -> assertThat(
                                                                                                                               exception.violations()).extracting(
                                                                                                                                       violation -> violation.code())
                                                                                                                                                      .containsExactly(
                                                                                                                                                              "TEST_EXECUTION_TEST_PLAN_ID_DUPLICATE",
                                                                                                                                                              "TEST_EXECUTION_TEST_PLAN_ID_INVALID"));
    }

}
