package io.github.yaforster.trails.core;

/** Raised when a complete tag assignment contains a missing or retired tag. */
public final class TagAssignmentException extends RuntimeException {
    public TagAssignmentException() {
        super("Every assigned tag must exist and be active.");
    }
}
