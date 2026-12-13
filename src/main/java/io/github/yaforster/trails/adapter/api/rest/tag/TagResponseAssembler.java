package io.github.yaforster.trails.adapter.api.rest.tag;

import io.github.yaforster.trails.adapter.api.rest.common.PaginationLinks;
import io.github.yaforster.trails.adapter.api.rest.model.LinkDTO;
import io.github.yaforster.trails.adapter.api.rest.model.PagedTagDTO;
import io.github.yaforster.trails.adapter.api.rest.model.PagedTagTestPlanDTO;
import io.github.yaforster.trails.adapter.api.rest.model.TagAffectedTestPlanDTO;
import io.github.yaforster.trails.adapter.api.rest.model.TagDefinitionDTO;
import io.github.yaforster.trails.adapter.api.rest.model.TagReferenceDTO;
import io.github.yaforster.trails.adapter.api.rest.model.TagResourceDTO;
import io.github.yaforster.trails.app.services.TagDatabaseService;
import io.github.yaforster.trails.core.PagedResult;
import io.github.yaforster.trails.core.data.Tag;
import io.github.yaforster.trails.core.definition.TagDefinition;
import io.github.yaforster.trails.core.persisted.TagAffectedTestPlan;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpMethod;

final class TagResponseAssembler {

    TagDefinition definition(TagDefinitionDTO request) {
        return new TagDefinition(request.getLabel(), request.getDescription());
    }

    TagResourceDTO tag(Tag tag) {
        TagResourceDTO response = new TagResourceDTO();
        response.setId(tag.id());
        response.setLabel(tag.label());
        response.setDescription(tag.description());
        response.setRetired(tag.retired());
        response.setLinks(Map.of("self", link("/api/tags/" + tag.id(), HttpMethod.GET), "testPlans",
                link("/api/tags/" + tag.id() + "/testPlans?page=0&size=20", HttpMethod.GET)));
        return response;
    }

    PagedTagDTO tags(PagedResult<Tag> page, boolean includeRetired, String search) {
        PagedTagDTO response = new PagedTagDTO().page(page.page())
                                                .size(page.size())
                                                .totalElements(Math.toIntExact(page.totalItems()))
                                                .totalPages(page.totalPages())
                                                .items(page.items()
                                                           .stream()
                                                           .map(this::tag)
                                                           .toList());
        response.setLinks(PaginationLinks.forPage(page, pageNumber -> "/api/tags?page=" + pageNumber + "&size="
                + page.size() + "&includeRetired=" + includeRetired + searchParameter(search)));
        return response;
    }

    PagedTagTestPlanDTO affectedPlans(Long tagId, PagedResult<TagAffectedTestPlan> page) {
        PagedTagTestPlanDTO response = new PagedTagTestPlanDTO().page(page.page())
                                                                .size(page.size())
                                                                .totalElements(Math.toIntExact(page.totalItems()))
                                                                .totalPages(page.totalPages())
                                                                .items(page.items()
                                                                           .stream()
                                                                           .map(this::affectedPlan)
                                                                           .toList());
        response.setLinks(PaginationLinks.forPage(page,
                pageNumber -> "/api/tags/" + tagId + "/testPlans?page=" + pageNumber + "&size=" + page.size()));
        return response;
    }

    TagReferenceDTO reference(Long id, String label) {
        return new TagReferenceDTO().id(id)
                                    .label(label);
    }

    private TagAffectedTestPlanDTO affectedPlan(TagAffectedTestPlan plan) {
        return new TagAffectedTestPlanDTO().id(plan.id())
                                           .label(plan.label())
                                           .applicationId(plan.applicationId())
                                           .applicationLabel(plan.applicationLabel())
                                           .stageId(plan.stageId())
                                           .stageLabel(plan.stageLabel())
                                           .retired(plan.retired());
    }

    private LinkDTO link(String href, HttpMethod method) {
        return new LinkDTO().href(href)
                            .method(method.name())
                            .templated(false);
    }

    private String searchParameter(String search) {
        return search == null || search.isBlank()
                ? ""
                : "&search=" + java.net.URLEncoder.encode(search, java.nio.charset.StandardCharsets.UTF_8);
    }
}
