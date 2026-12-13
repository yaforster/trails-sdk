package io.github.yaforster.trails.core.data;

import java.util.Objects;

/** A current display label resolved from the tag's stable identity. */
public record TagReference(Long id, String label) {
    public TagReference {
        Objects.requireNonNull(id, "Tag ID is required");
        Objects.requireNonNull(label, "Tag label is required");
    }
}
