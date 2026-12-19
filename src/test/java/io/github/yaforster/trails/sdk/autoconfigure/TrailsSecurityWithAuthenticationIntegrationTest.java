package io.github.yaforster.trails.sdk.autoconfigure;

import io.github.yaforster.trails.app.services.ApplicationDatabaseService;
import io.github.yaforster.trails.app.services.DeploymentDatabaseService;
import io.github.yaforster.trails.app.services.StageDatabaseService;
import io.github.yaforster.trails.app.services.ElementDatabaseService;
import io.github.yaforster.trails.app.services.TestDataDatabaseService;
import io.github.yaforster.trails.app.services.UserProfileService;
import io.github.yaforster.trails.core.PagedResult;
import io.github.yaforster.trails.core.data.ElementType;
import io.github.yaforster.trails.core.data.TestDataSet;
import io.github.yaforster.trails.core.definition.ApplicationDefinition;
import io.github.yaforster.trails.core.definition.ElementDefinition;
import io.github.yaforster.trails.core.definition.StageDefinition;
import io.github.yaforster.trails.core.definition.TestDataSetDefinition;
import io.github.yaforster.trails.core.persisted.PersistedApplication;
import io.github.yaforster.trails.core.persisted.PersistedElement;
import io.github.yaforster.trails.core.persisted.PersistedDeployment;
import io.github.yaforster.trails.core.persisted.PersistedStage;
import io.github.yaforster.trails.core.test.action.element.LocatorType;
import io.github.yaforster.trails.core.user.UserProfile;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = TrailsSecurityTestApplication.class, properties = {"trails.test.authentication.enabled=true",
        "trails.security.roles.test-manager=manager", "trails.security.roles.tester=tester",
        "trails.security.roles.admin=admin", "trails.security.roles.deployment-reporter=reporter"})
