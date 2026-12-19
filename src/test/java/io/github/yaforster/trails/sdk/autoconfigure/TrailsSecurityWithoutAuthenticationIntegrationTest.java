package io.github.yaforster.trails.sdk.autoconfigure;

import io.github.yaforster.trails.app.services.ApplicationDatabaseService;
import io.github.yaforster.trails.app.services.ActionQueryService;
import io.github.yaforster.trails.app.services.ActionResultQueryService;
import io.github.yaforster.trails.app.services.ActionResultScreenshotQueryService;
import io.github.yaforster.trails.app.services.ArtifactQueryService;
import io.github.yaforster.trails.app.services.ElementDatabaseService;
import io.github.yaforster.trails.app.services.PrintService;
import io.github.yaforster.trails.app.services.ScreenshotDatabaseService;
import io.github.yaforster.trails.app.services.StageDatabaseService;
import io.github.yaforster.trails.app.services.TestDataDatabaseService;
import io.github.yaforster.trails.app.services.TestPlanDatabaseService;
import io.github.yaforster.trails.app.services.TestRunResultDatabaseService;
import io.github.yaforster.trails.app.services.TestSetResultQueryService;
import io.github.yaforster.trails.app.services.TestPathResultQueryService;
import io.github.yaforster.trails.core.PagedResult;
import io.github.yaforster.trails.core.ArtifactType;
import io.github.yaforster.trails.core.data.ElementType;
import io.github.yaforster.trails.core.data.TestDataEntry;
import io.github.yaforster.trails.core.data.TestDataSet;
import io.github.yaforster.trails.core.persisted.PersistedApplication;
import io.github.yaforster.trails.core.persisted.PersistedAction;
import io.github.yaforster.trails.core.persisted.ActionResultType;
import io.github.yaforster.trails.core.persisted.PersistedActionResult;
import io.github.yaforster.trails.core.persisted.PersistedArtifact;
import io.github.yaforster.trails.core.persisted.PersistedArtifactFile;
import io.github.yaforster.trails.core.persisted.PersistedElement;
import io.github.yaforster.trails.core.persisted.PersistedStage;
import io.github.yaforster.trails.core.persisted.PersistedTestPlan;
import io.github.yaforster.trails.core.persisted.PersistedTestRunHistory;
import io.github.yaforster.trails.core.persisted.PersistedTestRunResult;
import io.github.yaforster.trails.core.persisted.PersistedTestRunStatistics;
import io.github.yaforster.trails.core.persisted.PersistedTestSetResult;
import io.github.yaforster.trails.core.persisted.PersistedTestPathResult;
import io.github.yaforster.trails.core.data.ResultIndicator;
import io.github.yaforster.trails.core.definition.TestPlanDefinition;
import io.github.yaforster.trails.core.test.Action;
import io.github.yaforster.trails.core.test.Browser;
import io.github.yaforster.trails.core.test.action.element.LocatorType;
import io.github.yaforster.trails.core.test.Position;
import io.github.yaforster.trails.core.test.action.browser.SwitchWebsiteAction;
import io.github.yaforster.trails.core.test.action.value.FixedValueInstruction;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = TrailsSecurityTestApplication.class)
@AutoConfigureMockMvc
class TrailsSecurityWithoutAuthenticationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ApplicationDatabaseService applicationDatabaseService;
    @Autowired
    private ActionQueryService actionQueryService;
    @Autowired
    private StageDatabaseService stageDatabaseService;
    @Autowired
    private ElementDatabaseService elementDatabaseService;
    @Autowired
    private ScreenshotDatabaseService screenshotDatabaseService;
    @Autowired
    private TestDataDatabaseService testDataDatabaseService;
    @Autowired
    private TestPlanDatabaseService testPlanDatabaseService;
    @Autowired
    private TestRunResultDatabaseService testRunResultDatabaseService;
    @Autowired
    private TestSetResultQueryService testSetResultQueryService;
    @Autowired
    private TestPathResultQueryService testPathResultQueryService;
    @Autowired
    private ActionResultQueryService actionResultQueryService;
    @Autowired
    private ActionResultScreenshotQueryService actionResultScreenshotQueryService;
    @Autowired
    private ArtifactQueryService artifactQueryService;
    @Autowired
    private PrintService printer;

    @BeforeEach
    void resetPersistenceMocks() {
        reset(applicationDatabaseService, actionQueryService, stageDatabaseService, elementDatabaseService,
                screenshotDatabaseService, testDataDatabaseService, testPlanDatabaseService,
                testRunResultDatabaseService, testSetResultQueryService, testPathResultQueryService,
                actionResultQueryService, actionResultScreenshotQueryService, artifactQueryService, printer);
    }

    @DisplayName("Permit API reads when authentication is not registered")
    @Test
    void shouldPermitApiReadsWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/api/security-probe"))
               .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Permit user route reads when authentication is not registered")
    void shouldPermitUserReadsWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/user/security-probe"))
               .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Permit API writes when authentication is not registered")
    void shouldPermitApiWritesWithoutAuthentication() throws Exception {
        mockMvc.perform(post("/api/security-probe"))
               .andExpect(status().isOk());
    }

    @DisplayName("Should not expose identity bound user profiles without an authentication adapter")
    @Test
    void shouldNotExposeIdentityBoundUserProfilesWithoutAnAuthenticationAdapter() throws Exception {
        mockMvc.perform(get("/user/profile"))
               .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Expose complete capability metadata without authentication adapter (HTTP status)")
    void shouldExposeCompleteCapabilityMetadataWithoutAuthenticationAdapter_HTTPStatus() throws Exception {
        mockMvc.perform(get("/api/capabilities"))
               .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Expose complete capability metadata without authentication adapter (item 0 name)")
    void shouldExposeCompleteCapabilityMetadataWithoutAuthenticationAdapter_Item0Name() throws Exception {
        mockMvc.perform(get("/api/capabilities"))
               .andExpect(jsonPath("$[0].name").value("USER_IMAGE_MAX_HEIGHT"));
    }

    @Test
    @DisplayName("Expose complete capability metadata without authentication adapter (item 0 value)")
    void shouldExposeCompleteCapabilityMetadataWithoutAuthenticationAdapter_Item0Value() throws Exception {
        mockMvc.perform(get("/api/capabilities"))
               .andExpect(jsonPath("$[0].value").value("1920"));
    }

    @Test
    @DisplayName("Expose complete capability metadata without authentication adapter (item 4 name)")
    void shouldExposeCompleteCapabilityMetadataWithoutAuthenticationAdapter_Item4Name() throws Exception {
        mockMvc.perform(get("/api/capabilities"))
               .andExpect(jsonPath("$[4].name").value("FILE_DOWNLOAD_TIMEOUT_MILLIS"));
    }

    @Test
    @DisplayName("Expose complete capability metadata without authentication adapter (item 4 value)")
    void shouldExposeCompleteCapabilityMetadataWithoutAuthenticationAdapter_Item4Value() throws Exception {
        mockMvc.perform(get("/api/capabilities"))
               .andExpect(jsonPath("$[4].value").value("30000"));
    }

    @Test
    @DisplayName("Expose complete capability metadata without authentication adapter (item 5 name)")
    void shouldExposeCompleteCapabilityMetadataWithoutAuthenticationAdapter_Item5Name() throws Exception {
        mockMvc.perform(get("/api/capabilities"))
               .andExpect(jsonPath("$[5].name").value("USER_FEATURES_ACTIVE"));
    }

    @Test
    @DisplayName("Expose complete capability metadata without authentication adapter (item 5 value)")
    void shouldExposeCompleteCapabilityMetadataWithoutAuthenticationAdapter_Item5Value() throws Exception {
        mockMvc.perform(get("/api/capabilities"))
               .andExpect(jsonPath("$[5].value").value("false"));
    }

    @DisplayName("Should expose application resource without authentication adapter")
    @Test
    void shouldExposeApplicationResourceWithoutAuthenticationAdapter() throws Exception {
        when(applicationDatabaseService.getApplications(
                new ApplicationDatabaseService.ApplicationPage(0, 20, false))).thenReturn(
                        PagedResult.singlePage(List.of(new PersistedApplication(12L, "Trails"))));
        when(stageDatabaseService.findApplicationIdsWithStages(
                new StageDatabaseService.ApplicationsWithStages(List.of(12L)))).thenReturn(Set.of());

        mockMvc.perform(get("/api/applications"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.items[0].id").value(12))
               .andExpect(jsonPath("$._links.create.method").value("PUT"));
    }

    @Test
    @DisplayName("Keep retired application page links and child navigation scoped to the requested collection (HTTP status)")
    void shouldKeepRetiredApplicationPageLinksAndChildNavigationScopedToTheRequestedCollection_HTTPStatus()
            throws Exception {
        PersistedApplication retired = new PersistedApplication(12L, "Archived", true);
        when(applicationDatabaseService.getApplications(
                new ApplicationDatabaseService.ApplicationPage(1, 1, true))).thenReturn(
                        new PagedResult<>(List.of(retired), 1, 1, 3));
        when(stageDatabaseService.findApplicationIdsWithStages(
                new StageDatabaseService.ApplicationsWithStages(List.of(12L)))).thenReturn(Set.of(12L));

        mockMvc.perform(get("/api/applications?page=1&size=1&includeRetired=true"))
               .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Keep retired application page links and child navigation scoped to the requested collection (page)")
    void shouldKeepRetiredApplicationPageLinksAndChildNavigationScopedToTheRequestedCollection_Page() throws Exception {
        PersistedApplication retired = new PersistedApplication(12L, "Archived", true);
        when(applicationDatabaseService.getApplications(
                new ApplicationDatabaseService.ApplicationPage(1, 1, true))).thenReturn(
                        new PagedResult<>(List.of(retired), 1, 1, 3));
        when(stageDatabaseService.findApplicationIdsWithStages(
                new StageDatabaseService.ApplicationsWithStages(List.of(12L)))).thenReturn(Set.of(12L));

        mockMvc.perform(get("/api/applications?page=1&size=1&includeRetired=true"))
               .andExpect(jsonPath("$.page").value(1));
    }

    @Test
    @DisplayName("Keep retired application page links and child navigation scoped to the requested collection (totalPages)")
    void shouldKeepRetiredApplicationPageLinksAndChildNavigationScopedToTheRequestedCollection_TotalPages()
            throws Exception {
        PersistedApplication retired = new PersistedApplication(12L, "Archived", true);
        when(applicationDatabaseService.getApplications(
                new ApplicationDatabaseService.ApplicationPage(1, 1, true))).thenReturn(
                        new PagedResult<>(List.of(retired), 1, 1, 3));
        when(stageDatabaseService.findApplicationIdsWithStages(
                new StageDatabaseService.ApplicationsWithStages(List.of(12L)))).thenReturn(Set.of(12L));

        mockMvc.perform(get("/api/applications?page=1&size=1&includeRetired=true"))
               .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    @DisplayName("Keep retired application page links and child navigation scoped to the requested collection (items item 0 retired)")
    void shouldKeepRetiredApplicationPageLinksAndChildNavigationScopedToTheRequestedCollection_ItemsItem0Retired()
            throws Exception {
        PersistedApplication retired = new PersistedApplication(12L, "Archived", true);
        when(applicationDatabaseService.getApplications(
                new ApplicationDatabaseService.ApplicationPage(1, 1, true))).thenReturn(
                        new PagedResult<>(List.of(retired), 1, 1, 3));
        when(stageDatabaseService.findApplicationIdsWithStages(
                new StageDatabaseService.ApplicationsWithStages(List.of(12L)))).thenReturn(Set.of(12L));

        mockMvc.perform(get("/api/applications?page=1&size=1&includeRetired=true"))
               .andExpect(jsonPath("$.items[0].retired").value(true));
    }

    @Test
    @DisplayName("Keep retired application page links and child navigation scoped to the requested collection (items item 0 links stages href)")
    void shouldKeepRetiredApplicationPageLinksAndChildNavigationScopedToTheRequestedCollection_ItemsItem0LinksStagesHref()
            throws Exception {
        PersistedApplication retired = new PersistedApplication(12L, "Archived", true);
        when(applicationDatabaseService.getApplications(
                new ApplicationDatabaseService.ApplicationPage(1, 1, true))).thenReturn(
                        new PagedResult<>(List.of(retired), 1, 1, 3));
        when(stageDatabaseService.findApplicationIdsWithStages(
                new StageDatabaseService.ApplicationsWithStages(List.of(12L)))).thenReturn(Set.of(12L));

        mockMvc.perform(get("/api/applications?page=1&size=1&includeRetired=true"))
               .andExpect(jsonPath("$.items[0]._links.stages.href").value(
                       "/api/applications/12/stages?page=0&size=20&includeRetired=true"));
    }

    @Test
    @DisplayName("Keep retired application page links and child navigation scoped to the requested collection (items item 0 links restore href)")
    void shouldKeepRetiredApplicationPageLinksAndChildNavigationScopedToTheRequestedCollection_ItemsItem0LinksRestoreHref()
            throws Exception {
        PersistedApplication retired = new PersistedApplication(12L, "Archived", true);
        when(applicationDatabaseService.getApplications(
                new ApplicationDatabaseService.ApplicationPage(1, 1, true))).thenReturn(
                        new PagedResult<>(List.of(retired), 1, 1, 3));
        when(stageDatabaseService.findApplicationIdsWithStages(
                new StageDatabaseService.ApplicationsWithStages(List.of(12L)))).thenReturn(Set.of(12L));

        mockMvc.perform(get("/api/applications?page=1&size=1&includeRetired=true"))
               .andExpect(jsonPath("$.items[0]._links.restore.href").value("/api/applications/12/restore"));
    }

    @Test
    @DisplayName("Keep retired application page links and child navigation scoped to the requested collection (links next href)")
    void shouldKeepRetiredApplicationPageLinksAndChildNavigationScopedToTheRequestedCollection_LinksNextHref()
            throws Exception {
        PersistedApplication retired = new PersistedApplication(12L, "Archived", true);
        when(applicationDatabaseService.getApplications(
                new ApplicationDatabaseService.ApplicationPage(1, 1, true))).thenReturn(
                        new PagedResult<>(List.of(retired), 1, 1, 3));
        when(stageDatabaseService.findApplicationIdsWithStages(
                new StageDatabaseService.ApplicationsWithStages(List.of(12L)))).thenReturn(Set.of(12L));

        mockMvc.perform(get("/api/applications?page=1&size=1&includeRetired=true"))
               .andExpect(jsonPath("$._links.next.href").value("/api/applications?page=2&size=1&includeRetired=true"));
    }

    @Test
    @DisplayName("Keep retired application page links and child navigation scoped to the requested collection (links prev href)")
    void shouldKeepRetiredApplicationPageLinksAndChildNavigationScopedToTheRequestedCollection_LinksPrevHref()
            throws Exception {
        PersistedApplication retired = new PersistedApplication(12L, "Archived", true);
        when(applicationDatabaseService.getApplications(
                new ApplicationDatabaseService.ApplicationPage(1, 1, true))).thenReturn(
                        new PagedResult<>(List.of(retired), 1, 1, 3));
        when(stageDatabaseService.findApplicationIdsWithStages(
                new StageDatabaseService.ApplicationsWithStages(List.of(12L)))).thenReturn(Set.of(12L));

        mockMvc.perform(get("/api/applications?page=1&size=1&includeRetired=true"))
               .andExpect(jsonPath("$._links.prev.href").value("/api/applications?page=0&size=1&includeRetired=true"));
    }

    @Test
    @DisplayName("Expose closed action catalogue through the atomic persistence composition (HTTP status)")
    void shouldExposeClosedActionCatalogueThroughTheAtomicPersistenceComposition_HTTPStatus() throws Exception {
        PersistedAction action = new PersistedAction(45L, 34L, 56L, SwitchWebsiteAction.builder()
                                                                                       .actionID(45L)
                                                                                       .label("Open checkout")
                                                                                       .nextActions(List.of())
                                                                                       .position(new Position(
                                                                                               BigDecimal.ONE,
                                                                                               BigDecimal.TEN))
                                                                                       .computationInstruction(
                                                                                               new FixedValueInstruction(
                                                                                                       "https://trails.example/checkout"))
                                                                                       .build());
        when(actionQueryService.listActions(new ActionQueryService.ActionPage(12L, 23L, 34L, 0, 20))).thenReturn(
                java.util.Optional.of(PagedResult.singlePage(List.of(action))));

        mockMvc.perform(get("/api/applications/12/stages/23/testPlans/34/actions"))
               .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Expose closed action catalogue through the atomic persistence composition (items item 0 actionID)")
    void shouldExposeClosedActionCatalogueThroughTheAtomicPersistenceComposition_ItemsItem0ActionID() throws Exception {
        PersistedAction action = new PersistedAction(45L, 34L, 56L, SwitchWebsiteAction.builder()
                                                                                       .actionID(45L)
                                                                                       .label("Open checkout")
                                                                                       .nextActions(List.of())
                                                                                       .position(new Position(
                                                                                               BigDecimal.ONE,
                                                                                               BigDecimal.TEN))
                                                                                       .computationInstruction(
                                                                                               new FixedValueInstruction(
                                                                                                       "https://trails.example/checkout"))
                                                                                       .build());
        when(actionQueryService.listActions(new ActionQueryService.ActionPage(12L, 23L, 34L, 0, 20))).thenReturn(
                java.util.Optional.of(PagedResult.singlePage(List.of(action))));

        mockMvc.perform(get("/api/applications/12/stages/23/testPlans/34/actions"))
               .andExpect(jsonPath("$.items[0].actionID").value(45));
    }

    @Test
    @DisplayName("Expose closed action catalogue through the atomic persistence composition (items item 0 referenceID)")
    void shouldExposeClosedActionCatalogueThroughTheAtomicPersistenceComposition_ItemsItem0ReferenceID()
            throws Exception {
        PersistedAction action = new PersistedAction(45L, 34L, 56L, SwitchWebsiteAction.builder()
                                                                                       .actionID(45L)
                                                                                       .label("Open checkout")
                                                                                       .nextActions(List.of())
                                                                                       .position(new Position(
                                                                                               BigDecimal.ONE,
                                                                                               BigDecimal.TEN))
                                                                                       .computationInstruction(
                                                                                               new FixedValueInstruction(
                                                                                                       "https://trails.example/checkout"))
                                                                                       .build());
        when(actionQueryService.listActions(new ActionQueryService.ActionPage(12L, 23L, 34L, 0, 20))).thenReturn(
                java.util.Optional.of(PagedResult.singlePage(List.of(action))));

        mockMvc.perform(get("/api/applications/12/stages/23/testPlans/34/actions"))
               .andExpect(jsonPath("$.items[0].referenceID").value(56));
    }

    @Test
    @DisplayName("Expose closed action catalogue through the atomic persistence composition (items item 0 details detailsType)")
    void shouldExposeClosedActionCatalogueThroughTheAtomicPersistenceComposition_ItemsItem0DetailsDetailsType()
            throws Exception {
        PersistedAction action = new PersistedAction(45L, 34L, 56L, SwitchWebsiteAction.builder()
                                                                                       .actionID(45L)
                                                                                       .label("Open checkout")
                                                                                       .nextActions(List.of())
                                                                                       .position(new Position(
                                                                                               BigDecimal.ONE,
                                                                                               BigDecimal.TEN))
                                                                                       .computationInstruction(
                                                                                               new FixedValueInstruction(
                                                                                                       "https://trails.example/checkout"))
                                                                                       .build());
        when(actionQueryService.listActions(new ActionQueryService.ActionPage(12L, 23L, 34L, 0, 20))).thenReturn(
                java.util.Optional.of(PagedResult.singlePage(List.of(action))));

        mockMvc.perform(get("/api/applications/12/stages/23/testPlans/34/actions"))
               .andExpect(jsonPath("$.items[0].details.detailsType").value("SWITCH_WEBSITE"));
    }

    @Test
    @DisplayName("Expose closed action catalogue through the atomic persistence composition (items item 0 details valueComputation computation)")
    void shouldExposeClosedActionCatalogueThroughTheAtomicPersistenceComposition_ItemsItem0DetailsValueComputationComputation()
            throws Exception {
        PersistedAction action = new PersistedAction(45L, 34L, 56L, SwitchWebsiteAction.builder()
                                                                                       .actionID(45L)
                                                                                       .label("Open checkout")
                                                                                       .nextActions(List.of())
                                                                                       .position(new Position(
                                                                                               BigDecimal.ONE,
                                                                                               BigDecimal.TEN))
                                                                                       .computationInstruction(
                                                                                               new FixedValueInstruction(
                                                                                                       "https://trails.example/checkout"))
                                                                                       .build());
        when(actionQueryService.listActions(new ActionQueryService.ActionPage(12L, 23L, 34L, 0, 20))).thenReturn(
                java.util.Optional.of(PagedResult.singlePage(List.of(action))));

        mockMvc.perform(get("/api/applications/12/stages/23/testPlans/34/actions"))
               .andExpect(jsonPath("$.items[0].details.valueComputation.computation").value("FIXED"));
    }

    @Test
    @DisplayName("Expose closed action catalogue through the atomic persistence composition (links self href)")
    void shouldExposeClosedActionCatalogueThroughTheAtomicPersistenceComposition_LinksSelfHref() throws Exception {
        PersistedAction action = new PersistedAction(45L, 34L, 56L, SwitchWebsiteAction.builder()
                                                                                       .actionID(45L)
                                                                                       .label("Open checkout")
                                                                                       .nextActions(List.of())
                                                                                       .position(new Position(
                                                                                               BigDecimal.ONE,
                                                                                               BigDecimal.TEN))
                                                                                       .computationInstruction(
                                                                                               new FixedValueInstruction(
                                                                                                       "https://trails.example/checkout"))
                                                                                       .build());
        when(actionQueryService.listActions(new ActionQueryService.ActionPage(12L, 23L, 34L, 0, 20))).thenReturn(
                java.util.Optional.of(PagedResult.singlePage(List.of(action))));

        mockMvc.perform(get("/api/applications/12/stages/23/testPlans/34/actions"))
               .andExpect(jsonPath("$._links.self.href").value(
                       "/api/applications/12/stages/23/testPlans/34/actions?page=0&size=1"));
    }

    @Test
    @DisplayName("Expose closed action catalogue through the atomic persistence composition (links testPlan href)")
    void shouldExposeClosedActionCatalogueThroughTheAtomicPersistenceComposition_LinksTestPlanHref() throws Exception {
        PersistedAction action = new PersistedAction(45L, 34L, 56L, SwitchWebsiteAction.builder()
                                                                                       .actionID(45L)
                                                                                       .label("Open checkout")
                                                                                       .nextActions(List.of())
                                                                                       .position(new Position(
                                                                                               BigDecimal.ONE,
                                                                                               BigDecimal.TEN))
                                                                                       .computationInstruction(
                                                                                               new FixedValueInstruction(
                                                                                                       "https://trails.example/checkout"))
                                                                                       .build());
        when(actionQueryService.listActions(new ActionQueryService.ActionPage(12L, 23L, 34L, 0, 20))).thenReturn(
                java.util.Optional.of(PagedResult.singlePage(List.of(action))));

        mockMvc.perform(get("/api/applications/12/stages/23/testPlans/34/actions"))
               .andExpect(jsonPath("$._links.testPlan.href").value(
                       "/api/applications/12/stages/23/testPlans/34?includeRetired=false"));
    }

    @Test
    @DisplayName("Return the contract validation error for an invalid action page (HTTP status)")
    void shouldReturnTheContractValidationErrorForAnInvalidActionPage_HTTPStatus() throws Exception {
        mockMvc.perform(get("/api/applications/12/stages/23/testPlans/34/actions?page=-1&size=0"))
               .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Return the contract validation error for an invalid action page (content type)")
    void shouldReturnTheContractValidationErrorForAnInvalidActionPage_ContentType() throws Exception {
        mockMvc.perform(get("/api/applications/12/stages/23/testPlans/34/actions?page=-1&size=0"))
               .andExpect(content().contentType("application/problem+json"));
    }

    @Test
    @DisplayName("Return the contract validation error for an invalid action page (type)")
    void shouldReturnTheContractValidationErrorForAnInvalidActionPage_Type() throws Exception {
        mockMvc.perform(get("/api/applications/12/stages/23/testPlans/34/actions?page=-1&size=0"))
               .andExpect(jsonPath("$.type").value("about:blank"));
    }

    @Test
    @DisplayName("Return the contract validation error for an invalid action page (title)")
    void shouldReturnTheContractValidationErrorForAnInvalidActionPage_Title() throws Exception {
        mockMvc.perform(get("/api/applications/12/stages/23/testPlans/34/actions?page=-1&size=0"))
               .andExpect(jsonPath("$.title").value("Bad Request"));
    }

    @Test
    @DisplayName("Return the contract validation error for an invalid action page (status)")
    void shouldReturnTheContractValidationErrorForAnInvalidActionPage_Status() throws Exception {
        mockMvc.perform(get("/api/applications/12/stages/23/testPlans/34/actions?page=-1&size=0"))
               .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("Return the contract validation error for an invalid action page (category)")
    void shouldReturnTheContractValidationErrorForAnInvalidActionPage_Category() throws Exception {
        mockMvc.perform(get("/api/applications/12/stages/23/testPlans/34/actions?page=-1&size=0"))
               .andExpect(jsonPath("$.category").value("USER_INPUT"));
    }

    @Test
    @DisplayName("Return the contract validation error for an invalid action page (instance)")
    void shouldReturnTheContractValidationErrorForAnInvalidActionPage_Instance() throws Exception {
        mockMvc.perform(get("/api/applications/12/stages/23/testPlans/34/actions?page=-1&size=0"))
               .andExpect(jsonPath("$.instance").doesNotExist());
    }

    @Test
    @DisplayName("Return the contract validation error for an invalid action page (violations item 0 code)")
    void shouldReturnTheContractValidationErrorForAnInvalidActionPage_ViolationsItem0Code() throws Exception {
        mockMvc.perform(get("/api/applications/12/stages/23/testPlans/34/actions?page=-1&size=0"))
               .andExpect(jsonPath("$.violations[0].code").value("REQUEST_CONSTRAINT_VIOLATION"));
    }

    @Test
    @DisplayName("Return the contract validation error for an invalid action page (violations item 0 path)")
    void shouldReturnTheContractValidationErrorForAnInvalidActionPage_ViolationsItem0Path() throws Exception {
        mockMvc.perform(get("/api/applications/12/stages/23/testPlans/34/actions?page=-1&size=0"))
               .andExpect(jsonPath("$.violations[0].path").value("/page"));
    }

    @Test
    @DisplayName("Return the contract validation error for an invalid action page (violations item 1 code)")
    void shouldReturnTheContractValidationErrorForAnInvalidActionPage_ViolationsItem1Code() throws Exception {
        mockMvc.perform(get("/api/applications/12/stages/23/testPlans/34/actions?page=-1&size=0"))
               .andExpect(jsonPath("$.violations[1].code").value("REQUEST_CONSTRAINT_VIOLATION"));
    }

    @Test
    @DisplayName("Return the contract validation error for an invalid action page (violations item 1 path)")
    void shouldReturnTheContractValidationErrorForAnInvalidActionPage_ViolationsItem1Path() throws Exception {
        mockMvc.perform(get("/api/applications/12/stages/23/testPlans/34/actions?page=-1&size=0"))
               .andExpect(jsonPath("$.violations[1].path").value("/size"));
    }

    @Test
    @DisplayName("Expose test plan navigation through the atomic persistence composition (HTTP status)")
    void shouldExposeTestPlanNavigationThroughTheAtomicPersistenceComposition_HTTPStatus() throws Exception {
        PersistedTestPlan testPlan = new PersistedTestPlan(34L, 12L, 23L, "Checkout", false);
        when(testPlanDatabaseService.getTestPlans(
                new TestPlanDatabaseService.TestPlanPage(12L, 23L, 0, 20, false))).thenReturn(
                        PagedResult.singlePage(List.of(testPlan)));
        when(testPlanDatabaseService.findTestPlanIdsWithActions(
                new TestPlanDatabaseService.TestPlanActions(12L, 23L, List.of(34L)))).thenReturn(Set.of(34L));

        mockMvc.perform(get("/api/applications/12/stages/23/testPlans"))
               .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Expose test plan navigation through the atomic persistence composition (items item 0 id)")
    void shouldExposeTestPlanNavigationThroughTheAtomicPersistenceComposition_ItemsItem0Id() throws Exception {
        PersistedTestPlan testPlan = new PersistedTestPlan(34L, 12L, 23L, "Checkout", false);
        when(testPlanDatabaseService.getTestPlans(
                new TestPlanDatabaseService.TestPlanPage(12L, 23L, 0, 20, false))).thenReturn(
                        PagedResult.singlePage(List.of(testPlan)));
        when(testPlanDatabaseService.findTestPlanIdsWithActions(
                new TestPlanDatabaseService.TestPlanActions(12L, 23L, List.of(34L)))).thenReturn(Set.of(34L));

        mockMvc.perform(get("/api/applications/12/stages/23/testPlans"))
               .andExpect(jsonPath("$.items[0].id").value(34));
    }

    @Test
    @DisplayName("Expose test plan navigation through the atomic persistence composition (items item 0 links steps href)")
    void shouldExposeTestPlanNavigationThroughTheAtomicPersistenceComposition_ItemsItem0LinksStepsHref()
            throws Exception {
        PersistedTestPlan testPlan = new PersistedTestPlan(34L, 12L, 23L, "Checkout", false);
        when(testPlanDatabaseService.getTestPlans(
                new TestPlanDatabaseService.TestPlanPage(12L, 23L, 0, 20, false))).thenReturn(
                        PagedResult.singlePage(List.of(testPlan)));
        when(testPlanDatabaseService.findTestPlanIdsWithActions(
                new TestPlanDatabaseService.TestPlanActions(12L, 23L, List.of(34L)))).thenReturn(Set.of(34L));

        mockMvc.perform(get("/api/applications/12/stages/23/testPlans"))
               .andExpect(jsonPath("$.items[0]._links.steps.href").value(
                       "/api/applications/12/stages/23/testPlans/34/actions?page=0&size=20"));
    }

    @Test
    @DisplayName("Expose test plan navigation through the atomic persistence composition (items item 0 links delete method)")
    void shouldExposeTestPlanNavigationThroughTheAtomicPersistenceComposition_ItemsItem0LinksDeleteMethod()
            throws Exception {
        PersistedTestPlan testPlan = new PersistedTestPlan(34L, 12L, 23L, "Checkout", false);
        when(testPlanDatabaseService.getTestPlans(
                new TestPlanDatabaseService.TestPlanPage(12L, 23L, 0, 20, false))).thenReturn(
                        PagedResult.singlePage(List.of(testPlan)));
        when(testPlanDatabaseService.findTestPlanIdsWithActions(
                new TestPlanDatabaseService.TestPlanActions(12L, 23L, List.of(34L)))).thenReturn(Set.of(34L));

        mockMvc.perform(get("/api/applications/12/stages/23/testPlans"))
               .andExpect(jsonPath("$.items[0]._links.delete.method").value("DELETE"));
    }

    @Test
    @DisplayName("Expose test plan navigation through the atomic persistence composition (links create method)")
    void shouldExposeTestPlanNavigationThroughTheAtomicPersistenceComposition_LinksCreateMethod() throws Exception {
        PersistedTestPlan testPlan = new PersistedTestPlan(34L, 12L, 23L, "Checkout", false);
        when(testPlanDatabaseService.getTestPlans(
                new TestPlanDatabaseService.TestPlanPage(12L, 23L, 0, 20, false))).thenReturn(
                        PagedResult.singlePage(List.of(testPlan)));
        when(testPlanDatabaseService.findTestPlanIdsWithActions(
                new TestPlanDatabaseService.TestPlanActions(12L, 23L, List.of(34L)))).thenReturn(Set.of(34L));

        mockMvc.perform(get("/api/applications/12/stages/23/testPlans"))
               .andExpect(jsonPath("$._links.create.method").value("PUT"));
    }

    @Test
    @DisplayName("Expose test run summary and navigation through the atomic persistence composition (HTTP status)")
    void shouldExposeTestRunSummaryAndNavigationThroughTheAtomicPersistenceComposition_HTTPStatus() throws Exception {
        PersistedTestRunResult result = new PersistedTestRunResult(45L, 12L, 23L, 34L,
                Timestamp.valueOf("2026-10-03 12:34:56"), ResultIndicator.SUCCESS, "Checkout");
        when(testRunResultDatabaseService.listTestRuns(
                new TestRunResultDatabaseService.TestRunPage(12L, 23L, 0, 20))).thenReturn(
                        java.util.Optional.of(PagedResult.singlePage(List.of(result))));

        mockMvc.perform(get("/api/applications/12/stages/23/testruns"))
               .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Expose test run summary and navigation through the atomic persistence composition (items item 0 id)")
    void shouldExposeTestRunSummaryAndNavigationThroughTheAtomicPersistenceComposition_ItemsItem0Id() throws Exception {
        PersistedTestRunResult result = new PersistedTestRunResult(45L, 12L, 23L, 34L,
                Timestamp.valueOf("2026-10-03 12:34:56"), ResultIndicator.SUCCESS, "Checkout");
        when(testRunResultDatabaseService.listTestRuns(
                new TestRunResultDatabaseService.TestRunPage(12L, 23L, 0, 20))).thenReturn(
                        java.util.Optional.of(PagedResult.singlePage(List.of(result))));

        mockMvc.perform(get("/api/applications/12/stages/23/testruns"))
               .andExpect(jsonPath("$.items[0].id").value(45));
    }

    @Test
    @DisplayName("Expose test run summary and navigation through the atomic persistence composition (items item 0 indicator)")
    void shouldExposeTestRunSummaryAndNavigationThroughTheAtomicPersistenceComposition_ItemsItem0Indicator()
            throws Exception {
        PersistedTestRunResult result = new PersistedTestRunResult(45L, 12L, 23L, 34L,
                Timestamp.valueOf("2026-10-03 12:34:56"), ResultIndicator.SUCCESS, "Checkout");
        when(testRunResultDatabaseService.listTestRuns(
                new TestRunResultDatabaseService.TestRunPage(12L, 23L, 0, 20))).thenReturn(
                        java.util.Optional.of(PagedResult.singlePage(List.of(result))));

        mockMvc.perform(get("/api/applications/12/stages/23/testruns"))
               .andExpect(jsonPath("$.items[0].indicator").value("SUCCESS"));
    }

    @Test
    @DisplayName("Expose test run summary and navigation through the atomic persistence composition (items item 0 links testSets href)")
    void shouldExposeTestRunSummaryAndNavigationThroughTheAtomicPersistenceComposition_ItemsItem0LinksTestSetsHref()
            throws Exception {
        PersistedTestRunResult result = new PersistedTestRunResult(45L, 12L, 23L, 34L,
                Timestamp.valueOf("2026-10-03 12:34:56"), ResultIndicator.SUCCESS, "Checkout");
        when(testRunResultDatabaseService.listTestRuns(
                new TestRunResultDatabaseService.TestRunPage(12L, 23L, 0, 20))).thenReturn(
                        java.util.Optional.of(PagedResult.singlePage(List.of(result))));

        mockMvc.perform(get("/api/applications/12/stages/23/testruns"))
               .andExpect(jsonPath("$.items[0]._links.testSets.href").value(
                       "/api/testruns/12/23/45/browsers?page=0&size=20"));
    }

    @Test
    @DisplayName("Expose test run summary and navigation through the atomic persistence composition (items item 0 links print href)")
    void shouldExposeTestRunSummaryAndNavigationThroughTheAtomicPersistenceComposition_ItemsItem0LinksPrintHref()
            throws Exception {
        PersistedTestRunResult result = new PersistedTestRunResult(45L, 12L, 23L, 34L,
                Timestamp.valueOf("2026-10-03 12:34:56"), ResultIndicator.SUCCESS, "Checkout");
        when(testRunResultDatabaseService.listTestRuns(
                new TestRunResultDatabaseService.TestRunPage(12L, 23L, 0, 20))).thenReturn(
                        java.util.Optional.of(PagedResult.singlePage(List.of(result))));

        mockMvc.perform(get("/api/applications/12/stages/23/testruns"))
               .andExpect(jsonPath("$.items[0]._links.print.href").value("/api/testruns/12/23/45/print"));
    }

    @Test
    @DisplayName("Expose test run summary and navigation through the atomic persistence composition (links self href)")
    void shouldExposeTestRunSummaryAndNavigationThroughTheAtomicPersistenceComposition_LinksSelfHref()
            throws Exception {
        PersistedTestRunResult result = new PersistedTestRunResult(45L, 12L, 23L, 34L,
                Timestamp.valueOf("2026-10-03 12:34:56"), ResultIndicator.SUCCESS, "Checkout");
        when(testRunResultDatabaseService.listTestRuns(
                new TestRunResultDatabaseService.TestRunPage(12L, 23L, 0, 20))).thenReturn(
                        java.util.Optional.of(PagedResult.singlePage(List.of(result))));

        mockMvc.perform(get("/api/applications/12/stages/23/testruns"))
               .andExpect(
                       jsonPath("$._links.self.href").value("/api/applications/12/stages/23/testruns?page=0&size=1"));
    }

    @DisplayName("Expose test plan history and its statistics link")
    @Test
    void shouldExposeTestPlanHistory() throws Exception {
        PersistedTestRunResult result = new PersistedTestRunResult(45L, 12L, 23L, 34L,
                Timestamp.valueOf("2026-10-03 12:34:56"), ResultIndicator.PARTIAL_SUCCESS, "Checkout");
        PersistedTestRunHistory history = new PersistedTestRunHistory(12L, 23L, 34L, 3L, 1L, 1L, 1L,
                PagedResult.singlePage(List.of(result)));
        when(testRunResultDatabaseService.getTestRunHistory(
                new TestRunResultDatabaseService.TestPlanHistory(12L, 23L, 34L, 0, 20))).thenReturn(
                        java.util.Optional.of(history));
        mockMvc.perform(get("/api/applications/12/stages/23/testPlans/34/metrics/history"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.items[0].indicator").value("PARTIAL_SUCCESS"))
               .andExpect(jsonPath("$._links.statistics.href").value(
                       "/api/applications/12/stages/23/testPlans/34/statistics"));
    }

    @Test
    @DisplayName("Expose test plan statistics and its history link")
    void shouldExposeTestPlanStatistics() throws Exception {
        when(testRunResultDatabaseService.getTestRunStatistics(
                new TestRunResultDatabaseService.TestPlanStatistics(12L, 23L, 34L))).thenReturn(
                        java.util.Optional.of(new PersistedTestRunStatistics(12L, 23L, 34L, 3L, 1L, 1L, 1L)));

        mockMvc.perform(get("/api/applications/12/stages/23/testPlans/34/statistics"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.totalRuns").value(3))
               .andExpect(jsonPath("$._links.history.href").value(
                       "/api/applications/12/stages/23/testPlans/34/metrics/history?page=0&size=50"));
    }

    @Test
    @DisplayName("Expose browser result navigation through the atomic persistence composition (HTTP status)")
    void shouldExposeBrowserResultNavigationThroughTheAtomicPersistenceComposition_HTTPStatus() throws Exception {
        PersistedTestSetResult result = new PersistedTestSetResult(56L, 45L, 12L, 23L, 250, Browser.CHROME, "Checkout",
                OffsetDateTime.parse("2026-10-03T12:34:56Z"), Browser.CHROME);
        when(testSetResultQueryService.listBrowserResults(
                new TestSetResultQueryService.TestRunBrowserResults(12L, 23L, 45L, 0, 20))).thenReturn(
                        java.util.Optional.of(PagedResult.singlePage(List.of(result))));

        mockMvc.perform(get("/api/testruns/12/23/45/browsers"))
               .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Expose browser result navigation through the atomic persistence composition (items item 0 browserToRunIn)")
    void shouldExposeBrowserResultNavigationThroughTheAtomicPersistenceComposition_ItemsItem0BrowserToRunIn()
            throws Exception {
        PersistedTestSetResult result = new PersistedTestSetResult(56L, 45L, 12L, 23L, 250, Browser.CHROME, "Checkout",
                OffsetDateTime.parse("2026-10-03T12:34:56Z"), Browser.CHROME);
        when(testSetResultQueryService.listBrowserResults(
                new TestSetResultQueryService.TestRunBrowserResults(12L, 23L, 45L, 0, 20))).thenReturn(
                        java.util.Optional.of(PagedResult.singlePage(List.of(result))));

        mockMvc.perform(get("/api/testruns/12/23/45/browsers"))
               .andExpect(jsonPath("$.items[0].browserToRunIn").value("CHROME"));
    }

    @Test
    @DisplayName("Expose browser result navigation through the atomic persistence composition (items item 0 testCaseResult testedInBrowser)")
    void shouldExposeBrowserResultNavigationThroughTheAtomicPersistenceComposition_ItemsItem0TestCaseResultTestedInBrowser()
            throws Exception {
        PersistedTestSetResult result = new PersistedTestSetResult(56L, 45L, 12L, 23L, 250, Browser.CHROME, "Checkout",
                OffsetDateTime.parse("2026-10-03T12:34:56Z"), Browser.CHROME);
        when(testSetResultQueryService.listBrowserResults(
                new TestSetResultQueryService.TestRunBrowserResults(12L, 23L, 45L, 0, 20))).thenReturn(
                        java.util.Optional.of(PagedResult.singlePage(List.of(result))));

        mockMvc.perform(get("/api/testruns/12/23/45/browsers"))
               .andExpect(jsonPath("$.items[0].testCaseResult.testedInBrowser").value("CHROME"));
    }

    @Test
    @DisplayName("Expose browser result navigation through the atomic persistence composition (items item 0 links paths href)")
    void shouldExposeBrowserResultNavigationThroughTheAtomicPersistenceComposition_ItemsItem0LinksPathsHref()
            throws Exception {
        PersistedTestSetResult result = new PersistedTestSetResult(56L, 45L, 12L, 23L, 250, Browser.CHROME, "Checkout",
                OffsetDateTime.parse("2026-10-03T12:34:56Z"), Browser.CHROME);
        when(testSetResultQueryService.listBrowserResults(
                new TestSetResultQueryService.TestRunBrowserResults(12L, 23L, 45L, 0, 20))).thenReturn(
                        java.util.Optional.of(PagedResult.singlePage(List.of(result))));

        mockMvc.perform(get("/api/testruns/12/23/45/browsers"))
               .andExpect(jsonPath("$.items[0]._links.paths.href").value(
                       "/api/testruns/12/23/45/browsers/56/paths?page=0&size=20"));
    }

    @Test
    @DisplayName("Expose browser result navigation through the atomic persistence composition (links testRun href)")
    void shouldExposeBrowserResultNavigationThroughTheAtomicPersistenceComposition_LinksTestRunHref() throws Exception {
        PersistedTestSetResult result = new PersistedTestSetResult(56L, 45L, 12L, 23L, 250, Browser.CHROME, "Checkout",
                OffsetDateTime.parse("2026-10-03T12:34:56Z"), Browser.CHROME);
        when(testSetResultQueryService.listBrowserResults(
                new TestSetResultQueryService.TestRunBrowserResults(12L, 23L, 45L, 0, 20))).thenReturn(
                        java.util.Optional.of(PagedResult.singlePage(List.of(result))));

        mockMvc.perform(get("/api/testruns/12/23/45/browsers"))
               .andExpect(jsonPath("$._links.testRun.href").value("/api/testruns/12/23/45"));
    }

    @Test
    @DisplayName("Reject a path outside its browser result hierarchy with a not-found status")
    void shouldRejectAPathOutsideItsBrowserResultHierarchyByHttpStatus() throws Exception {
        when(testSetResultQueryService.getTestSetResult(56L)).thenReturn(
                java.util.Optional.of(new PersistedTestSetResult(56L, 45L, 12L, 23L, 250, Browser.CHROME, "Checkout",
                        PersistedTestSetResult.NO_TEST_CASE_TIMESTAMP, Browser.CHROME)));
        when(testPathResultQueryService.getPathResult(78L)).thenReturn(
                java.util.Optional.of(new PersistedTestPathResult(78L, 57L, "Alternative path")));

        mockMvc.perform(get("/api/testruns/12/23/45/browsers/56/paths/78"))
               .andExpect(status().isNotFound())
               .andExpect(content().contentType("application/problem+json"));
    }

    @Test
    @DisplayName("Describe a missing path as a problem without violations")
    void shouldRejectAPathOutsideItsBrowserResultHierarchyByProblemDetails() throws Exception {
        when(testSetResultQueryService.getTestSetResult(56L)).thenReturn(
                java.util.Optional.of(new PersistedTestSetResult(56L, 45L, 12L, 23L, 250, Browser.CHROME, "Checkout",
                        PersistedTestSetResult.NO_TEST_CASE_TIMESTAMP, Browser.CHROME)));
        when(testPathResultQueryService.getPathResult(78L)).thenReturn(
                java.util.Optional.of(new PersistedTestPathResult(78L, 57L, "Alternative path")));

        mockMvc.perform(get("/api/testruns/12/23/45/browsers/56/paths/78"))
               .andExpect(jsonPath("$.category").value("NOT_FOUND"))
               .andExpect(jsonPath("$.violations").doesNotExist());
    }

    @DisplayName("Should expose path navigation when the hierarchy is valid")
    @Test
    void shouldExposePathNavigationWhenTheHierarchyIsValid() throws Exception {
        when(testSetResultQueryService.getTestSetResult(56L)).thenReturn(
                java.util.Optional.of(new PersistedTestSetResult(56L, 45L, 12L, 23L, 250, Browser.CHROME, "Checkout",
                        PersistedTestSetResult.NO_TEST_CASE_TIMESTAMP, Browser.CHROME)));
        when(testPathResultQueryService.listPathResults(
                new TestPathResultQueryService.TestSetPathPage(56L, 0, 20))).thenReturn(
                        java.util.Optional.of(
                                PagedResult.singlePage(List.of(new PersistedTestPathResult(78L, 56L, "Happy path")))));

        mockMvc.perform(get("/api/testruns/12/23/45/browsers/56/paths"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.items[0]._links.actionResults.href").value(
                       "/api/testruns/12/23/45/browsers/56/paths/78/actions/chain"))
               .andExpect(jsonPath("$.items[0]._links.downloadedFiles.href").value(
                       "/api/testruns/12/23/45/browsers/56/paths/78/artifacts?page=0&size=20"));
    }

    @Test
    @DisplayName("Return the action result for a verified path")
    void shouldExposeActionResultChainAndOptionalScreenshotNavigationByActionResult() throws Exception {
        when(testSetResultQueryService.getTestSetResult(56L)).thenReturn(
                java.util.Optional.of(new PersistedTestSetResult(56L, 45L, 12L, 23L, 250, Browser.CHROME, "Checkout",
                        PersistedTestSetResult.NO_TEST_CASE_TIMESTAMP, Browser.CHROME)));
        when(testPathResultQueryService.getPathResult(78L)).thenReturn(
                java.util.Optional.of(new PersistedTestPathResult(78L, 56L, "Happy path")));
        PersistedActionResult actionResult = new PersistedActionResult(91L, 78L, 44L, "Submit", "Saved",
                ActionResultType.SUCCESS, null);
        when(actionResultQueryService.listActionResultChain(78L)).thenReturn(
                java.util.Optional.of(List.of(actionResult)));
        when(actionResultScreenshotQueryService.findActionResultIdsInPath(78L)).thenReturn(java.util.Set.of(91L));

        mockMvc.perform(get("/api/testruns/12/23/45/browsers/56/paths/78/actions/chain"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.items[0].resultType").value("SUCCESS"));
    }

    @Test
    @DisplayName("Expose screenshot and path navigation for a verified action result")
    void shouldExposeActionResultChainAndOptionalScreenshotNavigationByNavigationLinks() throws Exception {
        when(testSetResultQueryService.getTestSetResult(56L)).thenReturn(
                java.util.Optional.of(new PersistedTestSetResult(56L, 45L, 12L, 23L, 250, Browser.CHROME, "Checkout",
                        PersistedTestSetResult.NO_TEST_CASE_TIMESTAMP, Browser.CHROME)));
        when(testPathResultQueryService.getPathResult(78L)).thenReturn(
                java.util.Optional.of(new PersistedTestPathResult(78L, 56L, "Happy path")));
        PersistedActionResult actionResult = new PersistedActionResult(91L, 78L, 44L, "Submit", "Saved",
                ActionResultType.SUCCESS, null);
        when(actionResultQueryService.listActionResultChain(78L)).thenReturn(
                java.util.Optional.of(List.of(actionResult)));
        when(actionResultScreenshotQueryService.findActionResultIdsInPath(78L)).thenReturn(java.util.Set.of(91L));

        mockMvc.perform(get("/api/testruns/12/23/45/browsers/56/paths/78/actions/chain"))
               .andExpect(jsonPath("$.items[0]._links.screenshot.href").value(
                       "/api/testruns/12/23/45/browsers/56/paths/78/actions/chain/screenshots/91"))
               .andExpect(jsonPath("$._links.pathResult.href").value("/api/testruns/12/23/45/browsers/56/paths/78"));
    }

    @DisplayName("List artifacts within the verified path hierarchy")
    @Test
    void shouldListArtifactsWithinTheirVerifiedPathHierarchy() throws Exception {
        when(testSetResultQueryService.getTestSetResult(56L)).thenReturn(
                java.util.Optional.of(new PersistedTestSetResult(56L, 45L, 12L, 23L, 250, Browser.CHROME, "Checkout",
                        PersistedTestSetResult.NO_TEST_CASE_TIMESTAMP, Browser.CHROME)));
        when(testPathResultQueryService.getPathResult(78L)).thenReturn(
                java.util.Optional.of(new PersistedTestPathResult(78L, 56L, "Happy path")));
        PersistedArtifact artifact = new PersistedArtifact(92L, 91L, ArtifactType.FILE, "report.csv", "text/csv", 3L,
                "test-key");
        when(artifactQueryService.listArtifacts(new ArtifactQueryService.PathArtifactPage(78L, 0, 20))).thenReturn(
                PagedResult.singlePage(List.of(artifact)));
        mockMvc.perform(get("/api/testruns/12/23/45/browsers/56/paths/78/artifacts"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.items[0].type").value("OTHER"))
               .andExpect(jsonPath("$.items[0]._links.self.href").value(
                       "/api/testruns/12/23/45/browsers/56/paths/78/artifacts/92"));
    }

    @Test
    @DisplayName("Serve an artifact within the verified path hierarchy")
    void shouldServeArtifactWithinItsVerifiedPathHierarchy() throws Exception {
        when(testSetResultQueryService.getTestSetResult(56L)).thenReturn(
                java.util.Optional.of(new PersistedTestSetResult(56L, 45L, 12L, 23L, 250, Browser.CHROME, "Checkout",
                        PersistedTestSetResult.NO_TEST_CASE_TIMESTAMP, Browser.CHROME)));
        when(testPathResultQueryService.getPathResult(78L)).thenReturn(
                java.util.Optional.of(new PersistedTestPathResult(78L, 56L, "Happy path")));
        when(artifactQueryService.findArtifactInPath(new ArtifactQueryService.PathArtifact(78L, 92L))).thenReturn(
                java.util.Optional.of(new PersistedArtifactFile(92L, "report.csv", "text/csv", new byte[]{1, 2, 3})));

        mockMvc.perform(get("/api/testruns/12/23/45/browsers/56/paths/78/artifacts/92"))
               .andExpect(status().isOk())
               .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                                                                                           .contentType("text/csv"))
               .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                                                                                           .bytes(new byte[]{1, 2, 3}));
    }

    @Test
    @DisplayName("Stream a PDF for a persisted test run")
    void shouldStreamPdfForAPersistedTestRun() throws Exception {
        PersistedTestRunResult testRun = new PersistedTestRunResult(45L, 12L, 23L, 34L,
                Timestamp.valueOf("2026-10-03 12:34:56"), ResultIndicator.SUCCESS, "Checkout");
        when(testRunResultDatabaseService.getTestRunResult(
                new TestRunResultDatabaseService.TestRunResultDetails(12L, 23L, 45L))).thenReturn(
                        java.util.Optional.of(testRun));
        when(testSetResultQueryService.listBrowserResults(
                new TestSetResultQueryService.TestRunBrowserResults(12L, 23L, 45L, 0, 100))).thenReturn(
                        java.util.Optional.of(PagedResult.singlePage(List.of())));

        byte[] report = "adapter-provided-report".getBytes(StandardCharsets.UTF_8);
        doAnswer(invocation -> {
            PrintService.TestRunPdf request = invocation.getArgument(0);
            request.outputStream()
                   .write(report);
            return null;
        }).when(printer)
          .renderTestRunPdf(any());

        byte[] content = mockMvc.perform(get("/api/testruns/12/23/45/print"))
                                .andExpect(status().isOk())
                                .andExpect(content().contentType("application/pdf"))
                                .andReturn()
                                .getResponse()
                                .getContentAsByteArray();

        assertThat(content).isEqualTo(report);
    }

    @Test
    @DisplayName("Pass the persisted test run identity to the PDF printer")
    void shouldPassPersistedTestRunIdentityToThePdfPrinter() throws Exception {
        PersistedTestRunResult testRun = new PersistedTestRunResult(45L, 12L, 23L, 34L,
                Timestamp.valueOf("2026-10-03 12:34:56"), ResultIndicator.SUCCESS, "Checkout");
        when(testRunResultDatabaseService.getTestRunResult(
                new TestRunResultDatabaseService.TestRunResultDetails(12L, 23L, 45L))).thenReturn(
                        java.util.Optional.of(testRun));
        when(testSetResultQueryService.listBrowserResults(
                new TestSetResultQueryService.TestRunBrowserResults(12L, 23L, 45L, 0, 100))).thenReturn(
                        java.util.Optional.of(PagedResult.singlePage(List.of())));

        mockMvc.perform(get("/api/testruns/12/23/45/print"))
               .andExpect(status().isOk());

        ArgumentCaptor<PrintService.TestRunPdf> request = ArgumentCaptor.forClass(PrintService.TestRunPdf.class);
        verify(printer).renderTestRunPdf(request.capture());
        assertThat(request.getValue()
                          .testRunPrintContext()
                          .id()).isEqualTo(45L);
    }

    @DisplayName("Should return the contract validation error for an invalid test plan definition")
    @Test
    void shouldReturnTheContractValidationErrorForAnInvalidTestPlanDefinition() throws Exception {
        mockMvc.perform(put("/api/applications/12/stages/23/testPlans").contentType("application/json")
                                                                       .content("{\"label\":\" \",\"testSteps\":[]}"))
               .andExpect(status().isBadRequest())
               .andExpect(jsonPath("$.violations[0].code").value("TEST_PLAN_LABEL_EMPTY"))
               .andExpect(jsonPath("$.violations[1].code").value("TEST_PLAN_TEST_STEPS_EMPTY"));
    }

    @Test
    @DisplayName("Create a test plan with the expected HTTP status")
    void shouldCreateTestPlanWithExpectedHttpStatus() throws Exception {
        when(testPlanDatabaseService.storeTestPlan(any(TestPlanDefinition.class))).thenReturn(
                new PersistedTestPlan(34L, 12L, 23L, "Checkout", false));
        when(testPlanDatabaseService.hasActions(34L)).thenReturn(true);

        mockMvc.perform(put("/api/applications/12/stages/23/testPlans").contentType("application/json")
                                                                       .content(
                                                                               """
                                                                                       { "label": "Checkout", "testSteps": [
                                                                                         { "referenceID": 1, "nextActions": [], "position": { "xCoordinate": 10, "yCoordinate": 20 },
                                                                                           "details": { "detailsType": "SWITCH_WEBSITE", "valueComputation": { "computation": "FIXED", "value": "https://trails.example/checkout" } }
                                                                                         }
                                                                                       ] }
                                                                                       """))
               .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Create a test plan with the expected ID")
    void shouldCreateTestPlanWithExpectedId() throws Exception {
        when(testPlanDatabaseService.storeTestPlan(any(TestPlanDefinition.class))).thenReturn(
                new PersistedTestPlan(34L, 12L, 23L, "Checkout", false));
        when(testPlanDatabaseService.hasActions(34L)).thenReturn(true);

        mockMvc.perform(put("/api/applications/12/stages/23/testPlans").contentType("application/json")
                                                                       .content(
                                                                               """
                                                                                       { "label": "Checkout", "testSteps": [
                                                                                         { "referenceID": 1, "nextActions": [], "position": { "xCoordinate": 10, "yCoordinate": 20 },
                                                                                           "details": { "detailsType": "SWITCH_WEBSITE", "valueComputation": { "computation": "FIXED", "value": "https://trails.example/checkout" } }
                                                                                         }
                                                                                       ] }
                                                                                       """))
               .andExpect(jsonPath("$.id").value(34));
    }

    @Test
    @DisplayName("Create a test plan with the expected steps link")
    void shouldCreateTestPlanWithExpectedStepsLink() throws Exception {
        when(testPlanDatabaseService.storeTestPlan(any(TestPlanDefinition.class))).thenReturn(
                new PersistedTestPlan(34L, 12L, 23L, "Checkout", false));
        when(testPlanDatabaseService.hasActions(34L)).thenReturn(true);

        mockMvc.perform(put("/api/applications/12/stages/23/testPlans").contentType("application/json")
                                                                       .content(
                                                                               """
                                                                                       { "label": "Checkout", "testSteps": [
                                                                                         { "referenceID": 1, "nextActions": [], "position": { "xCoordinate": 10, "yCoordinate": 20 },
                                                                                           "details": { "detailsType": "SWITCH_WEBSITE", "valueComputation": { "computation": "FIXED", "value": "https://trails.example/checkout" } }
                                                                                         }
                                                                                       ] }
                                                                                       """))
               .andExpect(jsonPath("$._links.steps.method").value("GET"));
    }

    @Test
    @DisplayName("Create a test plan with the expected execute link")
    void shouldCreateTestPlanWithExpectedExecuteLink() throws Exception {
        when(testPlanDatabaseService.storeTestPlan(any(TestPlanDefinition.class))).thenReturn(
                new PersistedTestPlan(34L, 12L, 23L, "Checkout", false));
        when(testPlanDatabaseService.hasActions(34L)).thenReturn(true);

        mockMvc.perform(put("/api/applications/12/stages/23/testPlans").contentType("application/json")
                                                                       .content(
                                                                               """
                                                                                       { "label": "Checkout", "testSteps": [
                                                                                         { "referenceID": 1, "nextActions": [], "position": { "xCoordinate": 10, "yCoordinate": 20 },
                                                                                           "details": { "detailsType": "SWITCH_WEBSITE", "valueComputation": { "computation": "FIXED", "value": "https://trails.example/checkout" } }
                                                                                         }
                                                                                       ] }
                                                                                       """))
               .andExpect(jsonPath("$._links.execute.method").value("POST"));
    }

    @Test
    @DisplayName("Store the test plan with the expected application ID")
    void shouldStoreTestPlanWithExpectedApplicationId() throws Exception {
        when(testPlanDatabaseService.storeTestPlan(any(TestPlanDefinition.class))).thenReturn(
                new PersistedTestPlan(34L, 12L, 23L, "Checkout", false));
        when(testPlanDatabaseService.hasActions(34L)).thenReturn(true);

        mockMvc.perform(put("/api/applications/12/stages/23/testPlans").contentType("application/json")
                                                                       .content(
                                                                               """
                                                                                       { "label": "Checkout", "testSteps": [
                                                                                         { "referenceID": 1, "nextActions": [], "position": { "xCoordinate": 10, "yCoordinate": 20 },
                                                                                           "details": { "detailsType": "SWITCH_WEBSITE", "valueComputation": { "computation": "FIXED", "value": "https://trails.example/checkout" } }
                                                                                         }
                                                                                       ] }
                                                                                       """));

        ArgumentCaptor<TestPlanDefinition> definition = ArgumentCaptor.forClass(TestPlanDefinition.class);
        verify(testPlanDatabaseService).storeTestPlan(definition.capture());
        TestPlanDefinition stored = definition.getValue();
        assertThat(stored.applicationID()).isEqualTo(12L);
    }

    @Test
    @DisplayName("Store the test plan with the expected stage ID")
    void shouldStoreTestPlanWithExpectedStageId() throws Exception {
        when(testPlanDatabaseService.storeTestPlan(any(TestPlanDefinition.class))).thenReturn(
                new PersistedTestPlan(34L, 12L, 23L, "Checkout", false));
        when(testPlanDatabaseService.hasActions(34L)).thenReturn(true);

        mockMvc.perform(put("/api/applications/12/stages/23/testPlans").contentType("application/json")
                                                                       .content(
                                                                               """
                                                                                       { "label": "Checkout", "testSteps": [
                                                                                         { "referenceID": 1, "nextActions": [], "position": { "xCoordinate": 10, "yCoordinate": 20 },
                                                                                           "details": { "detailsType": "SWITCH_WEBSITE", "valueComputation": { "computation": "FIXED", "value": "https://trails.example/checkout" } }
                                                                                         }
                                                                                       ] }
                                                                                       """));

        ArgumentCaptor<TestPlanDefinition> definition = ArgumentCaptor.forClass(TestPlanDefinition.class);
        verify(testPlanDatabaseService).storeTestPlan(definition.capture());
        TestPlanDefinition stored = definition.getValue();
        assertThat(stored.stageID()).isEqualTo(23L);
    }

    @Test
    @DisplayName("Store the test plan with the expected label")
    void shouldStoreTestPlanWithExpectedLabel() throws Exception {
        when(testPlanDatabaseService.storeTestPlan(any(TestPlanDefinition.class))).thenReturn(
                new PersistedTestPlan(34L, 12L, 23L, "Checkout", false));
        when(testPlanDatabaseService.hasActions(34L)).thenReturn(true);

        mockMvc.perform(put("/api/applications/12/stages/23/testPlans").contentType("application/json")
                                                                       .content(
                                                                               """
                                                                                       { "label": "Checkout", "testSteps": [
                                                                                         { "referenceID": 1, "nextActions": [], "position": { "xCoordinate": 10, "yCoordinate": 20 },
                                                                                           "details": { "detailsType": "SWITCH_WEBSITE", "valueComputation": { "computation": "FIXED", "value": "https://trails.example/checkout" } }
                                                                                         }
                                                                                       ] }
                                                                                       """));

        ArgumentCaptor<TestPlanDefinition> definition = ArgumentCaptor.forClass(TestPlanDefinition.class);
        verify(testPlanDatabaseService).storeTestPlan(definition.capture());
        TestPlanDefinition stored = definition.getValue();
        assertThat(stored.label()).isEqualTo("Checkout");
    }

    @Test
    @DisplayName("Store the test plan with the expected action count")
    void shouldStoreTestPlanWithExpectedActionCount() throws Exception {
        when(testPlanDatabaseService.storeTestPlan(any(TestPlanDefinition.class))).thenReturn(
                new PersistedTestPlan(34L, 12L, 23L, "Checkout", false));
        when(testPlanDatabaseService.hasActions(34L)).thenReturn(true);

        mockMvc.perform(put("/api/applications/12/stages/23/testPlans").contentType("application/json")
                                                                       .content(
                                                                               """
                                                                                       { "label": "Checkout", "testSteps": [
                                                                                         { "referenceID": 1, "nextActions": [], "position": { "xCoordinate": 10, "yCoordinate": 20 },
                                                                                           "details": { "detailsType": "SWITCH_WEBSITE", "valueComputation": { "computation": "FIXED", "value": "https://trails.example/checkout" } }
                                                                                         }
                                                                                       ] }
                                                                                       """));

        ArgumentCaptor<TestPlanDefinition> definition = ArgumentCaptor.forClass(TestPlanDefinition.class);
        verify(testPlanDatabaseService).storeTestPlan(definition.capture());
        TestPlanDefinition stored = definition.getValue();
        assertThat(stored.actions()).hasSize(1);
    }

    @Test
    @DisplayName("Store the test plan with the expected action type")
    void shouldStoreTestPlanWithExpectedActionType() throws Exception {
        when(testPlanDatabaseService.storeTestPlan(any(TestPlanDefinition.class))).thenReturn(
                new PersistedTestPlan(34L, 12L, 23L, "Checkout", false));
        when(testPlanDatabaseService.hasActions(34L)).thenReturn(true);

        mockMvc.perform(put("/api/applications/12/stages/23/testPlans").contentType("application/json")
                                                                       .content(
                                                                               """
                                                                                       { "label": "Checkout", "testSteps": [
                                                                                         { "referenceID": 1, "nextActions": [], "position": { "xCoordinate": 10, "yCoordinate": 20 },
                                                                                           "details": { "detailsType": "SWITCH_WEBSITE", "valueComputation": { "computation": "FIXED", "value": "https://trails.example/checkout" } }
                                                                                         }
                                                                                       ] }
                                                                                       """));

        ArgumentCaptor<TestPlanDefinition> definition = ArgumentCaptor.forClass(TestPlanDefinition.class);
        verify(testPlanDatabaseService).storeTestPlan(definition.capture());
        TestPlanDefinition stored = definition.getValue();
        Action action = stored.actions()
                              .getFirst();
        assertThat(action).isInstanceOf(SwitchWebsiteAction.class);
    }

    @Test
    @DisplayName("Store the test plan with the expected action ID")
    void shouldStoreTestPlanWithExpectedActionId() throws Exception {
        when(testPlanDatabaseService.storeTestPlan(any(TestPlanDefinition.class))).thenReturn(
                new PersistedTestPlan(34L, 12L, 23L, "Checkout", false));
        when(testPlanDatabaseService.hasActions(34L)).thenReturn(true);

        mockMvc.perform(put("/api/applications/12/stages/23/testPlans").contentType("application/json")
                                                                       .content(
                                                                               """
                                                                                       { "label": "Checkout", "testSteps": [
                                                                                         { "referenceID": 1, "nextActions": [], "position": { "xCoordinate": 10, "yCoordinate": 20 },
                                                                                           "details": { "detailsType": "SWITCH_WEBSITE", "valueComputation": { "computation": "FIXED", "value": "https://trails.example/checkout" } }
                                                                                         }
                                                                                       ] }
                                                                                       """));

        ArgumentCaptor<TestPlanDefinition> definition = ArgumentCaptor.forClass(TestPlanDefinition.class);
        verify(testPlanDatabaseService).storeTestPlan(definition.capture());
        TestPlanDefinition stored = definition.getValue();
        Action action = stored.actions()
                              .getFirst();
        assertThat(action.getActionID()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Store the test plan with the expected next actions")
    void shouldStoreTestPlanWithExpectedNextActions() throws Exception {
        when(testPlanDatabaseService.storeTestPlan(any(TestPlanDefinition.class))).thenReturn(
                new PersistedTestPlan(34L, 12L, 23L, "Checkout", false));
        when(testPlanDatabaseService.hasActions(34L)).thenReturn(true);

        mockMvc.perform(put("/api/applications/12/stages/23/testPlans").contentType("application/json")
                                                                       .content(
                                                                               """
                                                                                       { "label": "Checkout", "testSteps": [
                                                                                         { "referenceID": 1, "nextActions": [], "position": { "xCoordinate": 10, "yCoordinate": 20 },
                                                                                           "details": { "detailsType": "SWITCH_WEBSITE", "valueComputation": { "computation": "FIXED", "value": "https://trails.example/checkout" } }
                                                                                         }
                                                                                       ] }
                                                                                       """));

        ArgumentCaptor<TestPlanDefinition> definition = ArgumentCaptor.forClass(TestPlanDefinition.class);
        verify(testPlanDatabaseService).storeTestPlan(definition.capture());
        TestPlanDefinition stored = definition.getValue();
        Action action = stored.actions()
                              .getFirst();
        assertThat(action.getNextActions()).isEmpty();
    }

    @Test
    @DisplayName("Store the test plan with the expected action position")
    void shouldStoreTestPlanWithExpectedActionPosition() throws Exception {
        when(testPlanDatabaseService.storeTestPlan(any(TestPlanDefinition.class))).thenReturn(
                new PersistedTestPlan(34L, 12L, 23L, "Checkout", false));
        when(testPlanDatabaseService.hasActions(34L)).thenReturn(true);

        mockMvc.perform(put("/api/applications/12/stages/23/testPlans").contentType("application/json")
                                                                       .content(
                                                                               """
                                                                                       { "label": "Checkout", "testSteps": [
                                                                                         { "referenceID": 1, "nextActions": [], "position": { "xCoordinate": 10, "yCoordinate": 20 },
                                                                                           "details": { "detailsType": "SWITCH_WEBSITE", "valueComputation": { "computation": "FIXED", "value": "https://trails.example/checkout" } }
                                                                                         }
                                                                                       ] }
                                                                                       """));

        ArgumentCaptor<TestPlanDefinition> definition = ArgumentCaptor.forClass(TestPlanDefinition.class);
        verify(testPlanDatabaseService).storeTestPlan(definition.capture());
        TestPlanDefinition stored = definition.getValue();
        Action action = stored.actions()
                              .getFirst();
        assertThat(action.getPosition()).isEqualTo(new Position(BigDecimal.TEN, BigDecimal.valueOf(20)));
    }

    @Test
    @DisplayName("Store the test plan with the expected value computation")
    void shouldStoreTestPlanWithExpectedValueComputation() throws Exception {
        when(testPlanDatabaseService.storeTestPlan(any(TestPlanDefinition.class))).thenReturn(
                new PersistedTestPlan(34L, 12L, 23L, "Checkout", false));
        when(testPlanDatabaseService.hasActions(34L)).thenReturn(true);

        mockMvc.perform(put("/api/applications/12/stages/23/testPlans").contentType("application/json")
                                                                       .content(
                                                                               """
                                                                                       { "label": "Checkout", "testSteps": [
                                                                                         { "referenceID": 1, "nextActions": [], "position": { "xCoordinate": 10, "yCoordinate": 20 },
                                                                                           "details": { "detailsType": "SWITCH_WEBSITE", "valueComputation": { "computation": "FIXED", "value": "https://trails.example/checkout" } }
                                                                                         }
                                                                                       ] }
                                                                                       """));

        ArgumentCaptor<TestPlanDefinition> definition = ArgumentCaptor.forClass(TestPlanDefinition.class);
        verify(testPlanDatabaseService).storeTestPlan(definition.capture());
        TestPlanDefinition stored = definition.getValue();
        Action action = stored.actions()
                              .getFirst();
        assertThat(((SwitchWebsiteAction) action).getComputationInstruction()).isEqualTo(
                new FixedValueInstruction("https://trails.example/checkout"));
    }

    @DisplayName("Should return the contract validation error for an invalid application request")
    @Test
    void shouldReturnTheContractValidationErrorForAnInvalidApplicationRequest() throws Exception {
        mockMvc.perform(put("/api/applications").contentType("application/json")
                                                .content("{\"label\":\" \"}"))
               .andExpect(status().isBadRequest())
               .andExpect(jsonPath("$.violations[0].code").value("APPLICATION_LABEL_EMPTY"))
               .andExpect(jsonPath("$.violations[0].path").value("/label"));
    }

    @Test
    @DisplayName("List stages without an authentication adapter")
    void shouldListStagesWithoutAuthenticationAdapter() throws Exception {
        when(stageDatabaseService.getStages(new StageDatabaseService.StagePage(12L, 0, 20, false))).thenReturn(
                PagedResult.singlePage(List.of(new PersistedStage(23L, 12L, "Production", "https://trails.example"))));
        when(elementDatabaseService.findStageIdsWithElements(
                new ElementDatabaseService.CandidateStages(12L, List.of(23L)))).thenReturn(Set.of(23L));

        mockMvc.perform(get("/api/applications/12/stages"))
               .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Return the stage ID without an authentication adapter")
    void shouldReturnStageIdWithoutAuthenticationAdapter() throws Exception {
        when(stageDatabaseService.getStages(new StageDatabaseService.StagePage(12L, 0, 20, false))).thenReturn(
                PagedResult.singlePage(List.of(new PersistedStage(23L, 12L, "Production", "https://trails.example"))));
        when(elementDatabaseService.findStageIdsWithElements(
                new ElementDatabaseService.CandidateStages(12L, List.of(23L)))).thenReturn(Set.of(23L));

        mockMvc.perform(get("/api/applications/12/stages"))
               .andExpect(jsonPath("$.items[0].id").value(23));
    }

    @Test
    @DisplayName("Expose stage elements without an authentication adapter")
    void shouldExposeStageElementsWithoutAuthenticationAdapter() throws Exception {
        when(stageDatabaseService.getStages(new StageDatabaseService.StagePage(12L, 0, 20, false))).thenReturn(
                PagedResult.singlePage(List.of(new PersistedStage(23L, 12L, "Production", "https://trails.example"))));
        when(elementDatabaseService.findStageIdsWithElements(
                new ElementDatabaseService.CandidateStages(12L, List.of(23L)))).thenReturn(Set.of(23L));

        mockMvc.perform(get("/api/applications/12/stages"))
               .andExpect(jsonPath("$.items[0]._links.elements.method").value("GET"));
    }

    @Test
    @DisplayName("Expose stage creation without an authentication adapter")
    void shouldExposeStageCreationWithoutAuthenticationAdapter() throws Exception {
        when(stageDatabaseService.getStages(new StageDatabaseService.StagePage(12L, 0, 20, false))).thenReturn(
                PagedResult.singlePage(List.of(new PersistedStage(23L, 12L, "Production", "https://trails.example"))));
        when(elementDatabaseService.findStageIdsWithElements(
                new ElementDatabaseService.CandidateStages(12L, List.of(23L)))).thenReturn(Set.of(23L));

        mockMvc.perform(get("/api/applications/12/stages"))
               .andExpect(jsonPath("$._links.create.method").value("PUT"));
    }

    @DisplayName("Should return the contract validation error for an invalid stage request")
    @Test
    void shouldReturnTheContractValidationErrorForAnInvalidStageRequest() throws Exception {
        mockMvc.perform(put("/api/applications/12/stages").contentType("application/json")
                                                          .content("{\"label\":\" \"}"))
               .andExpect(status().isBadRequest())
               .andExpect(jsonPath("$.violations[0].code").value("STAGE_LABEL_EMPTY"))
               .andExpect(jsonPath("$.violations[1].code").value("STAGE_URL_EMPTY"));
    }

    @Test
    @DisplayName("Expose element navigation and management links without authentication adapter (HTTP status)")
    void shouldExposeElementNavigationAndManagementLinksWithoutAuthenticationAdapter_HTTPStatus() throws Exception {
        PersistedElement element = new PersistedElement(34L, "Login", LocatorType.CSS, 12L, 23L, "#login",
                ElementType.BUTTON);
        when(elementDatabaseService.getElements(
                new ElementDatabaseService.ElementPage(12L, 23L, 0, 20, false))).thenReturn(
                        PagedResult.singlePage(List.of(element)));
        when(screenshotDatabaseService.findAllIdsByElementIds(
                new ScreenshotDatabaseService.ElementScreenshotIds(List.of(34L)))).thenReturn(Map.of(34L, 56L));

        mockMvc.perform(get("/api/applications/12/stages/23/elements"))
               .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Expose element navigation and management links without authentication adapter (items item 0 type)")
    void shouldExposeElementNavigationAndManagementLinksWithoutAuthenticationAdapter_ItemsItem0Type() throws Exception {
        PersistedElement element = new PersistedElement(34L, "Login", LocatorType.CSS, 12L, 23L, "#login",
                ElementType.BUTTON);
        when(elementDatabaseService.getElements(
                new ElementDatabaseService.ElementPage(12L, 23L, 0, 20, false))).thenReturn(
                        PagedResult.singlePage(List.of(element)));
        when(screenshotDatabaseService.findAllIdsByElementIds(
                new ScreenshotDatabaseService.ElementScreenshotIds(List.of(34L)))).thenReturn(Map.of(34L, 56L));

        mockMvc.perform(get("/api/applications/12/stages/23/elements"))
               .andExpect(jsonPath("$.items[0].type").value("BUTTON"));
    }

    @Test
    @DisplayName("Expose element navigation and management links without authentication adapter (items item 0 links screenshot method)")
    void shouldExposeElementNavigationAndManagementLinksWithoutAuthenticationAdapter_ItemsItem0LinksScreenshotMethod()
            throws Exception {
        PersistedElement element = new PersistedElement(34L, "Login", LocatorType.CSS, 12L, 23L, "#login",
                ElementType.BUTTON);
        when(elementDatabaseService.getElements(
                new ElementDatabaseService.ElementPage(12L, 23L, 0, 20, false))).thenReturn(
                        PagedResult.singlePage(List.of(element)));
        when(screenshotDatabaseService.findAllIdsByElementIds(
                new ScreenshotDatabaseService.ElementScreenshotIds(List.of(34L)))).thenReturn(Map.of(34L, 56L));

        mockMvc.perform(get("/api/applications/12/stages/23/elements"))
               .andExpect(jsonPath("$.items[0]._links.screenshot.method").value("GET"));
    }

    @Test
    @DisplayName("Expose element navigation and management links without authentication adapter (items item 0 links promote templated)")
    void shouldExposeElementNavigationAndManagementLinksWithoutAuthenticationAdapter_ItemsItem0LinksPromoteTemplated()
            throws Exception {
        PersistedElement element = new PersistedElement(34L, "Login", LocatorType.CSS, 12L, 23L, "#login",
                ElementType.BUTTON);
        when(elementDatabaseService.getElements(
                new ElementDatabaseService.ElementPage(12L, 23L, 0, 20, false))).thenReturn(
                        PagedResult.singlePage(List.of(element)));
        when(screenshotDatabaseService.findAllIdsByElementIds(
                new ScreenshotDatabaseService.ElementScreenshotIds(List.of(34L)))).thenReturn(Map.of(34L, 56L));

        mockMvc.perform(get("/api/applications/12/stages/23/elements"))
               .andExpect(jsonPath("$.items[0]._links.promote.templated").value(true));
    }

    @Test
    @DisplayName("Expose element navigation and management links without authentication adapter (links create method)")
    void shouldExposeElementNavigationAndManagementLinksWithoutAuthenticationAdapter_LinksCreateMethod()
            throws Exception {
        PersistedElement element = new PersistedElement(34L, "Login", LocatorType.CSS, 12L, 23L, "#login",
                ElementType.BUTTON);
        when(elementDatabaseService.getElements(
                new ElementDatabaseService.ElementPage(12L, 23L, 0, 20, false))).thenReturn(
                        PagedResult.singlePage(List.of(element)));
        when(screenshotDatabaseService.findAllIdsByElementIds(
                new ScreenshotDatabaseService.ElementScreenshotIds(List.of(34L)))).thenReturn(Map.of(34L, 56L));

        mockMvc.perform(get("/api/applications/12/stages/23/elements"))
               .andExpect(jsonPath("$._links.create.method").value("PUT"));
    }

    @Test
    @DisplayName("Return the contract validation error for an invalid element request (HTTP status)")
    void shouldReturnTheContractValidationErrorForAnInvalidElementRequest_HTTPStatus() throws Exception {
        mockMvc.perform(put("/api/applications/12/stages/23/elements").contentType("application/json")
                                                                      .content("{\"label\":\" \"}"))
               .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Return the contract validation error for an invalid element request (violations item 0 code)")
    void shouldReturnTheContractValidationErrorForAnInvalidElementRequest_ViolationsItem0Code() throws Exception {
        mockMvc.perform(put("/api/applications/12/stages/23/elements").contentType("application/json")
                                                                      .content("{\"label\":\" \"}"))
               .andExpect(jsonPath("$.violations[0].code").value("ELEMENT_TYPE_NULL"));
    }

    @Test
    @DisplayName("Return the contract validation error for an invalid element request (violations item 1 code)")
    void shouldReturnTheContractValidationErrorForAnInvalidElementRequest_ViolationsItem1Code() throws Exception {
        mockMvc.perform(put("/api/applications/12/stages/23/elements").contentType("application/json")
                                                                      .content("{\"label\":\" \"}"))
               .andExpect(jsonPath("$.violations[1].code").value("ELEMENT_LABEL_EMPTY"));
    }

    @Test
    @DisplayName("Return the contract validation error for an invalid element request (violations item 2 code)")
    void shouldReturnTheContractValidationErrorForAnInvalidElementRequest_ViolationsItem2Code() throws Exception {
        mockMvc.perform(put("/api/applications/12/stages/23/elements").contentType("application/json")
                                                                      .content("{\"label\":\" \"}"))
               .andExpect(jsonPath("$.violations[2].code").value("ELEMENT_LOCATOR_STRING_EMPTY"));
    }

    @Test
    @DisplayName("Return the contract validation error for an invalid element request (violations item 3 code)")
    void shouldReturnTheContractValidationErrorForAnInvalidElementRequest_ViolationsItem3Code() throws Exception {
        mockMvc.perform(put("/api/applications/12/stages/23/elements").contentType("application/json")
                                                                      .content("{\"label\":\" \"}"))
               .andExpect(jsonPath("$.violations[3].code").value("ELEMENT_LOCATOR_TYPE_NULL"));
    }

    @DisplayName("Should reject unsupported element screenshot content before persistence")
    @Test
    void shouldRejectUnsupportedElementScreenshotContentBeforePersistence() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "notes.txt", "text/plain",
                "not an image".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart(HttpMethod.PUT, "/api/applications/12/stages/23/elements/34/screenshot").file(file))
               .andExpect(status().isBadRequest())
               .andExpect(jsonPath("$.violations[0].code").value("ELEMENT_SCREENSHOT_FILE_TYPE_UNSUPPORTED"));
    }

    @Test
    @DisplayName("Expose test data navigation without authentication adapter (HTTP status)")
    void shouldExposeTestDataNavigationWithoutAuthenticationAdapter_HTTPStatus() throws Exception {
        when(testDataDatabaseService.listTestData(new TestDataDatabaseService.TestDataPage(0, 20, false))).thenReturn(
                PagedResult.singlePage(
                        List.of(new TestDataSet(45L, "Credentials", Instant.parse("2026-10-03T12:00:00Z"),
                                List.of(new TestDataEntry("username", "alice")), false))));

        mockMvc.perform(get("/api/test-data"))
               .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Expose test data navigation without authentication adapter (items item 0 id)")
    void shouldExposeTestDataNavigationWithoutAuthenticationAdapter_ItemsItem0Id() throws Exception {
        when(testDataDatabaseService.listTestData(new TestDataDatabaseService.TestDataPage(0, 20, false))).thenReturn(
                PagedResult.singlePage(
                        List.of(new TestDataSet(45L, "Credentials", Instant.parse("2026-10-03T12:00:00Z"),
                                List.of(new TestDataEntry("username", "alice")), false))));

        mockMvc.perform(get("/api/test-data"))
               .andExpect(jsonPath("$.items[0].id").value(45));
    }

    @Test
    @DisplayName("Expose test data navigation without authentication adapter (items item 0 links delete method)")
    void shouldExposeTestDataNavigationWithoutAuthenticationAdapter_ItemsItem0LinksDeleteMethod() throws Exception {
        when(testDataDatabaseService.listTestData(new TestDataDatabaseService.TestDataPage(0, 20, false))).thenReturn(
                PagedResult.singlePage(
                        List.of(new TestDataSet(45L, "Credentials", Instant.parse("2026-10-03T12:00:00Z"),
                                List.of(new TestDataEntry("username", "alice")), false))));

        mockMvc.perform(get("/api/test-data"))
               .andExpect(jsonPath("$.items[0]._links.delete.method").value("DELETE"));
    }

    @Test
    @DisplayName("Expose test data navigation without authentication adapter (links create method)")
    void shouldExposeTestDataNavigationWithoutAuthenticationAdapter_LinksCreateMethod() throws Exception {
        when(testDataDatabaseService.listTestData(new TestDataDatabaseService.TestDataPage(0, 20, false))).thenReturn(
                PagedResult.singlePage(
                        List.of(new TestDataSet(45L, "Credentials", Instant.parse("2026-10-03T12:00:00Z"),
                                List.of(new TestDataEntry("username", "alice")), false))));

        mockMvc.perform(get("/api/test-data"))
               .andExpect(jsonPath("$._links.create.method").value("PUT"));
    }

    @Test
    @DisplayName("Expose test data navigation without authentication adapter (links create href)")
    void shouldExposeTestDataNavigationWithoutAuthenticationAdapter_LinksCreateHref() throws Exception {
        when(testDataDatabaseService.listTestData(new TestDataDatabaseService.TestDataPage(0, 20, false))).thenReturn(
                PagedResult.singlePage(
                        List.of(new TestDataSet(45L, "Credentials", Instant.parse("2026-10-03T12:00:00Z"),
                                List.of(new TestDataEntry("username", "alice")), false))));

        mockMvc.perform(get("/api/test-data"))
               .andExpect(jsonPath("$._links.create.href").value("/api/test-data"));
    }

    @DisplayName("Should return the contract validation error for an invalid test data request")
    @Test
    void shouldReturnTheContractValidationErrorForAnInvalidTestDataRequest() throws Exception {
        mockMvc.perform(put("/api/test-data").contentType("application/json")
                                             .content("{\"label\":\" \",\"values\":[null]}"))
               .andExpect(status().isBadRequest())
               .andExpect(jsonPath("$.violations[0].code").value("TEST_DATA_LABEL_EMPTY"))
               .andExpect(jsonPath("$.violations[1].code").value("TEST_DATA_ENTRY_NULL"));
    }

}

@SpringBootTest(classes = {TrailsSecurityTestApplication.class,
        TrailsRestBoundaryHttpTest.ErrorDispatchProbe.class}, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = "server.servlet.context-path=/wrapper")
class TrailsUnrestrictedRestBoundaryHttpTest {

    @org.springframework.beans.factory.annotation.Value("${local.server.port}")
    private int port;

    @Test
    @DisplayName("Return Protocol Problem For Api Error Dispatch — return the expected status")
    void shouldReturnProtocolProblemForApiErrorDispatchStatus() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/error-dispatch-probe"));
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.statusCode()).isEqualTo(400);
    }

    @Test
    @DisplayName("Return Protocol Problem For Api Error Dispatch — return a problem content type")
    void shouldReturnProtocolProblemForApiErrorDispatchContentType() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/error-dispatch-probe"));
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.headers()
                           .firstValue("Content-Type")).hasValueSatisfying(
                                   value -> assertThat(value).startsWith("application/problem+json"));
    }

    @Test
    @DisplayName("Return Protocol Problem For Api Error Dispatch — return the problem category")
    void shouldReturnProtocolProblemForApiErrorDispatchCategory() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/error-dispatch-probe"));
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.body()).contains("\"type\":\"about:blank\"", "\"status\":400", "\"category\":\"PROTOCOL\"");
    }

    @Test
    @DisplayName("Return Protocol Problem For Api Error Dispatch — hide internal problem details")
    void shouldReturnProtocolProblemForApiErrorDispatchRedaction() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/error-dispatch-probe"));
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.body()).doesNotContain("\"instance\"", "\"detail\"", "\"violations\"", "secret");
    }

    @Test
    @DisplayName("Return Protocol Problem For User Error Dispatch — return the expected status")
    void shouldReturnProtocolProblemForUserErrorDispatchStatus() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/user/error-dispatch-probe"));
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.statusCode()).isEqualTo(400);
    }

    @Test
    @DisplayName("Return Protocol Problem For User Error Dispatch — return a problem content type")
    void shouldReturnProtocolProblemForUserErrorDispatchContentType() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/user/error-dispatch-probe"));
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.headers()
                           .firstValue("Content-Type")).hasValueSatisfying(
                                   value -> assertThat(value).startsWith("application/problem+json"));
    }

    @Test
    @DisplayName("Return Protocol Problem For User Error Dispatch — return the problem category")
    void shouldReturnProtocolProblemForUserErrorDispatchCategory() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/user/error-dispatch-probe"));
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.body()).contains("\"type\":\"about:blank\"", "\"status\":400", "\"category\":\"PROTOCOL\"");
    }

    @Test
    @DisplayName("Return Protocol Problem For User Error Dispatch — hide internal problem details")
    void shouldReturnProtocolProblemForUserErrorDispatchRedaction() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/user/error-dispatch-probe"));
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.body()).doesNotContain("\"instance\"", "\"detail\"", "\"violations\"", "secret");
    }

    @Test
    @DisplayName("Return Not Found Problem For Missing Api Resource — return the expected status")
    void shouldReturnNotFoundProblemForMissingApiResourceStatus() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/not-present"));
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.statusCode()).isEqualTo(404);
    }

    @Test
    @DisplayName("Return Not Found Problem For Missing Api Resource — return a problem content type")
    void shouldReturnNotFoundProblemForMissingApiResourceContentType() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/not-present"));
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.headers()
                           .firstValue("Content-Type")).hasValueSatisfying(
                                   value -> assertThat(value).startsWith("application/problem+json"));
    }

    @Test
    @DisplayName("Return Not Found Problem For Missing Api Resource — return the problem category")
    void shouldReturnNotFoundProblemForMissingApiResourceCategory() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/not-present"));
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.body()).contains("\"type\":\"about:blank\"", "\"status\":404",
                "\"category\":\"NOT_FOUND\"");
    }

    @Test
    @DisplayName("Return Not Found Problem For Missing Api Resource — hide internal problem details")
    void shouldReturnNotFoundProblemForMissingApiResourceRedaction() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/not-present"));
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.body()).doesNotContain("\"instance\"", "\"detail\"", "\"violations\"", "secret");
    }

    @Test
    @DisplayName("Return Not Found Problem For Missing User Resource — return the expected status")
    void shouldReturnNotFoundProblemForMissingUserResourceStatus() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/user/not-present"));
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.statusCode()).isEqualTo(404);
    }

    @Test
    @DisplayName("Return Not Found Problem For Missing User Resource — return a problem content type")
    void shouldReturnNotFoundProblemForMissingUserResourceContentType() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/user/not-present"));
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.headers()
                           .firstValue("Content-Type")).hasValueSatisfying(
                                   value -> assertThat(value).startsWith("application/problem+json"));
    }

    @Test
    @DisplayName("Return Not Found Problem For Missing User Resource — return the problem category")
    void shouldReturnNotFoundProblemForMissingUserResourceCategory() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/user/not-present"));
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.body()).contains("\"type\":\"about:blank\"", "\"status\":404",
                "\"category\":\"NOT_FOUND\"");
    }

    @Test
    @DisplayName("Return Not Found Problem For Missing User Resource — hide internal problem details")
    void shouldReturnNotFoundProblemForMissingUserResourceRedaction() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/user/not-present"));
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.body()).doesNotContain("\"instance\"", "\"detail\"", "\"violations\"", "secret");
    }

    @Test
    @DisplayName("Keep Outside Errors Outside Rest Scope")
    void shouldKeepOutsideErrorsOutsideRestScope() throws Exception {
        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/outside/error-dispatch-probe"));
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        var response = httpResponse;
        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.body()).doesNotContain("\"category\"");
    }

    @Test
    @DisplayName("Keep Mcp Errors Outside Rest Scope")
    void shouldKeepMcpErrorsOutsideRestScope() throws Exception {
        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/mcp/not-present"));
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        var response = httpResponse;
        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.body()).doesNotContain("\"category\"");
    }

    @Test
    @DisplayName("Keep Api Available After Error Dispatch")
    void shouldKeepApiAvailableAfterErrorDispatch() throws Exception {
        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/error-dispatch-probe"));
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());

        java.net.http.HttpRequest.Builder capabilitiesRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/capabilities"));
        capabilitiesRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> capabilitiesResponse = java.net.http.HttpClient.newHttpClient()
                                                                                          .send(capabilitiesRequest.build(),
                                                                                                  java.net.http.HttpResponse.BodyHandlers.ofString());
        assertThat(capabilitiesResponse.statusCode()).isEqualTo(200);
    }

    @DisplayName("Preserve the Allow header without authentication — return the expected status")
    @Test
    void shouldPreserveAllowHeaderWithoutAuthenticationStatus() throws Exception {
        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/capabilities"));
        httpRequest.method("POST", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> method = httpResponse;
        assertThat(method.statusCode()).isEqualTo(405);
    }

    @DisplayName("Preserve the Allow header without authentication — return a problem content type")
    @Test
    void shouldPreserveAllowHeaderWithoutAuthenticationContentType() throws Exception {
        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/capabilities"));
        httpRequest.method("POST", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> method = httpResponse;
        assertThat(method.headers()
                         .firstValue("Content-Type")).hasValueSatisfying(
                                 value -> assertThat(value).startsWith("application/problem+json"));
    }

    @DisplayName("Preserve the Allow header without authentication — return the problem category")
    @Test
    void shouldPreserveAllowHeaderWithoutAuthenticationCategory() throws Exception {
        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/capabilities"));
        httpRequest.method("POST", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> method = httpResponse;
        assertThat(method.body()).contains("\"type\":\"about:blank\"", "\"status\":405", "\"category\":\"PROTOCOL\"");
    }

    @DisplayName("Preserve the Allow header without authentication — hide internal problem details")
    @Test
    void shouldPreserveAllowHeaderWithoutAuthenticationRedaction() throws Exception {
        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/capabilities"));
        httpRequest.method("POST", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> method = httpResponse;
        assertThat(method.body()).doesNotContain("\"instance\"", "\"detail\"", "\"violations\"", "secret");
    }

    @Test
    @DisplayName("Classify unsupported media without authentication as protocol — return the expected status")
    void shouldClassifyUnsupportedMediaWithoutAuthenticationStatus() throws Exception {
        java.net.http.HttpResponse<String> media = java.net.http.HttpClient.newHttpClient()
                                                                           .send(java.net.http.HttpRequest.newBuilder(
                                                                                   java.net.URI.create(
                                                                                           "http://localhost:" + port
                                                                                                   + "/wrapper"
                                                                                                   + "/api/applications"))
                                                                                                          .header("Content-Type",
                                                                                                                  "text/plain")
                                                                                                          .PUT(java.net.http.HttpRequest.BodyPublishers.ofString(
                                                                                                                  "not json"))
                                                                                                          .build(),
                                                                                   java.net.http.HttpResponse.BodyHandlers.ofString());
        assertThat(media.statusCode()).isEqualTo(415);
    }

    @Test
    @DisplayName("Classify unsupported media without authentication as protocol — return a problem content type")
    void shouldClassifyUnsupportedMediaWithoutAuthenticationContentType() throws Exception {
        java.net.http.HttpResponse<String> media = java.net.http.HttpClient.newHttpClient()
                                                                           .send(java.net.http.HttpRequest.newBuilder(
                                                                                   java.net.URI.create(
                                                                                           "http://localhost:" + port
                                                                                                   + "/wrapper"
                                                                                                   + "/api/applications"))
                                                                                                          .header("Content-Type",
                                                                                                                  "text/plain")
                                                                                                          .PUT(java.net.http.HttpRequest.BodyPublishers.ofString(
                                                                                                                  "not json"))
                                                                                                          .build(),
                                                                                   java.net.http.HttpResponse.BodyHandlers.ofString());
        assertThat(media.headers()
                        .firstValue("Content-Type")).hasValueSatisfying(
                                value -> assertThat(value).startsWith("application/problem+json"));
    }

    @Test
    @DisplayName("Classify unsupported media without authentication as protocol — return the problem category")
    void shouldClassifyUnsupportedMediaWithoutAuthenticationCategory() throws Exception {
        java.net.http.HttpResponse<String> media = java.net.http.HttpClient.newHttpClient()
                                                                           .send(java.net.http.HttpRequest.newBuilder(
                                                                                   java.net.URI.create(
                                                                                           "http://localhost:" + port
                                                                                                   + "/wrapper"
                                                                                                   + "/api/applications"))
                                                                                                          .header("Content-Type",
                                                                                                                  "text/plain")
                                                                                                          .PUT(java.net.http.HttpRequest.BodyPublishers.ofString(
                                                                                                                  "not json"))
                                                                                                          .build(),
                                                                                   java.net.http.HttpResponse.BodyHandlers.ofString());
        assertThat(media.body()).contains("\"type\":\"about:blank\"", "\"status\":415", "\"category\":\"PROTOCOL\"");
    }

    @Test
    @DisplayName("Classify unsupported media without authentication as protocol — hide internal problem details")
    void shouldClassifyUnsupportedMediaWithoutAuthenticationRedaction() throws Exception {
        java.net.http.HttpResponse<String> media = java.net.http.HttpClient.newHttpClient()
                                                                           .send(java.net.http.HttpRequest.newBuilder(
                                                                                   java.net.URI.create(
                                                                                           "http://localhost:" + port
                                                                                                   + "/wrapper"
                                                                                                   + "/api/applications"))
                                                                                                          .header("Content-Type",
                                                                                                                  "text/plain")
                                                                                                          .PUT(java.net.http.HttpRequest.BodyPublishers.ofString(
                                                                                                                  "not json"))
                                                                                                          .build(),
                                                                                   java.net.http.HttpResponse.BodyHandlers.ofString());
        assertThat(media.body()).doesNotContain("\"instance\"", "\"detail\"", "\"violations\"", "secret");
    }

    @Test
    @DisplayName("Classify unacceptable media without authentication as protocol — return the expected status")
    void shouldClassifyUnacceptableMediaWithoutAuthenticationStatus() throws Exception {
        java.net.http.HttpResponse<String> accept = java.net.http.HttpClient.newHttpClient()
                                                                            .send(java.net.http.HttpRequest.newBuilder(
                                                                                    java.net.URI.create(
                                                                                            "http://localhost:" + port
                                                                                                    + "/wrapper"
                                                                                                    + "/api/capabilities"))
                                                                                                           .header("Accept",
                                                                                                                   "application/xml")
                                                                                                           .GET()
                                                                                                           .build(),
                                                                                    java.net.http.HttpResponse.BodyHandlers.ofString());
        assertThat(accept.statusCode()).isEqualTo(406);
    }

    @Test
    @DisplayName("Classify unacceptable media without authentication as protocol — return a problem content type")
    void shouldClassifyUnacceptableMediaWithoutAuthenticationContentType() throws Exception {
        java.net.http.HttpResponse<String> accept = java.net.http.HttpClient.newHttpClient()
                                                                            .send(java.net.http.HttpRequest.newBuilder(
                                                                                    java.net.URI.create(
                                                                                            "http://localhost:" + port
                                                                                                    + "/wrapper"
                                                                                                    + "/api/capabilities"))
                                                                                                           .header("Accept",
                                                                                                                   "application/xml")
                                                                                                           .GET()
                                                                                                           .build(),
                                                                                    java.net.http.HttpResponse.BodyHandlers.ofString());
        assertThat(accept.headers()
                         .firstValue("Content-Type")).hasValueSatisfying(
                                 value -> assertThat(value).startsWith("application/problem+json"));
    }

    @Test
    @DisplayName("Classify unacceptable media without authentication as protocol — return the problem category")
    void shouldClassifyUnacceptableMediaWithoutAuthenticationCategory() throws Exception {
        java.net.http.HttpResponse<String> accept = java.net.http.HttpClient.newHttpClient()
                                                                            .send(java.net.http.HttpRequest.newBuilder(
                                                                                    java.net.URI.create(
                                                                                            "http://localhost:" + port
                                                                                                    + "/wrapper"
                                                                                                    + "/api/capabilities"))
                                                                                                           .header("Accept",
                                                                                                                   "application/xml")
                                                                                                           .GET()
                                                                                                           .build(),
                                                                                    java.net.http.HttpResponse.BodyHandlers.ofString());
        assertThat(accept.body()).contains("\"type\":\"about:blank\"", "\"status\":406", "\"category\":\"PROTOCOL\"");
    }

    @Test
    @DisplayName("Classify unacceptable media without authentication as protocol — hide internal problem details")
    void shouldClassifyUnacceptableMediaWithoutAuthenticationRedaction() throws Exception {
        java.net.http.HttpResponse<String> accept = java.net.http.HttpClient.newHttpClient()
                                                                            .send(java.net.http.HttpRequest.newBuilder(
                                                                                    java.net.URI.create(
                                                                                            "http://localhost:" + port
                                                                                                    + "/wrapper"
                                                                                                    + "/api/capabilities"))
                                                                                                           .header("Accept",
                                                                                                                   "application/xml")
                                                                                                           .GET()
                                                                                                           .build(),
                                                                                    java.net.http.HttpResponse.BodyHandlers.ofString());
        assertThat(accept.body()).doesNotContain("\"instance\"", "\"detail\"", "\"violations\"", "secret");
    }

}
