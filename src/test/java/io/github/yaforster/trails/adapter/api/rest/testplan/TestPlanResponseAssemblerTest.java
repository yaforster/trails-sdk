package io.github.yaforster.trails.adapter.api.rest.testplan;

import io.github.yaforster.trails.adapter.api.rest.model.LinkDTO;
import io.github.yaforster.trails.core.persisted.PersistedTestPlan;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TestPlanResponseAssemblerTest {

    @DisplayName("Should offer execution without mutation when only execution is permitted")
    @Test
    void shouldOfferExecutionWithoutMutation_whenOnlyExecutionIsPermitted() {
        PersistedTestPlan plan = new PersistedTestPlan(3L, 1L, 2L, "plan");
        TestPlanResponseAssembler assembler = new TestPlanResponseAssembler();
        TestPlanResponseAssembler.TestPlanPermissions permissions = new TestPlanResponseAssembler.TestPlanPermissions(
                false, true);

        Map<String, LinkDTO> links = assembler.persistedTestPlan(1L, 2L, plan, false, false, permissions,
                java.util.List.of())
                                              .getLinks();

        assertThat(links).containsKey("execute")
                         .doesNotContainKeys("delete", "promote");
    }

    @DisplayName("Should offer mutation without execution when only management is permitted")
    @Test
    void shouldOfferMutationWithoutExecution_whenOnlyManagementIsPermitted() {
        PersistedTestPlan plan = new PersistedTestPlan(3L, 1L, 2L, "plan");
        TestPlanResponseAssembler assembler = new TestPlanResponseAssembler();
        TestPlanResponseAssembler.TestPlanPermissions permissions = new TestPlanResponseAssembler.TestPlanPermissions(
                true, false);

        Map<String, LinkDTO> links = assembler.persistedTestPlan(1L, 2L, plan, false, false, permissions,
                java.util.List.of())
                                              .getLinks();

        assertThat(links).containsKey("delete")
                         .doesNotContainKey("execute");
    }
}
