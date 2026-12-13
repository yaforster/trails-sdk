package io.github.yaforster.trails.app.services;

import io.github.yaforster.trails.core.PagedResult;
import io.github.yaforster.trails.core.data.Tag;
import io.github.yaforster.trails.core.data.TagReference;
import io.github.yaforster.trails.core.definition.TagDefinition;
import io.github.yaforster.trails.core.deletion.DatabaseDeletionResult;
import io.github.yaforster.trails.core.persisted.TagAffectedTestPlan;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Persistence boundary for global tag lifecycle and current display labels. */
public interface TagDatabaseService {

    PagedResult<Tag> getTags(TagPage page);

    Optional<Tag> getTag(Long tagId);

    Tag createTag(TagDefinition definition);

    Optional<Tag> updateTag(Long tagId, TagDefinition definition);

    DatabaseDeletionResult retireTag(Long tagId);

    DatabaseDeletionResult restoreTag(Long tagId);

    PagedResult<TagAffectedTestPlan> getAssignedTestPlans(TagAffectedPlanPage page);

    List<TagReference> findTagReferences(Collection<Long> tagIds);

    record TagPage(int page, int size, boolean includeRetired, String search) {
    }

    record TagAffectedPlanPage(Long tagId, int page, int size) {
    }

}
