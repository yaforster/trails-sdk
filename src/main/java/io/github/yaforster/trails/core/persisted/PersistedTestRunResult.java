package io.github.yaforster.trails.core.persisted;

import io.github.yaforster.trails.core.data.ResultIndicator;
import java.sql.Timestamp;
import java.util.List;

public record PersistedTestRunResult(Long id, Long applicationId, Long stageId, Long testPlanId, Timestamp timestamp,
        ResultIndicator status, String label, List<Long> tagIds) {

    public PersistedTestRunResult {
        tagIds = List.copyOf(tagIds);
    }

    public PersistedTestRunResult(Long id, Long applicationId, Long stageId, Long testPlanId, Timestamp timestamp,
            ResultIndicator status, String label) {
        this(id, applicationId, stageId, testPlanId, timestamp, status, label, List.of());
    }

}
