package io.github.yaforster.trails.adapter.api.rest.run;

import io.github.yaforster.trails.adapter.api.TestExecutionEventHub;
import io.github.yaforster.trails.adapter.api.rest.model.BrowserDTO;
import io.github.yaforster.trails.adapter.api.rest.model.TestExecutionsAcceptedDTO;
import io.github.yaforster.trails.adapter.api.rest.model.TestPlanRunDefinitionDTO;
import io.github.yaforster.trails.adapter.api.rest.model.TestRunCompletionNotificationDTO;
import io.github.yaforster.trails.app.services.TestExecutionFacadeService;
import io.github.yaforster.trails.sdk.host.execution.TestRunCapacityException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TestExecutionControllerTest {

    @Test
    void shouldAcceptMappedRequestAndForwardValidatedDynamicRecipients() {
        TestExecutionFacadeService executions = mock();
        TestExecutionController controller = controller(executions);
        TestPlanRunDefinitionDTO request = new TestPlanRunDefinitionDTO().testPlanIDs(List.of(5L, 6L))
                                                                         .browsersToTest(List.of(BrowserDTO.CHROME))
                                                                         .completionNotification(
                                                                                 new TestRunCompletionNotificationDTO().emailEnabled(
                                                                                         true)
                                                                                                                       .recipientEmails(
                                                                                                                               List.of("alice@EXAMPLE.test")));

        ResponseEntity<TestExecutionsAcceptedDTO> response = controller.runTest(request);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<TestExecutionFacadeService.TestExecution>> execution = forClass((Class) List.class);
        verify(executions).executeTests(execution.capture());
        assertThat(response.getStatusCode()
                           .value()).isEqualTo(202);
        assertThat(response.getBody()
                           .getExecutions()).hasSize(2);
        assertThat(response.getBody()
                           .getExecutions()).extracting("testPlanID")
                                            .containsExactly(5L, 6L);
        assertThat(response.getBody()
                           .getExecutions()
                           .get(0)
                           .getLinks()
                           .get("events")
                           .getHref()).contains("/api/test/events/");
        assertThat(execution.getValue()).allSatisfy(run -> assertThat(run.emailRecipients()).hasValueSatisfying(
                recipientList -> assertThat(recipientList.values()).containsExactly("alice@example.test")));
    }

    @Test
    void shouldRejectExplicitNullEmailEnabledOverHttpBeforeSchedulingExecution() throws Exception {
        TestExecutionFacadeService executions = mock();
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller(executions))
                                         .setControllerAdvice(new TestExecutionExceptionHandler())
                                         .build();

        mockMvc.perform(MockMvcRequestBuilders.post("/api/test")
                                              .contentType(MediaType.APPLICATION_JSON)
                                              .content("""
                                                      {
                                                        "testPlanIDs": [5],
                                                        "browsersToTest": ["CHROME"],
                                                        "completionNotification": { "emailEnabled": null }
                                                      }
                                                      """))
               .andExpect(status().isBadRequest())
               .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                                                                                           .contentType(
                                                                                                   "application/problem+json"))
               .andExpect(jsonPath("$.type").value("about:blank"))
               .andExpect(jsonPath("$.status").value(400))
               .andExpect(jsonPath("$.category").value("USER_INPUT"))
               .andExpect(jsonPath("$.instance").doesNotExist())
               .andExpect(jsonPath("$.violations[0].code").value("COMPLETION_NOTIFICATION_EMAIL_ENABLED_NULL"));

        verifyNoInteractions(executions);
    }

    @Test
    void shouldRejectInvalidRecipientsWithoutSchedulingExecution() {
        TestExecutionFacadeService executions = mock();
        TestExecutionController controller = controller(executions);
        TestPlanRunDefinitionDTO request = new TestPlanRunDefinitionDTO().testPlanIDs(List.of(5L))
                                                                         .browsersToTest(List.of(BrowserDTO.CHROME))
                                                                         .completionNotification(
                                                                                 new TestRunCompletionNotificationDTO().emailEnabled(
                                                                                         true)
                                                                                                                       .recipientEmails(
                                                                                                                               List.of("not-an-email")));

        assertThatThrownBy(() -> controller.runTest(request)).isInstanceOf(
                TestExecutionRequestValidationException.class);

        verifyNoInteractions(executions);
    }

    @Test
    void shouldReportTemporaryCapacityExhaustionAsServiceUnavailable() throws Exception {
        TestExecutionFacadeService executions = mock();
        doThrow(TestRunCapacityException.temporarilyFull()).when(executions)
                                                           .executeTests(anyList());
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller(executions))
                                         .setControllerAdvice(new TestExecutionExceptionHandler())
                                         .build();

        mockMvc.perform(MockMvcRequestBuilders.post("/api/test")
                                              .contentType(MediaType.APPLICATION_JSON)
                                              .content("""
                                                      {"testPlanIDs":[5],"browsersToTest":["CHROME"]}
                                                      """))
               .andExpect(status().isServiceUnavailable())
               .andExpect(jsonPath("$.status").value(503));
    }

    private TestExecutionController controller(TestExecutionFacadeService executions) {
        TestExecutionLinkFactory links = new TestExecutionLinkFactory();
        return new TestExecutionController(executions, new TestExecutionRequestMapper(),
                new TestExecutionAcceptedResponseMapper(links), new TestExecutionEventHub(() -> 1L));
    }

}
