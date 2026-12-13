package io.github.yaforster.trails.core.definition;

import io.github.yaforster.trails.core.test.Action;

import java.util.List;

public record TestPlanDefinition(Long applicationID, Long stageID, String label, List<Action> actions,
        List<TestPlanGroup> groups, List<Long> tagIds) {
    public TestPlanDefinition {
        actions = List.copyOf(actions);
        groups = List.copyOf(groups);
        tagIds = List.copyOf(tagIds);
    }

    public TestPlanDefinition(Long applicationID, Long stageID, String label, List<Action> actions,
            List<TestPlanGroup> groups) {
        this(applicationID, stageID, label, actions, groups, List.of());
    }

}
