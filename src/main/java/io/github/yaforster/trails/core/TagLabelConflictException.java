package io.github.yaforster.trails.core;

/** Raised when another active or retired tag already owns the normalized label. */
public final class TagLabelConflictException extends RuntimeException {
    public TagLabelConflictException() {
        super("A tag with this label already exists.");
    }
}
