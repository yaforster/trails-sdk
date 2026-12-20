package io.github.yaforster.trails.sdk.autoconfigure;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(classes = TrailsSecurityTestApplication.class, properties = {
        "trails.execution.graph.maximum-actions=17", "trails.execution.graph.maximum-paths=13",
        "trails.execution.graph.maximum-action-occurrences=71"})
@AutoConfigureMockMvc
class ActionGraphMetadataTest {
    @Autowired
    private MockMvc http;

    @DisplayName("Publish the configured action limit")
    @Test
    void shouldPublishConfiguredActionLimit() throws Exception {
        http.perform(get("/api/capabilities"))
                .andExpect(jsonPath("$[?(@.name == 'TEST_PLAN_MAXIMUM_ACTIONS')].value")
                        .value(org.hamcrest.Matchers.contains("17")));
    }

    @Test
    @DisplayName("Publish the configured path limit")
    void shouldPublishConfiguredPathLimit() throws Exception {
        http.perform(get("/api/capabilities"))
                .andExpect(jsonPath("$[?(@.name == 'TEST_PLAN_MAXIMUM_PATHS')].value")
                        .value(org.hamcrest.Matchers.contains("13")));
    }

    @Test
    @DisplayName("Publish the configured action occurrence limit")
    void shouldPublishConfiguredActionOccurrenceLimit() throws Exception {
        http.perform(get("/api/capabilities"))
                .andExpect(jsonPath("$[?(@.name == 'TEST_PLAN_MAXIMUM_ACTION_OCCURRENCES')].value")
                        .value(org.hamcrest.Matchers.contains("71")));
    }

    @Test
    @DisplayName("Serve configured graph capabilities successfully")
    void shouldServeConfiguredGraphCapabilities() throws Exception {
        http.perform(get("/api/capabilities")).andExpect(status().isOk());
    }

    @DisplayName("Should reject nonpositive limits when configuring graph preparation")
    @Test
    void shouldRejectNonpositiveLimits_whenConfiguringGraphPreparation() {
        assertThatThrownBy(() -> new ActionGraphProperties(0, 1, 1)).isInstanceOf(IllegalArgumentException.class);
    }
}
