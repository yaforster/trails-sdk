package io.github.yaforster.trails.core.print;

import io.github.yaforster.trails.core.persisted.PersistedActionResult;
import io.github.yaforster.trails.core.test.Browser;

import java.util.List;

public record TestPathPrintContext(Long pathResultId, Long testSetResultId, String pathLabel, Browser browser,
        List<String> tagLabels, List<PersistedActionResult> actionResults) {
    public TestPathPrintContext {
        tagLabels = List.copyOf(tagLabels);
        actionResults = List.copyOf(actionResults);
    }

    public TestPathPrintContext(Long pathResultId, Long testSetResultId, String pathLabel, Browser browser,
            List<PersistedActionResult> actionResults) {
        this(pathResultId, testSetResultId, pathLabel, browser, List.of(), actionResults);
    }
}
