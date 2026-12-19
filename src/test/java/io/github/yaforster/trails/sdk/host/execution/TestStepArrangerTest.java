package io.github.yaforster.trails.sdk.host.execution;

import io.github.yaforster.trails.core.test.Action;
import io.github.yaforster.trails.core.test.TestStep;
import io.github.yaforster.trails.core.test.action.element.ClickAction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.ArrayList;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import static org.assertj.core.api.Assertions.assertThat;

class TestStepArrangerTest {
    @DisplayName("Should reject duplicate identifiers when adapter returns ambiguous actions")
    @Test
    void shouldRejectDuplicateIdentifiers_whenAdapterReturnsAmbiguousActions() {
        assertThatThrownBy(() -> new TestStepArranger().testStepChain(List.of(ClickAction.builder()
                                                                                         .actionID(1L)
                                                                                         .nextActions(List.of())
                                                                                         .build(),
                ClickAction.builder()
                           .actionID(1L)
                           .nextActions(List.of())
                           .build()))).isInstanceOf(IllegalArgumentException.class)
                                      .hasMessageContaining("Duplicate action identifier");
    }

    @DisplayName("Should prepare deep chains without recursive stack growth")
    @Test
    void shouldPrepareDeepChains_withoutRecursiveStackGrowth() {
        List<Action> actions = new ArrayList<>();
        for (long id = 1; id < 10_000; id++)
            actions.add(ClickAction.builder()
                                   .actionID(id)
                                   .nextActions(List.of(id + 1))
                                   .build());
        actions.add(ClickAction.builder()
                               .actionID(10_000L)
                               .nextActions(List.of())
                               .build());
        TestStep root = new TestStepArranger().testStepChain(actions);
        assertThat(root.getTestPathsFromThisStep()).singleElement()
                                                   .satisfies(path -> assertThat(path).hasSize(10_000));
    }

    @DisplayName("Should build every path when the action graph branches")
    @Test
    void shouldBuildEveryPath_whenTheActionGraphBranches() {
        TestStep testStep = new TestStepArranger().testStepChain(List.of(ClickAction.builder()
                                                                                    .actionID(1L)
                                                                                    .nextActions(List.of(2L, 3L))
                                                                                    .build(),
                ClickAction.builder()
                           .actionID(2L)
                           .nextActions(List.of(4L))
                           .build(),
                ClickAction.builder()
                           .actionID(3L)
                           .nextActions(List.of(4L))
                           .build(),
                ClickAction.builder()
                           .actionID(4L)
                           .nextActions(List.of())
                           .build()));

        assertThat(testStep.getTestPathsFromThisStep()).extracting(path -> path.stream()
                                                                               .map(step -> step.action()
                                                                                                .getActionID())
                                                                               .toList())
                                                       .containsExactlyInAnyOrder(List.of(1L, 2L, 4L),
                                                               List.of(1L, 3L, 4L));
    }

    @DisplayName("Should treat absent next actions as no following actions")
    @Test
    void shouldTreatAbsentNextActionsAsNoFollowingActions() {
        TestStep testStep = new TestStepArranger().testStepChain(List.of(ClickAction.builder()
                                                                                    .actionID(1L)
                                                                                    .nextActions(null)
                                                                                    .build()));

        assertThat(testStep.nextTestSteps()).isEmpty();
    }

}
