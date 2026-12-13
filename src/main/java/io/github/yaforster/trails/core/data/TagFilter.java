package io.github.yaforster.trails.core.data;

import java.util.List;
import java.util.Objects;

public record TagFilter(List<Long> tagIds, TagMatchMode matchMode) {
    public TagFilter {
        tagIds = List.copyOf(Objects.requireNonNull(tagIds, "Tag IDs are required"));
        Objects.requireNonNull(matchMode, "Tag match mode is required");
        if (tagIds.stream()
                  .anyMatch(id -> id == null || id < 1)
                || tagIds.stream()
                         .distinct()
                         .count() != tagIds.size()) {
            throw new IllegalArgumentException("Tag IDs must be positive and unique");
        }
    }

    public static TagFilter none() {
        return new TagFilter(List.of(), TagMatchMode.ANY);
    }
}
