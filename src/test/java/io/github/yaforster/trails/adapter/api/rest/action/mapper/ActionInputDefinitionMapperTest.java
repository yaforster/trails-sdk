package io.github.yaforster.trails.adapter.api.rest.action.mapper;

import io.github.yaforster.trails.adapter.api.rest.common.mapper.PositionMapper;
import io.github.yaforster.trails.adapter.api.rest.common.mapper.ValueComputationInstructionMapper;
import io.github.yaforster.trails.adapter.api.rest.model.*;
import io.github.yaforster.trails.app.services.ElementDatabaseService;
import io.github.yaforster.trails.core.test.Action;
import io.github.yaforster.trails.core.test.Position;
import io.github.yaforster.trails.core.test.action.document.CheckDownloadedDocumentTextAction;
import io.github.yaforster.trails.core.test.action.browser.*;
import io.github.yaforster.trails.core.test.action.download.*;
import io.github.yaforster.trails.core.test.action.element.*;
import io.github.yaforster.trails.core.test.action.value.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class ActionInputDefinitionMapperTest {

    private final ElementDatabaseService elementDatabaseService = Mockito.mock(ElementDatabaseService.class);
    private final PositionMapper positionMapper = Mockito.mock(PositionMapper.class);
    private final ValueComputationInstructionMapper instructionMapper = Mockito.mock(
            ValueComputationInstructionMapper.class);
    private final ActionDetailsMapper detailsMapper = new ActionDetailsMapper(positionMapper, instructionMapper,
            ActionDetailsMappers.all());

    @DisplayName("Should map selection action when mapping an action definition")
    @Test
    void fromDefinitionDTO_ShouldMapSelectionAction() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        SelectionDetailsDTO details = new SelectionDetailsDTO();
        details.setElementID(103L);
        details.setValueComputation(new FixedValueDTO(ValueComputationTypeDTO.FIXED, "x"));
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        Locator locator = new Locator(LocatorType.CSS, "#locator");
        ValueComputationInstruction mappedInstruction = new FixedValueInstruction("x");
        when(instructionMapper.fromDTO(details.getValueComputation())).thenReturn(mappedInstruction);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);

        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of(103L, locator));
        Action result = detailsMapper.fromDTO(dto, references);
        assertInstanceOf(SelectAction.class, result);
    }

    @DisplayName("Should map typing action when mapping an action definition")
    @Test
    void fromDefinitionDTO_ShouldMapTypingAction() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        TypingDetailsDTO details = new TypingDetailsDTO();
        details.setElementID(104L);
        details.setValueComputation(new FixedValueDTO(ValueComputationTypeDTO.FIXED, "x"));
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        Locator locator = new Locator(LocatorType.CSS, "#locator");
        ValueComputationInstruction mappedInstruction = new FixedValueInstruction("x");
        when(instructionMapper.fromDTO(details.getValueComputation())).thenReturn(mappedInstruction);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);

        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of(104L, locator));
        Action result = detailsMapper.fromDTO(dto, references);
        assertInstanceOf(TypingAction.class, result);
    }

    @DisplayName("Should map switch website action when mapping an action definition")
    @Test
    void fromDefinitionDTO_ShouldMapSwitchWebsiteAction() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        SwitchWebsiteDetailsDTO details = new SwitchWebsiteDetailsDTO();
        details.setValueComputation(new FixedValueDTO(ValueComputationTypeDTO.FIXED, "u"));
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        ValueComputationInstruction mappedInstruction = new FixedValueInstruction("u");
        when(instructionMapper.fromDTO(details.getValueComputation())).thenReturn(mappedInstruction);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);

        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        assertInstanceOf(SwitchWebsiteAction.class, result);
    }

    @DisplayName("Should map text check action when mapping an action definition")
    @Test
    void fromDefinitionDTO_ShouldMapTextCheckAction() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        TextCheckDetailsDTO details = new TextCheckDetailsDTO();
        details.setElementID(105L);
        details.setValueComputation(new FixedValueDTO(ValueComputationTypeDTO.FIXED, "x"));
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        Locator locator = new Locator(LocatorType.CSS, "#locator");
        ValueComputationInstruction mappedInstruction = new FixedValueInstruction("x");
        when(instructionMapper.fromDTO(details.getValueComputation())).thenReturn(mappedInstruction);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);

        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of(105L, locator));
        Action result = detailsMapper.fromDTO(dto, references);
        assertInstanceOf(TextCheckAction.class, result);
    }

    @DisplayName("Should map element value check action when mapping an action definition — action id")
    @Test
    void fromDefinitionDTO_ShouldMapElementValueCheckAction_ActionId() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        ElementValueCheckDetailsDTO details = new ElementValueCheckDetailsDTO();
        details.setElementID(106L);
        details.setValueSource(ElementValueCheckSourceDTO.CSS_VALUE);
        details.setValueName("display");
        details.setValueComputation(new FixedValueDTO(ValueComputationTypeDTO.FIXED, "block"));
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        Locator locator = new Locator(LocatorType.CSS, "#locator");
        ValueComputationInstruction mappedInstruction = new FixedValueInstruction("block");
        when(instructionMapper.fromDTO(details.getValueComputation())).thenReturn(mappedInstruction);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of(106L, locator));
        Action result = detailsMapper.fromDTO(dto, references);
        ElementValueCheckAction action = assertInstanceOf(ElementValueCheckAction.class, result);

        assertEquals(dto.getReferenceID(), action.getActionID());
    }

    @DisplayName("Should map element value check action when mapping an action definition — label")
    @Test
    void fromDefinitionDTO_ShouldMapElementValueCheckAction_Label() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        ElementValueCheckDetailsDTO details = new ElementValueCheckDetailsDTO();
        details.setElementID(106L);
        details.setValueSource(ElementValueCheckSourceDTO.CSS_VALUE);
        details.setValueName("display");
        details.setValueComputation(new FixedValueDTO(ValueComputationTypeDTO.FIXED, "block"));
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        Locator locator = new Locator(LocatorType.CSS, "#locator");
        ValueComputationInstruction mappedInstruction = new FixedValueInstruction("block");
        when(instructionMapper.fromDTO(details.getValueComputation())).thenReturn(mappedInstruction);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of(106L, locator));
        Action result = detailsMapper.fromDTO(dto, references);
        ElementValueCheckAction action = assertInstanceOf(ElementValueCheckAction.class, result);

        assertEquals(dto.getLabel(), action.getLabel());
    }

    @DisplayName("Should map element value check action when mapping an action definition — next actions")
    @Test
    void fromDefinitionDTO_ShouldMapElementValueCheckAction_NextActions() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        ElementValueCheckDetailsDTO details = new ElementValueCheckDetailsDTO();
        details.setElementID(106L);
        details.setValueSource(ElementValueCheckSourceDTO.CSS_VALUE);
        details.setValueName("display");
        details.setValueComputation(new FixedValueDTO(ValueComputationTypeDTO.FIXED, "block"));
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        Locator locator = new Locator(LocatorType.CSS, "#locator");
        ValueComputationInstruction mappedInstruction = new FixedValueInstruction("block");
        when(instructionMapper.fromDTO(details.getValueComputation())).thenReturn(mappedInstruction);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of(106L, locator));
        Action result = detailsMapper.fromDTO(dto, references);
        ElementValueCheckAction action = assertInstanceOf(ElementValueCheckAction.class, result);

        assertEquals(dto.getNextActions(), action.getNextActions());
    }

    @DisplayName("Should map element value check action when mapping an action definition — locator for element to act on")
    @Test
    void fromDefinitionDTO_ShouldMapElementValueCheckAction_LocatorForElementToActOn() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        ElementValueCheckDetailsDTO details = new ElementValueCheckDetailsDTO();
        details.setElementID(106L);
        details.setValueSource(ElementValueCheckSourceDTO.CSS_VALUE);
        details.setValueName("display");
        details.setValueComputation(new FixedValueDTO(ValueComputationTypeDTO.FIXED, "block"));
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        Locator locator = new Locator(LocatorType.CSS, "#locator");
        ValueComputationInstruction mappedInstruction = new FixedValueInstruction("block");
        when(instructionMapper.fromDTO(details.getValueComputation())).thenReturn(mappedInstruction);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of(106L, locator));
        Action result = detailsMapper.fromDTO(dto, references);
        ElementValueCheckAction action = assertInstanceOf(ElementValueCheckAction.class, result);

        assertEquals(locator, action.getLocatorForElementToActOn());
    }

    @DisplayName("Should map element value check action when mapping an action definition — value source")
    @Test
    void fromDefinitionDTO_ShouldMapElementValueCheckAction_ValueSource() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        ElementValueCheckDetailsDTO details = new ElementValueCheckDetailsDTO();
        details.setElementID(106L);
        details.setValueSource(ElementValueCheckSourceDTO.CSS_VALUE);
        details.setValueName("display");
        details.setValueComputation(new FixedValueDTO(ValueComputationTypeDTO.FIXED, "block"));
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        Locator locator = new Locator(LocatorType.CSS, "#locator");
        ValueComputationInstruction mappedInstruction = new FixedValueInstruction("block");
        when(instructionMapper.fromDTO(details.getValueComputation())).thenReturn(mappedInstruction);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of(106L, locator));
        Action result = detailsMapper.fromDTO(dto, references);
        ElementValueCheckAction action = assertInstanceOf(ElementValueCheckAction.class, result);

        assertEquals(ElementValueSource.CSS_VALUE, action.getValueSource());
    }

    @DisplayName("Should map element value check action when mapping an action definition — value name")
    @Test
    void fromDefinitionDTO_ShouldMapElementValueCheckAction_ValueName() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        ElementValueCheckDetailsDTO details = new ElementValueCheckDetailsDTO();
        details.setElementID(106L);
        details.setValueSource(ElementValueCheckSourceDTO.CSS_VALUE);
        details.setValueName("display");
        details.setValueComputation(new FixedValueDTO(ValueComputationTypeDTO.FIXED, "block"));
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        Locator locator = new Locator(LocatorType.CSS, "#locator");
        ValueComputationInstruction mappedInstruction = new FixedValueInstruction("block");
        when(instructionMapper.fromDTO(details.getValueComputation())).thenReturn(mappedInstruction);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of(106L, locator));
        Action result = detailsMapper.fromDTO(dto, references);
        ElementValueCheckAction action = assertInstanceOf(ElementValueCheckAction.class, result);

        assertEquals("display", action.getValueName());
    }

    @DisplayName("Should map element value check action when mapping an action definition — computation instruction")
    @Test
    void fromDefinitionDTO_ShouldMapElementValueCheckAction_ComputationInstruction() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        ElementValueCheckDetailsDTO details = new ElementValueCheckDetailsDTO();
        details.setElementID(106L);
        details.setValueSource(ElementValueCheckSourceDTO.CSS_VALUE);
        details.setValueName("display");
        details.setValueComputation(new FixedValueDTO(ValueComputationTypeDTO.FIXED, "block"));
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        Locator locator = new Locator(LocatorType.CSS, "#locator");
        ValueComputationInstruction mappedInstruction = new FixedValueInstruction("block");
        when(instructionMapper.fromDTO(details.getValueComputation())).thenReturn(mappedInstruction);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of(106L, locator));
        Action result = detailsMapper.fromDTO(dto, references);
        ElementValueCheckAction action = assertInstanceOf(ElementValueCheckAction.class, result);

        assertEquals(mappedInstruction, action.getComputationInstruction());
    }

    @DisplayName("Should map element value check action when mapping an action definition — position")
    @Test
    void fromDefinitionDTO_ShouldMapElementValueCheckAction_Position() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        ElementValueCheckDetailsDTO details = new ElementValueCheckDetailsDTO();
        details.setElementID(106L);
        details.setValueSource(ElementValueCheckSourceDTO.CSS_VALUE);
        details.setValueName("display");
        details.setValueComputation(new FixedValueDTO(ValueComputationTypeDTO.FIXED, "block"));
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        Locator locator = new Locator(LocatorType.CSS, "#locator");
        ValueComputationInstruction mappedInstruction = new FixedValueInstruction("block");
        when(instructionMapper.fromDTO(details.getValueComputation())).thenReturn(mappedInstruction);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of(106L, locator));
        Action result = detailsMapper.fromDTO(dto, references);
        ElementValueCheckAction action = assertInstanceOf(ElementValueCheckAction.class, result);

        assertEquals(mappedPosition, action.getPosition());
    }

    @DisplayName("Should map downloaded document text check action when mapping an action definition — action id")
    @Test
    void fromDefinitionDTO_ShouldMapDownloadedDocumentTextCheckAction_ActionId() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        DownloadedDocumentTextCheckDetailsDTO details = new DownloadedDocumentTextCheckDetailsDTO();
        details.setFileName("report.pdf");
        details.setExpectedText("approved");
        details.setCaseSensitive(true);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        CheckDownloadedDocumentTextAction action = assertInstanceOf(CheckDownloadedDocumentTextAction.class, result);

        assertEquals(dto.getReferenceID(), action.getActionID());
    }

    @DisplayName("Should map downloaded document text check action when mapping an action definition — label")
    @Test
    void fromDefinitionDTO_ShouldMapDownloadedDocumentTextCheckAction_Label() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        DownloadedDocumentTextCheckDetailsDTO details = new DownloadedDocumentTextCheckDetailsDTO();
        details.setFileName("report.pdf");
        details.setExpectedText("approved");
        details.setCaseSensitive(true);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        CheckDownloadedDocumentTextAction action = assertInstanceOf(CheckDownloadedDocumentTextAction.class, result);

        assertEquals(dto.getLabel(), action.getLabel());
    }

    @DisplayName("Should map downloaded document text check action when mapping an action definition — next actions")
    @Test
    void fromDefinitionDTO_ShouldMapDownloadedDocumentTextCheckAction_NextActions() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        DownloadedDocumentTextCheckDetailsDTO details = new DownloadedDocumentTextCheckDetailsDTO();
        details.setFileName("report.pdf");
        details.setExpectedText("approved");
        details.setCaseSensitive(true);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        CheckDownloadedDocumentTextAction action = assertInstanceOf(CheckDownloadedDocumentTextAction.class, result);

        assertEquals(dto.getNextActions(), action.getNextActions());
    }

    @DisplayName("Should map downloaded document text check action when mapping an action definition — file name")
    @Test
    void fromDefinitionDTO_ShouldMapDownloadedDocumentTextCheckAction_FileName() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        DownloadedDocumentTextCheckDetailsDTO details = new DownloadedDocumentTextCheckDetailsDTO();
        details.setFileName("report.pdf");
        details.setExpectedText("approved");
        details.setCaseSensitive(true);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        CheckDownloadedDocumentTextAction action = assertInstanceOf(CheckDownloadedDocumentTextAction.class, result);

        assertEquals("report.pdf", action.getFileName());
    }

    @DisplayName("Should map downloaded document text check action when mapping an action definition — expected text")
    @Test
    void fromDefinitionDTO_ShouldMapDownloadedDocumentTextCheckAction_ExpectedText() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        DownloadedDocumentTextCheckDetailsDTO details = new DownloadedDocumentTextCheckDetailsDTO();
        details.setFileName("report.pdf");
        details.setExpectedText("approved");
        details.setCaseSensitive(true);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        CheckDownloadedDocumentTextAction action = assertInstanceOf(CheckDownloadedDocumentTextAction.class, result);

        assertEquals("approved", action.getExpectedText());
    }

    @DisplayName("Should map downloaded document text check action when mapping an action definition — case sensitive")
    @Test
    void fromDefinitionDTO_ShouldMapDownloadedDocumentTextCheckAction_CaseSensitive() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        DownloadedDocumentTextCheckDetailsDTO details = new DownloadedDocumentTextCheckDetailsDTO();
        details.setFileName("report.pdf");
        details.setExpectedText("approved");
        details.setCaseSensitive(true);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        CheckDownloadedDocumentTextAction action = assertInstanceOf(CheckDownloadedDocumentTextAction.class, result);

        assertTrue(action.isCaseSensitive());
    }

    @DisplayName("Should map downloaded document text check action when mapping an action definition — position")
    @Test
    void fromDefinitionDTO_ShouldMapDownloadedDocumentTextCheckAction_Position() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        DownloadedDocumentTextCheckDetailsDTO details = new DownloadedDocumentTextCheckDetailsDTO();
        details.setFileName("report.pdf");
        details.setExpectedText("approved");
        details.setCaseSensitive(true);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        CheckDownloadedDocumentTextAction action = assertInstanceOf(CheckDownloadedDocumentTextAction.class, result);

        assertEquals(mappedPosition, action.getPosition());
    }
}
