package io.github.yaforster.trails.adapter.api.rest.testplan;

import io.github.yaforster.trails.adapter.api.rest.model.ActionDefinitionDTO;
import io.github.yaforster.trails.adapter.api.rest.model.SwitchWebsiteDetailsDTO;
import io.github.yaforster.trails.adapter.api.rest.model.TestPlanDefinitionDTO;
import io.github.yaforster.trails.core.ValidationViolation;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TestPlanActionGraphRequestValidatorTest {
    @DisplayName("Should report configured limits when definition would expand beyond them")
    @Test
    void shouldReportConfiguredLimits_whenDefinitionWouldExpandBeyondThem() {
        ActionDefinitionDTO first = new ActionDefinitionDTO().referenceID(1L)
                                                             .nextActions(List.of(2L))
                                                             .details(new SwitchWebsiteDetailsDTO());
        ActionDefinitionDTO second = new ActionDefinitionDTO().referenceID(2L)
                                                              .nextActions(List.of())
                                                              .details(new SwitchWebsiteDetailsDTO());
        List<ValidationViolation> violations = new ArrayList<>();
        TestPlanActionGraphRequestValidator validator = new TestPlanActionGraphRequestValidator(
                new io.github.yaforster.trails.core.test.ActionGraphLimits(2, 1, 1));
        TestPlanDefinitionDTO definition = new TestPlanDefinitionDTO().testSteps(List.of(first, second));
        validator.validate(definition, violations);
        assertThat(violations).extracting(ValidationViolation::code)
                              .containsExactly("TEST_PLAN_ACTION_GRAPH_LIMIT_EXCEEDED");
    }

    @DisplayName("Should reject cyclic action graph")
    @Test
    void shouldRejectCyclicActionGraph() {
        ActionDefinitionDTO first = new ActionDefinitionDTO().referenceID(1L)
                                                             .nextActions(List.of(2L));
        ActionDefinitionDTO second = new ActionDefinitionDTO().referenceID(2L)
                                                              .nextActions(List.of(1L));
        TestPlanDefinitionDTO definition = new TestPlanDefinitionDTO().testSteps(List.of(first, second));
        List<ValidationViolation> violations = new ArrayList<>();
        TestPlanActionGraphRequestValidator validator = new TestPlanActionGraphRequestValidator();
        validator.validate(definition, violations);

        assertThat(violations).extracting(ValidationViolation::code)
                              .containsExactly("TEST_PLAN_ACTION_DETAILS_NULL", "TEST_PLAN_ACTION_DETAILS_NULL",
                                      "TEST_PLAN_ACTION_GRAPH_CYCLIC");
    }

    @DisplayName("Should reject missing action details before domain mapping")
    @Test
    void shouldRejectMissingActionDetailsBeforeDomainMapping() {
        ActionDefinitionDTO action = new ActionDefinitionDTO().referenceID(1L)
                                                              .nextActions(List.of());
        TestPlanDefinitionDTO definition = new TestPlanDefinitionDTO().testSteps(List.of(action));
        List<ValidationViolation> violations = new ArrayList<>();
        TestPlanActionGraphRequestValidator validator = new TestPlanActionGraphRequestValidator();
        validator.validate(definition, violations);

        assertThat(violations).extracting(ValidationViolation::code)
                              .containsExactly("TEST_PLAN_ACTION_DETAILS_NULL");
    }

    @DisplayName("Should reject duplicate and unknown next action references")
    @Test
    void shouldRejectDuplicateAndUnknownNextActionReferences() {
        ActionDefinitionDTO first = new ActionDefinitionDTO().referenceID(1L)
                                                             .nextActions(List.of(2L, 2L, 3L));
        ActionDefinitionDTO second = new ActionDefinitionDTO().referenceID(2L)
                                                              .nextActions(List.of());
        TestPlanDefinitionDTO definition = new TestPlanDefinitionDTO().testSteps(List.of(first, second));
        List<ValidationViolation> violations = new ArrayList<>();
        TestPlanActionGraphRequestValidator validator = new TestPlanActionGraphRequestValidator();
        validator.validate(definition, violations);

        assertThat(violations).extracting(ValidationViolation::code)
                              .containsExactly("TEST_PLAN_ACTION_DETAILS_NULL", "TEST_PLAN_ACTION_DETAILS_NULL",
                                      "TEST_PLAN_NEXT_ACTION_REFERENCE_ID_DUPLICATE",
                                      "TEST_PLAN_NEXT_ACTION_REFERENCE_ID_UNKNOWN");
    }

    @DisplayName("Should accept acyclic graph with one starting action when details are provided")
    @Test
    void shouldAcceptAcyclicGraphWithOneStartingActionWhenDetailsAreProvided() {
        ActionDefinitionDTO first = new ActionDefinitionDTO().referenceID(1L)
                                                             .nextActions(List.of(2L))
                                                             .details(new SwitchWebsiteDetailsDTO());
        ActionDefinitionDTO second = new ActionDefinitionDTO().referenceID(2L)
                                                              .nextActions(List.of())
                                                              .details(new SwitchWebsiteDetailsDTO());
        TestPlanDefinitionDTO definition = new TestPlanDefinitionDTO().testSteps(List.of(first, second));
        List<ValidationViolation> violations = new ArrayList<>();
        TestPlanActionGraphRequestValidator validator = new TestPlanActionGraphRequestValidator();
        validator.validate(definition, violations);

        assertThat(violations).isEmpty();
    }

}