@AutoConfigureMockMvc
class TrailsSecurityWithAuthenticationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ApplicationDatabaseService applicationDatabaseService;
    @Autowired
    private StageDatabaseService stageDatabaseService;
    @Autowired
    private ElementDatabaseService elementDatabaseService;
    @Autowired
    private TestDataDatabaseService testDataDatabaseService;
    @Autowired
    private DeploymentDatabaseService deploymentDatabaseService;
    @Autowired
    private UserProfileService userProfileService;

    @BeforeEach
    void resetPersistenceMocks() {
        reset(applicationDatabaseService, stageDatabaseService, elementDatabaseService, testDataDatabaseService,
                deploymentDatabaseService, userProfileService);
    }

    @DisplayName("Require authentication for API routes")
    @Test
    void shouldRequireAuthenticationForApiRoutes() throws Exception {
        mockMvc.perform(get("/api/security-probe"))
               .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Require authentication for user routes")
    void shouldRequireAuthenticationForUserRoutes() throws Exception {
        mockMvc.perform(get("/user/security-probe"))
               .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Expose capabilities without authentication")
    void shouldExposeCapabilitiesWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/api/capabilities"))
               .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Leave routes outside Trails unprotected")
    void shouldLeaveNonTrailsRoutesUnprotected() throws Exception {
        mockMvc.perform(get("/security-probe"))
               .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Return a problem document for unauthenticated user requests")
    void shouldReturnProblemContentTypeForUnauthenticatedUserRequests() throws Exception {
        mockMvc.perform(get("/user/security-probe"))
               .andExpect(content().contentType("application/problem+json"));
    }

    @Test
    @DisplayName("Categorize unauthenticated user requests as access failures")
    void shouldCategorizeUnauthenticatedUserRequestsAsAccessFailures() throws Exception {
        mockMvc.perform(get("/user/security-probe"))
               .andExpect(jsonPath("$.category").value("ACCESS"));
    }

    @Test
    @DisplayName("Return safe access problem for rejected credentials (HTTP status)")
    void shouldReturnSafeAccessProblemForRejectedCredentials_HTTPStatus() throws Exception {
        mockMvc.perform(get("/api/security-probe").with(httpBasic("tester", "incorrect")))
               .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Return safe access problem for rejected credentials (content type)")
    void shouldReturnSafeAccessProblemForRejectedCredentials_ContentType() throws Exception {
        mockMvc.perform(get("/api/security-probe").with(httpBasic("tester", "incorrect")))
               .andExpect(content().contentType("application/problem+json"));
    }

    @Test
    @DisplayName("Return safe access problem for rejected credentials (type)")
    void shouldReturnSafeAccessProblemForRejectedCredentials_Type() throws Exception {
        mockMvc.perform(get("/api/security-probe").with(httpBasic("tester", "incorrect")))
               .andExpect(jsonPath("$.type").value("about:blank"));
    }

    @Test
    @DisplayName("Return safe access problem for rejected credentials (status)")
    void shouldReturnSafeAccessProblemForRejectedCredentials_Status() throws Exception {
        mockMvc.perform(get("/api/security-probe").with(httpBasic("tester", "incorrect")))
               .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("Return safe access problem for rejected credentials (category)")
    void shouldReturnSafeAccessProblemForRejectedCredentials_Category() throws Exception {
        mockMvc.perform(get("/api/security-probe").with(httpBasic("tester", "incorrect")))
               .andExpect(jsonPath("$.category").value("ACCESS"));
    }

    @Test
    @DisplayName("Return safe access problem for rejected credentials (instance)")
    void shouldReturnSafeAccessProblemForRejectedCredentials_Instance() throws Exception {
        mockMvc.perform(get("/api/security-probe").with(httpBasic("tester", "incorrect")))
               .andExpect(jsonPath("$.instance").doesNotExist());
    }

    @DisplayName("Should apply trails roles after the adapter authenticates the request")
    @Test
    void shouldApplyTrailsRolesAfterTheAdapterAuthenticatesTheRequest() throws Exception {
        mockMvc.perform(get("/api/security-authorized-probe").with(httpBasic("tester", "password")))
               .andExpect(status().isOk());
    }

    @DisplayName("Expose the user features capability with an authentication adapter")
    @Test
    void shouldExposeUserFeaturesCapabilityWhenAuthenticationIsEnabled() throws Exception {
        mockMvc.perform(get("/api/capabilities"))
               .andExpect(jsonPath("$[5].value").value("true"));
    }

    @Test
    @DisplayName("Expose the user features capability name")
    void shouldExposeUserFeaturesCapabilityName() throws Exception {
        mockMvc.perform(get("/api/capabilities"))
               .andExpect(jsonPath("$[5].name").value("USER_FEATURES_ACTIVE"));
    }

    @Test
    @DisplayName("Return the authenticated user's profile")
    void shouldReturnAuthenticatedUserProfile() throws Exception {
        UUID testerId = UUID.nameUUIDFromBytes("tester".getBytes(StandardCharsets.UTF_8));
        when(userProfileService.getOrCreateProfile(testerId)).thenReturn(
                new UserProfile(testerId, "Ada", "Lovelace", "ada@example.test", null, false));

        mockMvc.perform(get("/user/profile").with(httpBasic("tester", "password")))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.userId").value(testerId.toString()));
    }

    @Test
    @DisplayName("Include navigation links in the authenticated profile")
    void shouldIncludeProfileNavigationLinks() throws Exception {
        UUID testerId = UUID.nameUUIDFromBytes("tester".getBytes(StandardCharsets.UTF_8));
        when(userProfileService.getOrCreateProfile(testerId)).thenReturn(
                new UserProfile(testerId, "Ada", "Lovelace", "ada@example.test", null, false));

        mockMvc.perform(get("/user/profile").with(httpBasic("tester", "password")))
               .andExpect(jsonPath("$.links.self.href").value("/user/profile"))
               .andExpect(jsonPath("$.links.update.method").value("PUT"));
    }

    @DisplayName("Reject profile listing for testers")
    @Test
    void shouldRejectProfileListingForTesters() throws Exception {
        mockMvc.perform(get("/user/profiles").with(httpBasic("tester", "password")))
               .andExpect(status().isForbidden())
               .andExpect(jsonPath("$.category").value("ACCESS"));
    }

    @Test
    @DisplayName("Allow administrators to list stored profiles")
    void shouldAllowAdministratorsToListProfiles() throws Exception {
        UUID userId = UUID.fromString("d82074f7-a02e-447e-8388-76225b5c9dc8");
        when(userProfileService.listUsers(new UserProfileService.UserPage(0, 20))).thenReturn(
                PagedResult.singlePage(List.of(new UserProfile(userId, null, null, null, null, false))));

        mockMvc.perform(get("/user/profiles").with(httpBasic("admin", "password")))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.items[0].userId").value(userId.toString()))
               .andExpect(jsonPath("$.items[0].links.deleteUserData.href").value("/user/profile/" + userId));
    }

    @Test
    @DisplayName("Return a contract validation error for an invalid profile update (HTTP status)")
    void shouldReturnAContractValidationErrorForAnInvalidProfileUpdate_HTTPStatus() throws Exception {
        mockMvc.perform(put("/user/profile").contentType("application/json")
                                            .content("{\"email\":\"invalid\"}")
                                            .with(httpBasic("tester", "password")))
               .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Return a contract validation error for an invalid profile update (content type)")
    void shouldReturnAContractValidationErrorForAnInvalidProfileUpdate_ContentType() throws Exception {
        mockMvc.perform(put("/user/profile").contentType("application/json")
                                            .content("{\"email\":\"invalid\"}")
                                            .with(httpBasic("tester", "password")))
               .andExpect(content().contentType("application/problem+json"));
    }

    @Test
    @DisplayName("Return a contract validation error for an invalid profile update (type)")
    void shouldReturnAContractValidationErrorForAnInvalidProfileUpdate_Type() throws Exception {
        mockMvc.perform(put("/user/profile").contentType("application/json")
                                            .content("{\"email\":\"invalid\"}")
                                            .with(httpBasic("tester", "password")))
               .andExpect(jsonPath("$.type").value("about:blank"));
    }

    @Test
    @DisplayName("Return a contract validation error for an invalid profile update (title)")
    void shouldReturnAContractValidationErrorForAnInvalidProfileUpdate_Title() throws Exception {
        mockMvc.perform(put("/user/profile").contentType("application/json")
                                            .content("{\"email\":\"invalid\"}")
                                            .with(httpBasic("tester", "password")))
               .andExpect(jsonPath("$.title").value("Bad Request"));
    }

    @Test
    @DisplayName("Return a contract validation error for an invalid profile update (status)")
    void shouldReturnAContractValidationErrorForAnInvalidProfileUpdate_Status() throws Exception {
        mockMvc.perform(put("/user/profile").contentType("application/json")
                                            .content("{\"email\":\"invalid\"}")
                                            .with(httpBasic("tester", "password")))
               .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("Return a contract validation error for an invalid profile update (category)")
    void shouldReturnAContractValidationErrorForAnInvalidProfileUpdate_Category() throws Exception {
        mockMvc.perform(put("/user/profile").contentType("application/json")
                                            .content("{\"email\":\"invalid\"}")
                                            .with(httpBasic("tester", "password")))
               .andExpect(jsonPath("$.category").value("USER_INPUT"));
    }

    @Test
    @DisplayName("Return a contract validation error for an invalid profile update (instance)")
    void shouldReturnAContractValidationErrorForAnInvalidProfileUpdate_Instance() throws Exception {
        mockMvc.perform(put("/user/profile").contentType("application/json")
                                            .content("{\"email\":\"invalid\"}")
                                            .with(httpBasic("tester", "password")))
               .andExpect(jsonPath("$.instance").doesNotExist());
    }

    @Test
    @DisplayName("Return a contract validation error for an invalid profile update (violations item 0 code)")
    void shouldReturnAContractValidationErrorForAnInvalidProfileUpdate_ViolationsItem0Code() throws Exception {
        mockMvc.perform(put("/user/profile").contentType("application/json")
                                            .content("{\"email\":\"invalid\"}")
                                            .with(httpBasic("tester", "password")))
               .andExpect(jsonPath("$.violations[0].code").value("REQUEST_CONSTRAINT_VIOLATION"));
    }

    @Test
    @DisplayName("Return a contract validation error for an invalid profile update (violations item 0 path)")
    void shouldReturnAContractValidationErrorForAnInvalidProfileUpdate_ViolationsItem0Path() throws Exception {
        mockMvc.perform(put("/user/profile").contentType("application/json")
                                            .content("{\"email\":\"invalid\"}")
                                            .with(httpBasic("tester", "password")))
               .andExpect(jsonPath("$.violations[0].path").value("/email"));
    }

    @Test
    @DisplayName("Permit credential-free preflight requests")
    void shouldPermitCredentialFreePreflightRequests() throws Exception {
        mockMvc.perform(options("/api/security-probe").header(HttpHeaders.ORIGIN, "http://localhost:4200")
                                                      .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                                                      .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS,
                                                              "authorization"))
               .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Allow the configured origin for credential-free preflight requests")
    void shouldAllowConfiguredPreflightOrigin() throws Exception {
        mockMvc.perform(options("/api/security-probe").header(HttpHeaders.ORIGIN, "http://localhost:4200")
                                                      .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                                                      .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS,
                                                              "authorization"))
               .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:4200"));
    }

    @Test
    @DisplayName("Do not allow credentials for preflight requests")
    void shouldNotAllowPreflightCredentials() throws Exception {
        mockMvc.perform(options("/api/security-probe").header(HttpHeaders.ORIGIN, "http://localhost:4200")
                                                      .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                                                      .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS,
                                                              "authorization"))
               .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS));
    }

    @DisplayName("Reject application creation by testers")
    @Test
    void shouldRejectApplicationCreationByTesters() throws Exception {
        mockMvc.perform(put("/api/applications").contentType("application/json")
                                                .content("{\"label\":\"Trails\"}")
                                                .with(httpBasic("tester", "password")))
               .andExpect(status().isForbidden());
        verifyNoInteractions(applicationDatabaseService);
    }

    @Test
    @DisplayName("Allow application creation by managers")
    void shouldAllowApplicationCreationByManagers() throws Exception {

        when(applicationDatabaseService.storeApplication(new ApplicationDefinition("Trails"))).thenReturn(
                new PersistedApplication(12L, "Trails"));
        mockMvc.perform(put("/api/applications").contentType("application/json")
                                                .content("{\"label\":\"Trails\"}")
                                                .with(httpBasic("manager", "password")))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.id").value(12));
    }

    @Test
    @DisplayName("Reject stage creation by testers")
    void shouldRejectStageCreationByTesters() throws Exception {
        mockMvc.perform(put("/api/applications/12/stages").contentType("application/json")
                                                          .content(
                                                                  "{\"label\":\"Production\",\"url\":\"https://trails.example\"}")
                                                          .with(httpBasic("tester", "password")))
               .andExpect(status().isForbidden());
        verifyNoInteractions(stageDatabaseService);
    }

    @Test
    @DisplayName("Allow stage creation by managers")
    void shouldAllowStageCreationByManagers() throws Exception {
        StageDefinition definition = new StageDefinition("Production", "https://trails.example", List.of());
        when(stageDatabaseService.storeStage(new StageDatabaseService.StageCreation(12L, definition))).thenReturn(
                new PersistedStage(23L, 12L, "Production", "https://trails.example"));
        mockMvc.perform(put("/api/applications/12/stages").contentType("application/json")
                                                          .content(
                                                                  "{\"label\":\"Production\",\"url\":\"https://trails.example\"}")
                                                          .with(httpBasic("manager", "password")))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.id").value(23));
    }

    @DisplayName("Reject element creation by testers")
    @Test
    void shouldRejectElementCreationByTesters() throws Exception {
        String request = "{\"type\":\"BUTTON\",\"label\":\"Login\",\"locatorString\":\"#login\",\"locatorType\":\"CSS\"}";
        mockMvc.perform(put("/api/applications/12/stages/23/elements").contentType("application/json")
                                                                      .content(request)
                                                                      .with(httpBasic("tester", "password")))
               .andExpect(status().isForbidden());
        verifyNoInteractions(elementDatabaseService);
    }

    @Test
    @DisplayName("Allow element creation by managers")
    void shouldAllowElementCreationByManagers() throws Exception {
        String request = "{\"type\":\"BUTTON\",\"label\":\"Login\",\"locatorString\":\"#login\",\"locatorType\":\"CSS\"}";
        ElementDefinition definition = new ElementDefinition(ElementType.BUTTON, "Login", "#login", LocatorType.CSS);
        when(elementDatabaseService.storeElement(
                new ElementDatabaseService.ElementCreation(12L, 23L, definition))).thenReturn(
                        new PersistedElement(34L, "Login", LocatorType.CSS, 12L, 23L, "#login", ElementType.BUTTON));
        mockMvc.perform(put("/api/applications/12/stages/23/elements").contentType("application/json")
                                                                      .content(request)
                                                                      .with(httpBasic("manager", "password")))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.id").value(34));
    }

    @DisplayName("Should allow tester to manage test data")
    @Test
    void shouldAllowTesterToManageTestData() throws Exception {
        TestDataSetDefinition definition = new TestDataSetDefinition("Credentials", List.of());
        when(testDataDatabaseService.storeTestData(definition)).thenReturn(
                new TestDataSet(45L, "Credentials", java.time.Instant.parse("2026-10-03T12:00:00Z"), List.of(), false));

        mockMvc.perform(put("/api/test-data").contentType("application/json")
                                             .content("{\"label\":\"Credentials\",\"values\":[]}")
                                             .with(httpBasic("tester", "password")))
               .andExpect(status().isCreated())
               .andExpect(jsonPath("$.id").value(45));
    }

    @DisplayName("Reject deployment reports by testers")
    @Test
    void shouldRejectDeploymentReportsByTesters() throws Exception {
        String request = "{\"version\":\"1.2.3\",\"deployedAt\":\"2026-10-03T12:00:00Z\"}";
        mockMvc.perform(put("/api/applications/12/stages/23/deployments").contentType("application/json")
                                                                         .content(request)
                                                                         .with(httpBasic("tester", "password")))
               .andExpect(status().isForbidden());
        verifyNoInteractions(deploymentDatabaseService);
    }

    @Test
    @DisplayName("Allow deployment reports by reporters")
    void shouldAllowDeploymentReportsByReporters() throws Exception {
        String request = "{\"version\":\"1.2.3\",\"deployedAt\":\"2026-10-03T12:00:00Z\"}";
        when(deploymentDatabaseService.storeDeployment(org.mockito.ArgumentMatchers.any())).thenReturn(
                java.util.Optional.of(new PersistedDeployment(45L, 12L, 23L, "1.2.3",
                        java.time.Instant.parse("2026-10-03T12:00:00Z"))));
        mockMvc.perform(put("/api/applications/12/stages/23/deployments").contentType("application/json")
                                                                         .content(request)
                                                                         .with(httpBasic("reporter", "password")))
               .andExpect(status().isCreated())
               .andExpect(jsonPath("$.id").value(45));
    }

}

@SpringBootTest(classes = {TrailsSecurityTestApplication.class,
        TrailsRestBoundaryHttpTest.ErrorDispatchProbe.class}, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
                "server.servlet.context-path=/wrapper", "trails.test.authentication.enabled=true",
                "trails.security.roles.test-manager=manager", "trails.security.roles.tester=tester",
                "trails.security.roles.admin=admin", "trails.security.roles.deployment-reporter=reporter"})
class TrailsRestBoundaryHttpTest {

    @org.springframework.beans.factory.annotation.Value("${local.server.port}")
    private int port;

    @DisplayName("Keep method allow and safe problem on servlet error dispatch — return the HTTP status")
    @Test
    void shouldKeepMethodAllowAndSafeProblemOnRealServletErrorDispatchStatus() throws Exception {
        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/capabilities"));
        httpRequest.header("Accept", "application/json");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("tester" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
        httpRequest.method("POST", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        org.assertj.core.api.Assertions.assertThat(response.statusCode())
                                       .isEqualTo(405);
    }

    @DisplayName("Keep method allow and safe problem on servlet error dispatch — preserve the Allow header")
    @Test
    void shouldKeepMethodAllowAndSafeProblemOnRealServletErrorDispatchAllow() throws Exception {
        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/capabilities"));
        httpRequest.header("Accept", "application/json");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("tester" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
        httpRequest.method("POST", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        org.assertj.core.api.Assertions.assertThat(response.headers()
                                                           .firstValue("Allow"))
                                       .isPresent();
    }

    @DisplayName("Keep method allow and safe problem on servlet error dispatch — return a problem content type")
    @Test
    void shouldKeepMethodAllowAndSafeProblemOnRealServletErrorDispatchContentType() throws Exception {
        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/capabilities"));
        httpRequest.header("Accept", "application/json");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("tester" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
        httpRequest.method("POST", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.headers()
                           .firstValue("Content-Type")).hasValueSatisfying(
                                   value -> assertThat(value).startsWith("application/problem+json"));
    }

    @DisplayName("Keep method allow and safe problem on servlet error dispatch — return the problem category")
    @Test
    void shouldKeepMethodAllowAndSafeProblemOnRealServletErrorDispatchCategory() throws Exception {
        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/capabilities"));
        httpRequest.header("Accept", "application/json");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("tester" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
        httpRequest.method("POST", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.body()).contains("\"type\":\"about:blank\"", "\"status\":405", "\"category\":\"PROTOCOL\"");
    }

    @DisplayName("Keep method allow and safe problem on servlet error dispatch — hide internal problem details")
    @Test
    void shouldKeepMethodAllowAndSafeProblemOnRealServletErrorDispatchRedaction() throws Exception {
        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/capabilities"));
        httpRequest.header("Accept", "application/json");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("tester" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
        httpRequest.method("POST", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.body()).doesNotContain("\"instance\"", "\"detail\"", "\"violations\"", "secret",
                "stacktrace");
    }

    @DisplayName("Classify unsupported media as a protocol failure — return the HTTP status")
    @Test
    void shouldClassifyUnsupportedMediaAsProtocolStatus() throws Exception {
        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/applications"));
        httpRequest.header("Accept", "application/json");
        httpRequest.header("Content-Type", "text/plain");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("manager" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
        httpRequest.method("PUT", java.net.http.HttpRequest.BodyPublishers.ofString("invalid"));
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> unsupported = httpResponse;
        org.assertj.core.api.Assertions.assertThat(unsupported.statusCode())
                                       .isEqualTo(415);
    }

    @DisplayName("Classify unsupported media as a protocol failure — return a problem content type")
    @Test
    void shouldClassifyUnsupportedMediaAsProtocolContentType() throws Exception {
        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/applications"));
        httpRequest.header("Accept", "application/json");
        httpRequest.header("Content-Type", "text/plain");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("manager" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
        httpRequest.method("PUT", java.net.http.HttpRequest.BodyPublishers.ofString("invalid"));
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> unsupported = httpResponse;
        assertThat(unsupported.headers()
                              .firstValue("Content-Type")).hasValueSatisfying(
                                      value -> assertThat(value).startsWith("application/problem+json"));
    }

    @DisplayName("Classify unsupported media as a protocol failure — return the problem category")
    @Test
    void shouldClassifyUnsupportedMediaAsProtocolCategory() throws Exception {
        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/applications"));
        httpRequest.header("Accept", "application/json");
        httpRequest.header("Content-Type", "text/plain");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("manager" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
        httpRequest.method("PUT", java.net.http.HttpRequest.BodyPublishers.ofString("invalid"));
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> unsupported = httpResponse;
        assertThat(unsupported.body()).contains("\"type\":\"about:blank\"", "\"status\":415",
                "\"category\":\"PROTOCOL\"");
    }

    @DisplayName("Classify unsupported media as a protocol failure — hide internal problem details")
    @Test
    void shouldClassifyUnsupportedMediaAsProtocolRedaction() throws Exception {
        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/applications"));
        httpRequest.header("Accept", "application/json");
        httpRequest.header("Content-Type", "text/plain");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("manager" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
        httpRequest.method("PUT", java.net.http.HttpRequest.BodyPublishers.ofString("invalid"));
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> unsupported = httpResponse;
        assertThat(unsupported.body()).doesNotContain("\"instance\"", "\"detail\"", "\"violations\"", "secret",
                "stacktrace");
    }

    @Test
    @DisplayName("Classify unacceptable media as a protocol failure — return the HTTP status")
    void shouldClassifyUnacceptableMediaAsProtocolStatus() throws Exception {
        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/capabilities"));
        httpRequest.header("Accept", "application/xml");
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> unacceptable = httpResponse;
        org.assertj.core.api.Assertions.assertThat(unacceptable.statusCode())
                                       .isEqualTo(406);
    }

    @Test
    @DisplayName("Classify unacceptable media as a protocol failure — return a problem content type")
    void shouldClassifyUnacceptableMediaAsProtocolContentType() throws Exception {
        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/capabilities"));
        httpRequest.header("Accept", "application/xml");
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> unacceptable = httpResponse;
        assertThat(unacceptable.headers()
                               .firstValue("Content-Type")).hasValueSatisfying(
                                       value -> assertThat(value).startsWith("application/problem+json"));
    }

    @Test
    @DisplayName("Classify unacceptable media as a protocol failure — return the problem category")
    void shouldClassifyUnacceptableMediaAsProtocolCategory() throws Exception {
        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/capabilities"));
        httpRequest.header("Accept", "application/xml");
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> unacceptable = httpResponse;
        assertThat(unacceptable.body()).contains("\"type\":\"about:blank\"", "\"status\":406",
                "\"category\":\"PROTOCOL\"");
    }

    @Test
    @DisplayName("Classify unacceptable media as a protocol failure — hide internal problem details")
    void shouldClassifyUnacceptableMediaAsProtocolRedaction() throws Exception {
        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/capabilities"));
        httpRequest.header("Accept", "application/xml");
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> unacceptable = httpResponse;
        assertThat(unacceptable.body()).doesNotContain("\"instance\"", "\"detail\"", "\"violations\"", "secret",
                "stacktrace");
    }

    @Test
    @DisplayName("Return Not Found Problem For Authenticated Api Request — return the expected status")
    void shouldReturnNotFoundProblemForAuthenticatedApiRequestStatus() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/unknown/secret"));
        httpRequest.header("Accept", "application/json");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("tester" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.statusCode()).isEqualTo(404);
    }

    @Test
    @DisplayName("Return Not Found Problem For Authenticated Api Request — return a problem content type")
    void shouldReturnNotFoundProblemForAuthenticatedApiRequestContentType() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/unknown/secret"));
        httpRequest.header("Accept", "application/json");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("tester" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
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
    @DisplayName("Return Not Found Problem For Authenticated Api Request — return the problem category")
    void shouldReturnNotFoundProblemForAuthenticatedApiRequestCategory() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/unknown/secret"));
        httpRequest.header("Accept", "application/json");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("tester" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.body()).contains("\"type\":\"about:blank\"", "\"status\":404",
                "\"category\":\"NOT_FOUND\"");
    }

    @Test
    @DisplayName("Return Not Found Problem For Authenticated Api Request — hide internal problem details")
    void shouldReturnNotFoundProblemForAuthenticatedApiRequestRedaction() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/unknown/secret"));
        httpRequest.header("Accept", "application/json");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("tester" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.body()).doesNotContain("\"instance\"", "\"detail\"", "\"violations\"", "secret",
                "stacktrace");
    }

    @Test
    @DisplayName("Return Not Found Problem For Authenticated User Request — return the expected status")
    void shouldReturnNotFoundProblemForAuthenticatedUserRequestStatus() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/user/unknown/secret"));
        httpRequest.header("Accept", "application/json");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("tester" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.statusCode()).isEqualTo(404);
    }

    @Test
    @DisplayName("Return Not Found Problem For Authenticated User Request — return a problem content type")
    void shouldReturnNotFoundProblemForAuthenticatedUserRequestContentType() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/user/unknown/secret"));
        httpRequest.header("Accept", "application/json");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("tester" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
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
    @DisplayName("Return Not Found Problem For Authenticated User Request — return the problem category")
    void shouldReturnNotFoundProblemForAuthenticatedUserRequestCategory() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/user/unknown/secret"));
        httpRequest.header("Accept", "application/json");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("tester" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.body()).contains("\"type\":\"about:blank\"", "\"status\":404",
                "\"category\":\"NOT_FOUND\"");
    }

    @Test
    @DisplayName("Return Not Found Problem For Authenticated User Request — hide internal problem details")
    void shouldReturnNotFoundProblemForAuthenticatedUserRequestRedaction() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/user/unknown/secret"));
        httpRequest.header("Accept", "application/json");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("tester" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.body()).doesNotContain("\"instance\"", "\"detail\"", "\"violations\"", "secret",
                "stacktrace");
    }

    @Test
    @DisplayName("Keep Authenticated Outside Errors Outside Rest Scope")
    void shouldKeepAuthenticatedOutsideErrorsOutsideRestScope() throws Exception {
        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/outside/unknown"));
        httpRequest.header("Accept", "application/json");
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        var response = httpResponse;
        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.body()).doesNotContain("\"category\"");
    }

    @Test
    @DisplayName("Keep Authenticated Mcp Errors Outside Rest Scope")
    void shouldKeepAuthenticatedMcpErrorsOutsideRestScope() throws Exception {
        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/mcp/unknown"));
        httpRequest.header("Accept", "application/json");
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        var response = httpResponse;
        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.body()).doesNotContain("\"category\"");
    }

    @DisplayName("Classify API servlet errors as protocol failures — return the expected status")
    @Test
    void shouldClassifyApiServletErrorsAsProtocolStatus() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/error-dispatch-probe"));
        httpRequest.header("Accept", "application/json");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("tester" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.statusCode()).isEqualTo(400);
    }

    @DisplayName("Classify API servlet errors as protocol failures — return a problem content type")
    @Test
    void shouldClassifyApiServletErrorsAsProtocolContentType() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/error-dispatch-probe"));
        httpRequest.header("Accept", "application/json");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("tester" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.headers()
                           .firstValue("Content-Type")).hasValueSatisfying(
                                   value -> assertThat(value).startsWith("application/problem+json"));
    }

    @DisplayName("Classify API servlet errors as protocol failures — return the problem category")
    @Test
    void shouldClassifyApiServletErrorsAsProtocolCategory() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/error-dispatch-probe"));
        httpRequest.header("Accept", "application/json");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("tester" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.body()).contains("\"type\":\"about:blank\"", "\"status\":400", "\"category\":\"PROTOCOL\"");
    }

    @DisplayName("Classify API servlet errors as protocol failures — hide internal problem details")
    @Test
    void shouldClassifyApiServletErrorsAsProtocolRedaction() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/api/error-dispatch-probe"));
        httpRequest.header("Accept", "application/json");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("tester" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.body()).doesNotContain("\"instance\"", "\"detail\"", "\"violations\"", "secret",
                "stacktrace");
    }

    @Test
    @DisplayName("Classify user servlet errors as protocol failures — return the expected status")
    void shouldClassifyUserServletErrorsAsProtocolStatus() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/user/error-dispatch-probe"));
        httpRequest.header("Accept", "application/json");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("tester" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.statusCode()).isEqualTo(400);
    }

    @Test
    @DisplayName("Classify user servlet errors as protocol failures — return a problem content type")
    void shouldClassifyUserServletErrorsAsProtocolContentType() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/user/error-dispatch-probe"));
        httpRequest.header("Accept", "application/json");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("tester" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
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
    @DisplayName("Classify user servlet errors as protocol failures — return the problem category")
    void shouldClassifyUserServletErrorsAsProtocolCategory() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/user/error-dispatch-probe"));
        httpRequest.header("Accept", "application/json");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("tester" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.body()).contains("\"type\":\"about:blank\"", "\"status\":400", "\"category\":\"PROTOCOL\"");
    }

    @Test
    @DisplayName("Classify user servlet errors as protocol failures — hide internal problem details")
    void shouldClassifyUserServletErrorsAsProtocolRedaction() throws Exception {

        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/user/error-dispatch-probe"));
        httpRequest.header("Accept", "application/json");
        String credentials = java.util.Base64.getEncoder()
                                             .encodeToString(("tester" + ":password").getBytes(
                                                     java.nio.charset.StandardCharsets.UTF_8));
        httpRequest.header("Authorization", "Basic " + credentials);
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> response = httpResponse;
        assertThat(response.body()).doesNotContain("\"instance\"", "\"detail\"", "\"violations\"", "secret",
                "stacktrace");
    }

    @Test
    @DisplayName("Leave outside servlet errors outside REST scope")
    void shouldLeaveOutsideServletErrorsOutsideRestScope() throws Exception {
        java.net.http.HttpRequest.Builder httpRequest = java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/wrapper" + "/outside/error-dispatch-probe"));
        httpRequest.header("Accept", "application/json");
        httpRequest.method("GET", java.net.http.HttpRequest.BodyPublishers.noBody());
        java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newHttpClient()
                                                                                  .send(httpRequest.build(),
                                                                                          java.net.http.HttpResponse.BodyHandlers.ofString());
        java.net.http.HttpResponse<String> outside = httpResponse;
        org.assertj.core.api.Assertions.assertThat(outside.statusCode())
                                       .isEqualTo(400);
        org.assertj.core.api.Assertions.assertThat(outside.body())
                                       .doesNotContain("\"category\"");
    }

    @org.springframework.web.bind.annotation.RestController
    static class ErrorDispatchProbe {

        @org.springframework.web.bind.annotation.GetMapping({"/api/error-dispatch-probe", "/user/error-dispatch-probe",
                "/outside/error-dispatch-probe"})
        void trigger(jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
            response.sendError(400, "secret value");
        }

    }

}
