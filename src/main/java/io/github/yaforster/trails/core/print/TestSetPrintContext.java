package io.github.yaforster.trails.core.print;

import io.github.yaforster.trails.core.test.Browser;

import java.util.List;

public record TestSetPrintContext(Long id, Long testRunId, Long applicationId, Long stageId, Browser browser,
        List<String> tagLabels, List<TestPathPrintContext> pathPrintContexts) {
    public TestSetPrintContext {
        tagLabels = List.copyOf(tagLabels);
        pathPrintContexts = List.copyOf(pathPrintContexts);
    }

    public TestSetPrintContext(Long id, Long testRunId, Long applicationId, Long stageId, Browser browser,
            List<TestPathPrintContext> pathPrintContexts) {
        this(id, testRunId, applicationId, stageId, browser, List.of(), pathPrintContexts);
    }
}
