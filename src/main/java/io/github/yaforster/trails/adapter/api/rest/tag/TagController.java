package io.github.yaforster.trails.adapter.api.rest.tag;

import io.github.yaforster.trails.adapter.api.rest.RestProblems;
import io.github.yaforster.trails.adapter.api.rest.deletion.DeletionResponseMapper;
import io.github.yaforster.trails.adapter.api.rest.model.DatabaseDeletionResultDTO;
import io.github.yaforster.trails.adapter.api.rest.model.PagedTagDTO;
import io.github.yaforster.trails.adapter.api.rest.model.PagedTagTestPlanDTO;
import io.github.yaforster.trails.adapter.api.rest.model.TagDefinitionDTO;
import io.github.yaforster.trails.adapter.api.rest.model.TagResourceDTO;
import io.github.yaforster.trails.app.services.TagDatabaseService;
import io.github.yaforster.trails.core.PagedResult;
import io.github.yaforster.trails.core.data.Tag;
import io.github.yaforster.trails.core.persisted.TagAffectedTestPlan;
import java.net.URI;
import java.util.Map;
import java.util.Objects;
import org.openapitools.api.TagApi;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

/** Serves the system-wide tag catalogue and its retirement impact. */
@RestController
public class TagController implements TagApi {

    private static final int DEFAULT_PAGE_SIZE = 20;
    private final TagDatabaseService tags;
    private final TagResponseAssembler responses = new TagResponseAssembler();
    TagController(TagDatabaseService tags) {
        this.tags = Objects.requireNonNull(tags);
    }

    @Override
    public ResponseEntity<PagedTagDTO> listTags(Integer page, Integer size, Boolean includeRetired, String search) {
        validatePage(page, size);
        PagedResult<Tag> result = tags.getTags(
                new TagDatabaseService.TagPage(page, size, Boolean.TRUE.equals(includeRetired), search));
        return ResponseEntity.ok(responses.tags(result, Boolean.TRUE.equals(includeRetired), search));
    }

    @Override
    @PreAuthorize("@trailsAuthorization.canManageResources(authentication)")
    public ResponseEntity<TagResourceDTO> createTag(TagDefinitionDTO request) {
        Tag tag = tags.createTag(responses.definition(request));
        return ResponseEntity.created(URI.create("/api/tags/" + tag.id()))
                             .body(responses.tag(tag));
    }

    @Override
    public ResponseEntity<TagResourceDTO> getTag(Long tagId) {
        return tags.getTag(requireTagId(tagId))
                   .map(responses::tag)
                   .map(ResponseEntity::ok)
                   .orElseThrow(RestProblems::missing);
    }

    @Override
    @PreAuthorize("@trailsAuthorization.canManageResources(authentication)")
    public ResponseEntity<TagResourceDTO> updateTag(Long tagId, TagDefinitionDTO request) {
        return tags.updateTag(requireTagId(tagId), responses.definition(request))
                   .map(responses::tag)
                   .map(ResponseEntity::ok)
                   .orElseThrow(RestProblems::missing);
    }

    @Override
    @PreAuthorize("@trailsAuthorization.canManageResources(authentication)")
    public ResponseEntity<DatabaseDeletionResultDTO> retireTag(Long tagId) {
        var result = tags.retireTag(requireTagId(tagId));
        return ResponseEntity.status(DeletionResponseMapper.status(result))
                             .body(DeletionResponseMapper.toDto(result, Map.of()));
    }

    @Override
    @PreAuthorize("@trailsAuthorization.canManageResources(authentication)")
    public ResponseEntity<DatabaseDeletionResultDTO> restoreTag(Long tagId) {
        var result = tags.restoreTag(requireTagId(tagId));
        return ResponseEntity.status(DeletionResponseMapper.status(result))
                             .body(DeletionResponseMapper.toDto(result, Map.of()));
    }

    @Override
    public ResponseEntity<PagedTagTestPlanDTO> listTagTestPlans(Long tagId, Integer page, Integer size) {
        validatePage(page, size);
        if (tags.getTag(requireTagId(tagId))
                .isEmpty()) {
            throw RestProblems.missing();
        }
        PagedResult<TagAffectedTestPlan> result = tags.getAssignedTestPlans(
                new TagDatabaseService.TagAffectedPlanPage(tagId, page, size));
        return ResponseEntity.ok(responses.affectedPlans(tagId, result));
    }

    private Long requireTagId(Long tagId) {
        if (tagId == null || tagId < 1) {
            throw RestProblems.missing();
        }
        return tagId;
    }

    private void validatePage(Integer page, Integer size) {
        if (page == null || page < 0 || size == null || size < 1 || size > 100) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST);
        }
    }
}
