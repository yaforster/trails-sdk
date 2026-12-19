package io.github.yaforster.trails.sdk.host.print;

import io.github.yaforster.trails.app.services.ActionResultQueryService;
import io.github.yaforster.trails.app.services.HierarchyValidationService;
import io.github.yaforster.trails.app.services.PrintFacadeService;
import io.github.yaforster.trails.app.services.PrintService;
import io.github.yaforster.trails.app.services.TestPathResultQueryService;
import io.github.yaforster.trails.app.services.TestRunResultDatabaseService;
import io.github.yaforster.trails.app.services.TestSetResultQueryService;
import io.github.yaforster.trails.app.services.TagDatabaseService;
import io.github.yaforster.trails.core.PagedResult;
import io.github.yaforster.trails.core.persisted.PersistedTestPathResult;
import io.github.yaforster.trails.core.persisted.PersistedTestSetResult;
import io.github.yaforster.trails.core.test.Browser;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PrintFacadeTest {
    @DisplayName("Should return no document when path inventory is unavailable")
    @Test
    void shouldReturnNoDocument_whenPathInventoryIsUnavailable() {
        TestSetResultQueryService sets = mock(TestSetResultQueryService.class);
        TestPathResultQueryService paths = mock(TestPathResultQueryService.class);
        when(sets.getTestSetResult(11L)).thenReturn(Optional.of(
                new PersistedTestSetResult(11L, 3L, 1L, 2L, 0, Browser.CHROME, "plan", null, Browser.CHROME)));
        HierarchyValidationService hierarchies = mock(HierarchyValidationService.class);
        when(hierarchies.testSetBelongsToRun(any(HierarchyValidationService.TestSetHierarchy.class))).thenReturn(true);
        ActionResultQueryService actionResults = mock(ActionResultQueryService.class);
        PrintFacade facade = new PrintFacade(sets, paths, actionResults, mock(TestRunResultDatabaseService.class),
                mock(PrintService.class), hierarchies, mock(TagDatabaseService.class));

        assertThat(facade.printTestSet(new PrintFacadeService.TestSetPrintData(1L, 2L, 3L, 11L))).isEmpty();
    }

    @DisplayName("Should return no document when chain inventory contains unexpected path")
    @Test
    void shouldReturnNoDocument_whenChainInventoryContainsUnexpectedPath() {
        TestSetResultQueryService sets = mock(TestSetResultQueryService.class);
        TestPathResultQueryService paths = mock(TestPathResultQueryService.class);
        ActionResultQueryService actions = mock(ActionResultQueryService.class);
        when(sets.getTestSetResult(11L)).thenReturn(Optional.of(
                new PersistedTestSetResult(11L, 3L, 1L, 2L, 0, Browser.CHROME, "plan", null, Browser.CHROME)));
        when(paths.listPathResults(any(TestPathResultQueryService.TestSetPaths.class))).thenReturn(
                PagedResult.singlePage(List.of(new PersistedTestPathResult(21L, 11L, "path"))));
        when(actions.listActionResultChains(any(ActionResultQueryService.ActionResultChains.class))).thenReturn(
                Map.of(22L, List.of()));
        HierarchyValidationService hierarchies = mock(HierarchyValidationService.class);
        when(hierarchies.testSetBelongsToRun(any(HierarchyValidationService.TestSetHierarchy.class))).thenReturn(true);
        ActionResultQueryService actionResults = actions;
        PrintFacade facade = new PrintFacade(sets, paths, actions, mock(TestRunResultDatabaseService.class),
                mock(PrintService.class), hierarchies, mock(TagDatabaseService.class));

        assertThat(facade.printTestSet(new PrintFacadeService.TestSetPrintData(1L, 2L, 3L, 11L))).isEmpty();
    }

    @DisplayName("Should allow empty path inventory when browser set has no paths")
    @Test
    void shouldAllowEmptyPathInventory_whenBrowserSetHasNoPaths() {
        TestSetResultQueryService sets = mock(TestSetResultQueryService.class);
        TestPathResultQueryService paths = mock(TestPathResultQueryService.class);
        when(sets.getTestSetResult(11L)).thenReturn(Optional.of(
                new PersistedTestSetResult(11L, 3L, 1L, 2L, 0, Browser.CHROME, "plan", null, Browser.CHROME)));
        when(paths.listPathResults(any(TestPathResultQueryService.TestSetPaths.class))).thenReturn(
                PagedResult.singlePage(List.of()));
        HierarchyValidationService hierarchies = mock(HierarchyValidationService.class);
        when(hierarchies.testSetBelongsToRun(any(HierarchyValidationService.TestSetHierarchy.class))).thenReturn(true);
        ActionResultQueryService actionResults = mock(ActionResultQueryService.class);
        PrintFacade facade = new PrintFacade(sets, paths, actionResults, mock(TestRunResultDatabaseService.class),
                mock(PrintService.class), hierarchies, mock(TagDatabaseService.class));

        assertThat(facade.printTestSet(new PrintFacadeService.TestSetPrintData(1L, 2L, 3L, 11L))).isPresent();
    }

    @DisplayName("Should return no document when path inventory includes another browser set")
    @Test
    void shouldReturnNoDocument_whenPathInventoryIncludesAnotherBrowserSet() {
        TestSetResultQueryService sets = mock(TestSetResultQueryService.class);
        TestPathResultQueryService paths = mock(TestPathResultQueryService.class);
        when(sets.getTestSetResult(11L)).thenReturn(Optional.of(
                new PersistedTestSetResult(11L, 3L, 1L, 2L, 0, Browser.CHROME, "plan", null, Browser.CHROME)));
        when(paths.listPathResults(any(TestPathResultQueryService.TestSetPaths.class))).thenReturn(
                PagedResult.singlePage(List.of(new PersistedTestPathResult(21L, 12L, "foreign"))));
        HierarchyValidationService hierarchies = mock(HierarchyValidationService.class);
        when(hierarchies.testSetBelongsToRun(any(HierarchyValidationService.TestSetHierarchy.class))).thenReturn(true);
        ActionResultQueryService actionResults = mock(ActionResultQueryService.class);
        PrintFacade facade = new PrintFacade(sets, paths, actionResults, mock(TestRunResultDatabaseService.class),
                mock(PrintService.class), hierarchies, mock(TagDatabaseService.class));

        assertThat(facade.printTestSet(new PrintFacadeService.TestSetPrintData(1L, 2L, 3L, 11L))).isEmpty();
    }

}
