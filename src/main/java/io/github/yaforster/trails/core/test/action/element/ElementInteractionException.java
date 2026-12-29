package io.github.yaforster.trails.core.test.action.element;

/** A user-facing diagnostic for a failed element lookup or interaction. */
public final class ElementInteractionException extends RuntimeException {

    private ElementInteractionException(String message) {
        super(message);
    }

    private ElementInteractionException(String message, Throwable cause) {
        super(message, cause);
    }

    public static ElementInteractionException noVisibleMatch(String text) {
        return new ElementInteractionException("No visible element matches text: " + text);
    }

    public static ElementInteractionException ambiguous(String text, int count) {
        return new ElementInteractionException("Visible text matches " + count + " equally ranked elements: " + text);
    }

    public static ElementInteractionException actionFailed(String operation, RuntimeException cause) {
        String detail = cause.getMessage();
        String reason = detail == null || detail.isBlank() ? cause.getClass().getSimpleName() : detail;
        return new ElementInteractionException("Element was found, but " + operation + " failed: " + reason, cause);
    }
}
