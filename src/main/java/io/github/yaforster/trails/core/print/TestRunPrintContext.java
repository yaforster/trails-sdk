package io.github.yaforster.trails.core.print;

import io.github.yaforster.trails.core.data.ResultIndicator;

import java.sql.Timestamp;
import java.util.List;

public record TestRunPrintContext(Long id, Long applicationId, Long stageId, Long testPlanId, Timestamp timestamp,
        ResultIndicator status, String label, List<String> tagLabels, List<TestSetPrintContext> testSetPrintContexts) {
    public TestRunPrintContext {
        timestamp = Timestamp.from(timestamp.toInstant());
        tagLabels = List.copyOf(tagLabels);
        testSetPrintContexts = List.copyOf(testSetPrintContexts);
    }

    public TestRunPrintContext(Long id, Long applicationId, Long stageId, Long testPlanId, Timestamp timestamp,
            ResultIndicator status, String label, List<TestSetPrintContext> testSetPrintContexts) {
        this(id, applicationId, stageId, testPlanId, timestamp, status, label, List.of(), testSetPrintContexts);
    }

    @Override
    public Timestamp timestamp() {
        return Timestamp.from(timestamp.toInstant());
    }
}
