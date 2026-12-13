package io.github.yaforster.trails.core.persisted;

public record TagAffectedTestPlan(Long id, String label, Long applicationId, String applicationLabel, Long stageId,
        String stageLabel, boolean retired) {
}
