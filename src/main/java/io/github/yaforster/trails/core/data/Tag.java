package io.github.yaforster.trails.core.data;

import java.util.Objects;

/** A global classification label; its description may also explain why it was retired. */
public record Tag(Long id, String label, String description, boolean retired) {
    public Tag {
        Objects.requireNonNull(id, "Tag ID is required");
        Objects.requireNonNull(label, "Tag label is required");
    }
}
