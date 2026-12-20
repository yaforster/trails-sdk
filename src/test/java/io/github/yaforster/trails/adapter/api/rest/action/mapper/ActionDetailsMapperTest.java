package io.github.yaforster.trails.adapter.api.rest.action.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import io.github.yaforster.trails.adapter.api.rest.action.ActionElementReferenceResolver;
import io.github.yaforster.trails.adapter.api.rest.common.mapper.PositionMapper;
import io.github.yaforster.trails.adapter.api.rest.common.mapper.ValueComputationInstructionMapper;
import io.github.yaforster.trails.adapter.api.rest.model.ActionDefinitionDTO;
import io.github.yaforster.trails.adapter.api.rest.model.ActionDetailsDTO;
import io.github.yaforster.trails.adapter.api.rest.model.ActionDetailsTypeDTO;
import io.github.yaforster.trails.adapter.api.rest.model.CheckExistenceDetailsDTO;
import io.github.yaforster.trails.adapter.api.rest.model.ClickDetailsDTO;
import io.github.yaforster.trails.adapter.api.rest.model.CookieSearchDetailsDTO;
import io.github.yaforster.trails.adapter.api.rest.model.CoordinateClickDetailsDTO;
import io.github.yaforster.trails.adapter.api.rest.model.DownloadedDocumentTextCheckDetailsDTO;
import io.github.yaforster.trails.adapter.api.rest.model.DownloadedFileCheckDetailsDTO;
import io.github.yaforster.trails.adapter.api.rest.model.ElementValueCheckDetailsDTO;
import io.github.yaforster.trails.adapter.api.rest.model.ExplicitWaitDetailsDTO;
import io.github.yaforster.trails.adapter.api.rest.model.FixedValueDTO;
import io.github.yaforster.trails.adapter.api.rest.model.LocalStorageSearchDetailsDTO;
import io.github.yaforster.trails.adapter.api.rest.model.PositionDTO;
import io.github.yaforster.trails.adapter.api.rest.model.ResizeViewportDetailsDTO;
import io.github.yaforster.trails.adapter.api.rest.model.SelectionDetailsDTO;
import io.github.yaforster.trails.adapter.api.rest.model.SessionStorageSearchDetailsDTO;
import io.github.yaforster.trails.adapter.api.rest.model.SwitchWebsiteDetailsDTO;
import io.github.yaforster.trails.adapter.api.rest.model.TextCheckDetailsDTO;
import io.github.yaforster.trails.adapter.api.rest.model.TypingDetailsDTO;
import io.github.yaforster.trails.adapter.api.rest.model.ValueComputationInstructionDTO;
import io.github.yaforster.trails.adapter.api.rest.model.ValueComputationTypeDTO;
import io.github.yaforster.trails.app.services.ElementDatabaseService;
import io.github.yaforster.trails.core.MappingException;
import io.github.yaforster.trails.core.persisted.PersistedAction;
import io.github.yaforster.trails.core.test.Action;
import io.github.yaforster.trails.core.test.action.browser.CoordinateClickAction;
import io.github.yaforster.trails.core.test.action.browser.ExplicitWaitAction;
import io.github.yaforster.trails.core.test.action.browser.ResizeViewportAction;
import io.github.yaforster.trails.core.test.action.browser.SwitchWebsiteAction;
import io.github.yaforster.trails.core.test.action.browser.ViewportCoordinates;
import io.github.yaforster.trails.core.test.action.browser.storage.CheckCookieAction;
import io.github.yaforster.trails.core.test.action.browser.storage.CheckLocalStorageAction;
import io.github.yaforster.trails.core.test.action.browser.storage.CheckSessionStorageAction;
import io.github.yaforster.trails.core.test.action.browser.viewport.ViewportDimensions;
import io.github.yaforster.trails.core.test.action.document.CheckDownloadedDocumentTextAction;
import io.github.yaforster.trails.core.test.action.download.CheckDownloadedFileAction;
import io.github.yaforster.trails.core.test.action.element.CheckExistenceAction;
import io.github.yaforster.trails.core.test.action.element.ClickAction;
import io.github.yaforster.trails.core.test.action.element.ElementValueCheckAction;
import io.github.yaforster.trails.core.test.action.element.ElementValueSource;
import io.github.yaforster.trails.core.test.action.element.Locator;
import io.github.yaforster.trails.core.test.action.element.LocatorType;
import io.github.yaforster.trails.core.test.action.element.SelectAction;
import io.github.yaforster.trails.core.test.action.element.TextCheckAction;
import io.github.yaforster.trails.core.test.action.element.TypingAction;
import io.github.yaforster.trails.core.test.action.value.FixedValueInstruction;
import io.github.yaforster.trails.core.test.action.value.ValueComputationInstruction;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class ActionDetailsMapperTest {

    private final ElementDatabaseService elementDatabaseService = Mockito.mock(ElementDatabaseService.class);
    private final PositionMapper positionMapper = Mockito.mock(PositionMapper.class);
    private final ValueComputationInstructionMapper instructionMapper = Mockito
            .mock(ValueComputationInstructionMapper.class);
    private final ActionDetailsMapper detailsMapper = new ActionDetailsMapper(positionMapper, instructionMapper,
            ActionDetailsMappers.all());

    @DisplayName("Should map check existence action when mapping action details")
    @Test
    void getDetails_ShouldMapCheckExistenceAction() {
        CheckExistenceAction action = Mockito.mock(CheckExistenceAction.class);
        when(action.getLocatorForElementToActOn()).thenReturn(new Locator(LocatorType.CSS, "#locator"));

        ActionElementReferences references = new ActionElementReferences(Map.of("#locator", 10L), Map.of());
        ActionDetailsDTO details = detailsMapper.toDTO(action, references);

        assertInstanceOf(CheckExistenceDetailsDTO.class, details);
    }

    @DisplayName("Should map click action when mapping action details")
    @Test
    void getDetails_ShouldMapClickAction() {
        ClickAction action = Mockito.mock(ClickAction.class);
        when(action.getLocatorForElementToActOn()).thenReturn(new Locator(LocatorType.CSS, "#locator"));

        ActionElementReferences references = new ActionElementReferences(Map.of("#locator", 20L), Map.of());
        ActionDetailsDTO details = detailsMapper.toDTO(action, references);

        assertInstanceOf(ClickDetailsDTO.class, details);
    }

    @Test
    @DisplayName("Should map coordinate click action without element lookup when mapping action details — details type")
    void getDetails_ShouldMapCoordinateClickActionWithoutElementLookup_DetailsType() {
        CoordinateClickAction action = CoordinateClickAction.builder()
                .viewportCoordinates(new ViewportCoordinates(12, 34))
                .build();
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        CoordinateClickDetailsDTO details = assertInstanceOf(CoordinateClickDetailsDTO.class,
                detailsMapper.toDTO(action, references));

        assertEquals(ActionDetailsTypeDTO.COORDINATE_CLICK, details.getDetailsType());
    }

    @Test
    @DisplayName("Should map coordinate click action without element lookup when mapping action details — x coordinate")
    void getDetails_ShouldMapCoordinateClickActionWithoutElementLookup_XCoordinate() {
        CoordinateClickAction action = CoordinateClickAction.builder()
                .viewportCoordinates(new ViewportCoordinates(12, 34))
                .build();
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        CoordinateClickDetailsDTO details = assertInstanceOf(CoordinateClickDetailsDTO.class,
                detailsMapper.toDTO(action, references));

        assertEquals(12, details.getxCoordinate());
    }

    @Test
    @DisplayName("Should map coordinate click action without element lookup when mapping action details — y coordinate")
    void getDetails_ShouldMapCoordinateClickActionWithoutElementLookup_YCoordinate() {
        CoordinateClickAction action = CoordinateClickAction.builder()
                .viewportCoordinates(new ViewportCoordinates(12, 34))
                .build();
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        CoordinateClickDetailsDTO details = assertInstanceOf(CoordinateClickDetailsDTO.class,
                detailsMapper.toDTO(action, references));

        assertEquals(34, details.getyCoordinate());
    }

    @Test
    @DisplayName("Should map coordinate click action without element lookup when mapping action details — avoid element lookup")
    void getDetails_ShouldMapCoordinateClickActionWithoutElementLookup_AvoidElementLookup() {
        CoordinateClickAction action = CoordinateClickAction.builder()
                .viewportCoordinates(new ViewportCoordinates(12, 34))
                .build();
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        CoordinateClickDetailsDTO details = assertInstanceOf(CoordinateClickDetailsDTO.class,
                detailsMapper.toDTO(action, references));

        Mockito.verifyNoInteractions(elementDatabaseService);
    }

    @Test
    @DisplayName("Should map resize viewport action without element lookup when mapping action details — details type")
    void getDetails_ShouldMapResizeViewportActionWithoutElementLookup_DetailsType() {
        ResizeViewportAction action = ResizeViewportAction.builder()
                .viewportDimensions(new ViewportDimensions(800, 600))
                .build();
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        ResizeViewportDetailsDTO details = assertInstanceOf(ResizeViewportDetailsDTO.class,
                detailsMapper.toDTO(action, references));

        assertEquals(ActionDetailsTypeDTO.RESIZE_VIEWPORT, details.getDetailsType());
    }

    @Test
    @DisplayName("Should map resize viewport action without element lookup when mapping action details — viewport width")
    void getDetails_ShouldMapResizeViewportActionWithoutElementLookup_ViewportWidth() {
        ResizeViewportAction action = ResizeViewportAction.builder()
                .viewportDimensions(new ViewportDimensions(800, 600))
                .build();
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        ResizeViewportDetailsDTO details = assertInstanceOf(ResizeViewportDetailsDTO.class,
                detailsMapper.toDTO(action, references));

        assertEquals(800, details.getViewportWidth());
    }

    @Test
    @DisplayName("Should map resize viewport action without element lookup when mapping action details — viewport height")
    void getDetails_ShouldMapResizeViewportActionWithoutElementLookup_ViewportHeight() {
        ResizeViewportAction action = ResizeViewportAction.builder()
                .viewportDimensions(new ViewportDimensions(800, 600))
                .build();
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        ResizeViewportDetailsDTO details = assertInstanceOf(ResizeViewportDetailsDTO.class,
                detailsMapper.toDTO(action, references));

        assertEquals(600, details.getViewportHeight());
    }

    @Test
    @DisplayName("Should map resize viewport action without element lookup when mapping action details — avoid element lookup")
    void getDetails_ShouldMapResizeViewportActionWithoutElementLookup_AvoidElementLookup() {
        ResizeViewportAction action = ResizeViewportAction.builder()
                .viewportDimensions(new ViewportDimensions(800, 600))
                .build();
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        ResizeViewportDetailsDTO details = assertInstanceOf(ResizeViewportDetailsDTO.class,
                detailsMapper.toDTO(action, references));

        Mockito.verifyNoInteractions(elementDatabaseService);
    }

    @DisplayName("Should resolve element ID within application stage when mapping action details and when scope is provided")
    @Test
    void getDetails_ShouldResolveElementIdWithinApplicationStage_WhenScopeIsProvided() {
        ClickAction action = Mockito.mock(ClickAction.class);
        when(action.getLocatorForElementToActOn()).thenReturn(new Locator(LocatorType.CSS, "#locator"));
        when(elementDatabaseService
                .getElementIDByLocator(new ElementDatabaseService.ElementLocator(1L, 2L, "#locator"))).thenReturn(21L);

        ActionElementReferences references = new ActionElementReferenceResolver(elementDatabaseService).forPage(1L, 2L,
                List.of(new PersistedAction(1L, 1L, 1L, action)));
        ActionDetailsDTO details = detailsMapper.toDTO(action, references);

        ClickDetailsDTO clickDetails = assertInstanceOf(ClickDetailsDTO.class, details);
        assertEquals(21L, clickDetails.getElementID());
    }

    @DisplayName("Should map selection action when mapping action details")
    @Test
    void getDetails_ShouldMapSelectionAction() {
        SelectAction action = Mockito.mock(SelectAction.class);
        ValueComputationInstruction instruction = new FixedValueInstruction("abc");
        ValueComputationInstructionDTO instructionDTO = new FixedValueDTO(ValueComputationTypeDTO.FIXED, "abc");
        when(action.getLocatorForElementToActOn()).thenReturn(new Locator(LocatorType.CSS, "#locator"));
        when(action.getComputationInstruction()).thenReturn(instruction);
        when(instructionMapper.toDTO(instruction)).thenReturn(instructionDTO);

        ActionElementReferences references = new ActionElementReferences(Map.of("#locator", 30L), Map.of());
        ActionDetailsDTO details = detailsMapper.toDTO(action, references);

        assertInstanceOf(SelectionDetailsDTO.class, details);
    }

    @DisplayName("Should map switch website action when mapping action details")
    @Test
    void getDetails_ShouldMapSwitchWebsiteAction() {
        SwitchWebsiteAction action = Mockito.mock(SwitchWebsiteAction.class);
        ValueComputationInstruction instruction = new FixedValueInstruction("https://a.b");
        ValueComputationInstructionDTO instructionDTO = new FixedValueDTO(ValueComputationTypeDTO.FIXED, "https://a.b");
        when(action.getComputationInstruction()).thenReturn(instruction);
        when(instructionMapper.toDTO(instruction)).thenReturn(instructionDTO);

        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        ActionDetailsDTO details = detailsMapper.toDTO(action, references);

        assertInstanceOf(SwitchWebsiteDetailsDTO.class, details);
    }

    @DisplayName("Should map typing action when mapping action details")
    @Test
    void getDetails_ShouldMapTypingAction() {
        TypingAction action = Mockito.mock(TypingAction.class);
        ValueComputationInstruction instruction = new FixedValueInstruction("abc");
        ValueComputationInstructionDTO instructionDTO = new FixedValueDTO(ValueComputationTypeDTO.FIXED, "abc");
        when(action.getLocatorForElementToActOn()).thenReturn(new Locator(LocatorType.CSS, "#locator"));
        when(action.getComputationInstruction()).thenReturn(instruction);
        when(instructionMapper.toDTO(instruction)).thenReturn(instructionDTO);

        ActionElementReferences references = new ActionElementReferences(Map.of("#locator", 40L), Map.of());
        ActionDetailsDTO details = detailsMapper.toDTO(action, references);

        assertInstanceOf(TypingDetailsDTO.class, details);
    }

    @DisplayName("Should map text check action when mapping action details")
    @Test
    void getDetails_ShouldMapTextCheckAction() {
        TextCheckAction action = Mockito.mock(TextCheckAction.class);
        ValueComputationInstruction instruction = new FixedValueInstruction("abc");
        ValueComputationInstructionDTO instructionDTO = new FixedValueDTO(ValueComputationTypeDTO.FIXED, "abc");
        when(action.getLocatorForElementToActOn()).thenReturn(new Locator(LocatorType.CSS, "#locator"));
        when(action.getComputationInstruction()).thenReturn(instruction);
        when(instructionMapper.toDTO(instruction)).thenReturn(instructionDTO);

        ActionElementReferences references = new ActionElementReferences(Map.of("#locator", 50L), Map.of());
        ActionDetailsDTO details = detailsMapper.toDTO(action, references);

        assertInstanceOf(TextCheckDetailsDTO.class, details);
    }

    @DisplayName("Should map session storage search action when mapping action details")
    @Test
    void getDetails_ShouldMapSessionStorageSearchAction() {
        CheckSessionStorageAction action = Mockito.mock(CheckSessionStorageAction.class);
        ValueComputationInstruction instruction = new FixedValueInstruction("abc");
        ValueComputationInstructionDTO instructionDTO = new FixedValueDTO(ValueComputationTypeDTO.FIXED, "abc");
        when(action.getSessionStorageItemKey()).thenReturn("k1");
        when(action.getComputationInstruction()).thenReturn(instruction);
        when(instructionMapper.toDTO(instruction)).thenReturn(instructionDTO);

        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        ActionDetailsDTO details = detailsMapper.toDTO(action, references);

        assertInstanceOf(SessionStorageSearchDetailsDTO.class, details);
    }

    @DisplayName("Should map local storage search action when mapping action details")
    @Test
    void getDetails_ShouldMapLocalStorageSearchAction() {
        CheckLocalStorageAction action = Mockito.mock(CheckLocalStorageAction.class);
        ValueComputationInstruction instruction = new FixedValueInstruction("abc");
        ValueComputationInstructionDTO instructionDTO = new FixedValueDTO(ValueComputationTypeDTO.FIXED, "abc");
        when(action.getLocalStorageItemKey()).thenReturn("k2");
        when(action.getComputationInstruction()).thenReturn(instruction);
        when(instructionMapper.toDTO(instruction)).thenReturn(instructionDTO);

        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        ActionDetailsDTO details = detailsMapper.toDTO(action, references);

        assertInstanceOf(LocalStorageSearchDetailsDTO.class, details);
    }

    @DisplayName("Should map cookie search action when mapping action details")
    @Test
    void getDetails_ShouldMapCookieSearchAction() {
        CheckCookieAction action = Mockito.mock(CheckCookieAction.class);
        ValueComputationInstruction instruction = new FixedValueInstruction("abc");
        ValueComputationInstructionDTO instructionDTO = new FixedValueDTO(ValueComputationTypeDTO.FIXED, "abc");
        when(action.getCookieName()).thenReturn("cookie");
        when(action.getComputationInstruction()).thenReturn(instruction);
        when(instructionMapper.toDTO(instruction)).thenReturn(instructionDTO);

        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        ActionDetailsDTO details = detailsMapper.toDTO(action, references);

        assertInstanceOf(CookieSearchDetailsDTO.class, details);
    }

    @DisplayName("Should map explicit wait action when mapping action details")
    @Test
    void getDetails_ShouldMapExplicitWaitAction() {
        ExplicitWaitAction action = Mockito.mock(ExplicitWaitAction.class);
        when(action.getDelayMillis()).thenReturn(250L);

        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        ActionDetailsDTO details = detailsMapper.toDTO(action, references);

        assertInstanceOf(ExplicitWaitDetailsDTO.class, details);
    }

    @DisplayName("Should map element value check action when mapping action details")
    @Test
    void getDetails_ShouldMapElementValueCheckAction() {
        ElementValueCheckAction action = Mockito.mock(ElementValueCheckAction.class);
        ValueComputationInstruction instruction = new FixedValueInstruction("abc");
        ValueComputationInstructionDTO instructionDTO = new FixedValueDTO(ValueComputationTypeDTO.FIXED, "abc");
        when(action.getLocatorForElementToActOn()).thenReturn(new Locator(LocatorType.CSS, "#locator"));
        when(action.getValueSource()).thenReturn(ElementValueSource.PROPERTY);
        when(action.getValueName()).thenReturn("checked");
        when(action.getComputationInstruction()).thenReturn(instruction);
        when(instructionMapper.toDTO(instruction)).thenReturn(instructionDTO);

        ActionElementReferences references = new ActionElementReferences(Map.of("#locator", 60L), Map.of());
        ActionDetailsDTO details = detailsMapper.toDTO(action, references);

        assertInstanceOf(ElementValueCheckDetailsDTO.class, details);
    }

    @DisplayName("Should map downloaded file check action when mapping action details")
    @Test
    void getDetails_ShouldMapDownloadedFileCheckAction() {
        CheckDownloadedFileAction action = Mockito.mock(CheckDownloadedFileAction.class);
        when(action.getFileName()).thenReturn("report.pdf");

        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        ActionDetailsDTO details = detailsMapper.toDTO(action, references);

        DownloadedFileCheckDetailsDTO downloadedFileDetails = assertInstanceOf(DownloadedFileCheckDetailsDTO.class,
                details);
        assertEquals(ActionDetailsTypeDTO.DOWNLOADED_FILE_CHECK, downloadedFileDetails.getDetailsType());
        assertEquals("report.pdf", downloadedFileDetails.getFileName());
    }

    @Test
    @DisplayName("Should map downloaded document text check action when mapping action details — details type")
    void getDetails_ShouldMapDownloadedDocumentTextCheckAction_DetailsType() {
        CheckDownloadedDocumentTextAction action = Mockito.mock(CheckDownloadedDocumentTextAction.class);
        when(action.getFileName()).thenReturn("report.pdf");
        when(action.getExpectedText()).thenReturn("approved");
        when(action.isCaseSensitive()).thenReturn(true);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        ActionDetailsDTO details = detailsMapper.toDTO(action, references);
        DownloadedDocumentTextCheckDetailsDTO documentTextDetails = assertInstanceOf(
                DownloadedDocumentTextCheckDetailsDTO.class, details);

        assertEquals(ActionDetailsTypeDTO.DOWNLOADED_DOCUMENT_TEXT_CHECK, documentTextDetails.getDetailsType());
    }

    @Test
    @DisplayName("Should map downloaded document text check action when mapping action details — file name")
    void getDetails_ShouldMapDownloadedDocumentTextCheckAction_FileName() {
        CheckDownloadedDocumentTextAction action = Mockito.mock(CheckDownloadedDocumentTextAction.class);
        when(action.getFileName()).thenReturn("report.pdf");
        when(action.getExpectedText()).thenReturn("approved");
        when(action.isCaseSensitive()).thenReturn(true);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        ActionDetailsDTO details = detailsMapper.toDTO(action, references);
        DownloadedDocumentTextCheckDetailsDTO documentTextDetails = assertInstanceOf(
                DownloadedDocumentTextCheckDetailsDTO.class, details);

        assertEquals("report.pdf", documentTextDetails.getFileName());
    }

    @Test
    @DisplayName("Should map downloaded document text check action when mapping action details — expected text")
    void getDetails_ShouldMapDownloadedDocumentTextCheckAction_ExpectedText() {
        CheckDownloadedDocumentTextAction action = Mockito.mock(CheckDownloadedDocumentTextAction.class);
        when(action.getFileName()).thenReturn("report.pdf");
        when(action.getExpectedText()).thenReturn("approved");
        when(action.isCaseSensitive()).thenReturn(true);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        ActionDetailsDTO details = detailsMapper.toDTO(action, references);
        DownloadedDocumentTextCheckDetailsDTO documentTextDetails = assertInstanceOf(
                DownloadedDocumentTextCheckDetailsDTO.class, details);

        assertEquals("approved", documentTextDetails.getExpectedText());
    }

    @Test
    @DisplayName("Should map downloaded document text check action when mapping action details — case sensitive")
    void getDetails_ShouldMapDownloadedDocumentTextCheckAction_CaseSensitive() {
        CheckDownloadedDocumentTextAction action = Mockito.mock(CheckDownloadedDocumentTextAction.class);
        when(action.getFileName()).thenReturn("report.pdf");
        when(action.getExpectedText()).thenReturn("approved");
        when(action.isCaseSensitive()).thenReturn(true);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        ActionDetailsDTO details = detailsMapper.toDTO(action, references);
        DownloadedDocumentTextCheckDetailsDTO documentTextDetails = assertInstanceOf(
                DownloadedDocumentTextCheckDetailsDTO.class, details);

        assertTrue(documentTextDetails.getCaseSensitive());
    }

    @DisplayName("Should throw for unknown action type when mapping action details")
    @Test
    void getDetails_ShouldThrowForUnknownActionType() {
        Action unknownAction = Mockito.mock(Action.class);
        assertThrows(MappingException.class,
                () -> detailsMapper.toDTO(unknownAction, new ActionElementReferences(Map.of(), Map.of())));
    }

    @DisplayName("Should throw for unknown details type when mapping an action definition")
    @Test
    void fromDefinitionDTO_ShouldThrowForUnknownDetailsType() {
        PositionDTO position = new PositionDTO().xCoordinate(BigDecimal.ONE).yCoordinate(BigDecimal.TEN);
        ActionDetailsDTO details = Mockito.mock(ActionDetailsDTO.class);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                .label("label")
                .nextActions(List.of(1L, 2L))
                .position(position)
                .details(details);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        assertThrows(MappingException.class, () -> detailsMapper.fromDTO(dto, references));
    }
}
