package io.github.yaforster.trails.adapter.api.rest.common;

import io.github.yaforster.trails.adapter.api.rest.ApiRequestValidationException;
import io.github.yaforster.trails.core.ValidationViolation;
import io.github.yaforster.trails.core.data.TagFilter;
import io.github.yaforster.trails.core.data.TagMatchMode;
import java.util.List;
import java.util.Set;

/** Validates the shared tag filtering query parameters used by plans and results. */
public final class TagFilters {

    private TagFilters() {}

    public static TagFilter fromRequest(Set<Long> tagIds, String tagMatch) {
        List<ValidationViolation> violations = List.of();
        if (tagIds != null && tagIds.stream()
                                    .anyMatch(id -> id == null || id < 1)) {
            violations = List.of(
                    new ValidationViolation("TAG_FILTER_IDS_INVALID", "Tag identifiers must be positive.", "/tagIds"));
        }
        if (!violations.isEmpty()) {
            throw new ApiRequestValidationException(violations);
        }
        TagMatchMode matchMode;
        try {
            matchMode = TagMatchMode.valueOf(tagMatch == null ? "ANY" : tagMatch);
        } catch (IllegalArgumentException exception) {
            throw new ApiRequestValidationException(List.of(new ValidationViolation("TAG_FILTER_MATCH_INVALID",
                    "Tag match mode must be ANY or ALL.", "/tagMatch")));
        }
        return new TagFilter(tagIds == null
                ? List.of()
                : tagIds.stream()
                        .sorted()
                        .toList(),
                matchMode);
    }
}
