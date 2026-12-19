package io.github.yaforster.trails.adapter.api.rest.testdata;

import io.github.yaforster.trails.adapter.api.rest.model.TestDataEntryDTO;
import io.github.yaforster.trails.adapter.api.rest.model.TestDataSetDTO;
import io.github.yaforster.trails.adapter.api.rest.model.TestDataSetDefinitionDTO;
import io.github.yaforster.trails.app.services.TestDataDatabaseService;
import io.github.yaforster.trails.core.TrailsTest;
import io.github.yaforster.trails.core.data.TestDataEntry;
import io.github.yaforster.trails.core.data.TestDataSet;
import io.github.yaforster.trails.core.definition.TestDataSetDefinition;
import io.github.yaforster.trails.sdk.security.TrailsAuthorization;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TestDataControllerTest extends TrailsTest {

    @Test
    @DisplayName("Return Created Status")
    void shouldReturnCreatedStatus() {
        TestDataDatabaseService testData = mock(TestDataDatabaseService.class);
        TestDataSet stored = new TestDataSet(17L, "Credentials", Instant.parse("2026-10-03T12:00:00Z"),
                List.of(new TestDataEntry("username", "alice")), false);
        TestDataSetDefinition definition = new TestDataSetDefinition("Credentials",
                List.of(new TestDataEntry("username", "alice")));
        when(testData.storeTestData(definition)).thenReturn(stored);
        TrailsAuthorization authorization = mock(TrailsAuthorization.class);
        when(authorization.canAccessTestData()).thenReturn(true);
        TestDataController controller = new TestDataController(testData, authorization, new TestDataRequestValidator(),
                new TestDataResponseAssembler());
        TestDataEntryDTO entry = new TestDataEntryDTO().key("username")
                                                       .value("alice");
        TestDataSetDefinitionDTO request = new TestDataSetDefinitionDTO("Credentials", List.of(entry));

        ResponseEntity<TestDataSetDTO> response = controller.createNewTestData(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }

    @Test
    @DisplayName("Return Contract Location")
    void shouldReturnContractLocation() {
        TestDataDatabaseService testData = mock(TestDataDatabaseService.class);
        TestDataSet stored = new TestDataSet(17L, "Credentials", Instant.parse("2026-10-03T12:00:00Z"),
                List.of(new TestDataEntry("username", "alice")), false);
        TestDataSetDefinition definition = new TestDataSetDefinition("Credentials",
                List.of(new TestDataEntry("username", "alice")));
        when(testData.storeTestData(definition)).thenReturn(stored);
        TrailsAuthorization authorization = mock(TrailsAuthorization.class);
        when(authorization.canAccessTestData()).thenReturn(true);
        TestDataController controller = new TestDataController(testData, authorization, new TestDataRequestValidator(),
                new TestDataResponseAssembler());
        TestDataEntryDTO entry = new TestDataEntryDTO().key("username")
                                                       .value("alice");
        TestDataSetDefinitionDTO request = new TestDataSetDefinitionDTO("Credentials", List.of(entry));

        ResponseEntity<TestDataSetDTO> response = controller.createNewTestData(request);

        assertThat(response.getHeaders()
                           .getLocation()).hasToString("/api/test-data/17");
    }

    @Test
    @DisplayName("Return Creation Date")
    void shouldReturnCreationDate() {
        TestDataDatabaseService testData = mock(TestDataDatabaseService.class);
        TestDataSet stored = new TestDataSet(17L, "Credentials", Instant.parse("2026-10-03T12:00:00Z"),
                List.of(new TestDataEntry("username", "alice")), false);
        TestDataSetDefinition definition = new TestDataSetDefinition("Credentials",
                List.of(new TestDataEntry("username", "alice")));
        when(testData.storeTestData(definition)).thenReturn(stored);
        TrailsAuthorization authorization = mock(TrailsAuthorization.class);
        when(authorization.canAccessTestData()).thenReturn(true);
        TestDataController controller = new TestDataController(testData, authorization, new TestDataRequestValidator(),
                new TestDataResponseAssembler());
        TestDataEntryDTO entry = new TestDataEntryDTO().key("username")
                                                       .value("alice");
        TestDataSetDefinitionDTO request = new TestDataSetDefinitionDTO("Credentials", List.of(entry));

        ResponseEntity<TestDataSetDTO> response = controller.createNewTestData(request);

        assertThat(response.getBody()
                           .getCreationDate()).hasToString("2026-10-03T12:00Z");
    }

    @Test
    @DisplayName("Return Available Links")
    void shouldReturnAvailableLinks() {
        TestDataDatabaseService testData = mock(TestDataDatabaseService.class);
        TestDataSet stored = new TestDataSet(17L, "Credentials", Instant.parse("2026-10-03T12:00:00Z"),
                List.of(new TestDataEntry("username", "alice")), false);
        TestDataSetDefinition definition = new TestDataSetDefinition("Credentials",
                List.of(new TestDataEntry("username", "alice")));
        when(testData.storeTestData(definition)).thenReturn(stored);
        TrailsAuthorization authorization = mock(TrailsAuthorization.class);
        when(authorization.canAccessTestData()).thenReturn(true);
        TestDataController controller = new TestDataController(testData, authorization, new TestDataRequestValidator(),
                new TestDataResponseAssembler());
        TestDataEntryDTO entry = new TestDataEntryDTO().key("username")
                                                       .value("alice");
        TestDataSetDefinitionDTO request = new TestDataSetDefinitionDTO("Credentials", List.of(entry));

        ResponseEntity<TestDataSetDTO> response = controller.createNewTestData(request);

        assertThat(response.getBody()
                           .getLinks()).containsOnlyKeys("self", "update", "collection", "delete");
    }

    @Test
    @DisplayName("Return Update Link")
    void shouldReturnUpdateLink() {
        TestDataDatabaseService testData = mock(TestDataDatabaseService.class);
        TestDataSet stored = new TestDataSet(17L, "Credentials", Instant.parse("2026-10-03T12:00:00Z"),
                List.of(new TestDataEntry("username", "alice")), false);
        TestDataSetDefinition definition = new TestDataSetDefinition("Credentials",
                List.of(new TestDataEntry("username", "alice")));
        when(testData.storeTestData(definition)).thenReturn(stored);
        TrailsAuthorization authorization = mock(TrailsAuthorization.class);
        when(authorization.canAccessTestData()).thenReturn(true);
        TestDataController controller = new TestDataController(testData, authorization, new TestDataRequestValidator(),
                new TestDataResponseAssembler());
        TestDataEntryDTO entry = new TestDataEntryDTO().key("username")
                                                       .value("alice");
        TestDataSetDefinitionDTO request = new TestDataSetDefinitionDTO("Credentials", List.of(entry));

        ResponseEntity<TestDataSetDTO> response = controller.createNewTestData(request);

        assertThat(response.getBody()
                           .getLinks()
                           .get("update")
                           .getHref()).isEqualTo("/api/test-data/17");
    }

    @Test
    @DisplayName("Return Delete Method")
    void shouldReturnDeleteMethod() {
        TestDataDatabaseService testData = mock(TestDataDatabaseService.class);
        TestDataSet stored = new TestDataSet(17L, "Credentials", Instant.parse("2026-10-03T12:00:00Z"),
                List.of(new TestDataEntry("username", "alice")), false);
        TestDataSetDefinition definition = new TestDataSetDefinition("Credentials",
                List.of(new TestDataEntry("username", "alice")));
        when(testData.storeTestData(definition)).thenReturn(stored);
        TrailsAuthorization authorization = mock(TrailsAuthorization.class);
        when(authorization.canAccessTestData()).thenReturn(true);
        TestDataController controller = new TestDataController(testData, authorization, new TestDataRequestValidator(),
                new TestDataResponseAssembler());
        TestDataEntryDTO entry = new TestDataEntryDTO().key("username")
                                                       .value("alice");
        TestDataSetDefinitionDTO request = new TestDataSetDefinitionDTO("Credentials", List.of(entry));

        ResponseEntity<TestDataSetDTO> response = controller.createNewTestData(request);

        assertThat(response.getBody()
                           .getLinks()
                           .get("delete")
                           .getMethod()).isEqualTo("DELETE");
    }
}
