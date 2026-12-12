package io.github.yaforster.trails.app.services;

import io.github.yaforster.trails.core.test.TestPlanRunDefinition;
import io.github.yaforster.trails.core.notification.EmailRecipients;

import java.util.UUID;
import java.util.Objects;
import java.util.Optional;
import java.util.List;

@FunctionalInterface
public interface TestExecutionFacadeService {

    void executeTests(List<TestExecution> testExecutions);

    record TestExecution(UUID executionId, TestPlanRunDefinition runDefinition,
            Optional<EmailRecipients> emailRecipients) {

        public TestExecution {
            Objects.requireNonNull(executionId, "Execution identifier is required");
            Objects.requireNonNull(runDefinition, "Test run definition is required");
            Objects.requireNonNull(emailRecipients, "Email recipients are required");
        }

        public TestExecution(UUID executionId, TestPlanRunDefinition runDefinition) {
            this(executionId, runDefinition, Optional.empty());
        }

    }

}
