package io.github.yaforster.trails.adapter.api.asyncapi.model;

import java.util.Map;

/**
 * Server-sent event emitted after an execution failure.
 *
 * @param executionId
 *            execution correlation identifier
 * @param status
 *            failed lifecycle status
 * @param outcome
 *            safe terminal failure category
 * @param message
 *            safe lifecycle summary
 * @param error
 *            safe structured error, when present
 * @param links
 *            public event link and, for persisted failures, result link
 */
public record TestExecutionFailedEventAsyncDTO(String executionId, Status status, Outcome outcome, String message,
        TechnicalError error, Map<String, LinkAsyncDTO> links) {

    public record TechnicalError(String code, String message) {
        public TechnicalError {
            if (!"TECHNICAL_FAILURE".equals(code) || !"Test execution could not be completed.".equals(message)) {
                throw new IllegalArgumentException("Technical event errors must use the public safe description");
            }
        }

        public TechnicalError() {
            this("TECHNICAL_FAILURE", "Test execution could not be completed.");
        }
    }

    public enum Outcome {
        TECHNICAL_FAILURE
    }

    public enum Status {

        FAILED

    }

}
