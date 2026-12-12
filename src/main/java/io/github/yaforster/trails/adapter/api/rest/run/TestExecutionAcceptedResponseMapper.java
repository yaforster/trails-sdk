package io.github.yaforster.trails.adapter.api.rest.run;

import io.github.yaforster.trails.adapter.api.rest.model.LinkDTO;
import io.github.yaforster.trails.adapter.api.rest.model.TestExecutionAcceptedDTO;
import io.github.yaforster.trails.adapter.api.rest.model.TestExecutionStatusDTO;
import io.github.yaforster.trails.adapter.api.rest.model.TestPlanExecutionAcceptedDTO;
import io.github.yaforster.trails.adapter.api.rest.model.TestExecutionsAcceptedDTO;
import io.github.yaforster.trails.app.services.TestExecutionFacadeService;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/** Creates the contract-defined accepted response for a newly admitted test execution. */
public final class TestExecutionAcceptedResponseMapper {

    private final TestExecutionLinkFactory links;

    public TestExecutionAcceptedResponseMapper(TestExecutionLinkFactory links) {
        this.links = Objects.requireNonNull(links, "Test execution links are required");
    }

    public TestExecutionsAcceptedDTO acceptedResponse(List<TestExecutionFacadeService.TestExecution> executions) {
        List<TestPlanExecutionAcceptedDTO> accepted = executions.stream()
                                                                .map(this::acceptedExecution)
                                                                .toList();
        return new TestExecutionsAcceptedDTO().executions(accepted);
    }

    private TestPlanExecutionAcceptedDTO acceptedExecution(TestExecutionFacadeService.TestExecution execution) {
        UUID executionId = execution.executionId();
        return new TestPlanExecutionAcceptedDTO().testPlanID(execution.runDefinition()
                                                                      .testPlanID())
                                                 .executionId(executionId)
                                                 .status(TestExecutionStatusDTO.ACCEPTED)
                                                 .message("Test execution accepted")
                                                 .links(Map.of("events", new LinkDTO().href(links.eventUri(executionId)
                                                                                                 .toString())));
    }

}
