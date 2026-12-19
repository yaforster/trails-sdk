package io.github.yaforster.trails.adapter.api.rest.action.mapper;

import io.github.yaforster.trails.adapter.api.rest.common.mapper.PositionMapper;
import io.github.yaforster.trails.adapter.api.rest.common.mapper.ValueComputationInstructionMapper;
import io.github.yaforster.trails.adapter.api.rest.model.*;
import io.github.yaforster.trails.app.services.ElementDatabaseService;
import io.github.yaforster.trails.core.test.Action;
import io.github.yaforster.trails.core.test.Position;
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

class ActionElementDefinitionMapperTest {

    private final ElementDatabaseService elementDatabaseService = Mockito.mock(ElementDatabaseService.class);
    private final PositionMapper positionMapper = Mockito.mock(PositionMapper.class);
    private final ValueComputationInstructionMapper instructionMapper = Mockito.mock(
            ValueComputationInstructionMapper.class);
    private final ActionDetailsMapper detailsMapper = new ActionDetailsMapper(positionMapper, instructionMapper,
            ActionDetailsMappers.all());

    @DisplayName("Should map check existence action when mapping an action definition — action id")
    @Test
    void fromDefinitionDTO_ShouldMapCheckExistenceAction_ActionId() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        CheckExistenceDetailsDTO details = new CheckExistenceDetailsDTO();
        details.setElementID(101L);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        Locator locator = new Locator(LocatorType.CSS, "#locator");
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of(101L, locator));
        Action result = detailsMapper.fromDTO(dto, references);
        CheckExistenceAction action = assertInstanceOf(CheckExistenceAction.class, result);

        assertEquals(dto.getReferenceID(), action.getActionID());
    }

    @DisplayName("Should map check existence action when mapping an action definition — label")
    @Test
    void fromDefinitionDTO_ShouldMapCheckExistenceAction_Label() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        CheckExistenceDetailsDTO details = new CheckExistenceDetailsDTO();
        details.setElementID(101L);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        Locator locator = new Locator(LocatorType.CSS, "#locator");
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of(101L, locator));
        Action result = detailsMapper.fromDTO(dto, references);
        CheckExistenceAction action = assertInstanceOf(CheckExistenceAction.class, result);

        assertEquals(dto.getLabel(), action.getLabel());
    }

    @DisplayName("Should map check existence action when mapping an action definition — next actions")
    @Test
    void fromDefinitionDTO_ShouldMapCheckExistenceAction_NextActions() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        CheckExistenceDetailsDTO details = new CheckExistenceDetailsDTO();
        details.setElementID(101L);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        Locator locator = new Locator(LocatorType.CSS, "#locator");
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of(101L, locator));
        Action result = detailsMapper.fromDTO(dto, references);
        CheckExistenceAction action = assertInstanceOf(CheckExistenceAction.class, result);

        assertEquals(dto.getNextActions(), action.getNextActions());
    }

    @DisplayName("Should map check existence action when mapping an action definition — locator for element to act on")
    @Test
    void fromDefinitionDTO_ShouldMapCheckExistenceAction_LocatorForElementToActOn() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        CheckExistenceDetailsDTO details = new CheckExistenceDetailsDTO();
        details.setElementID(101L);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        Locator locator = new Locator(LocatorType.CSS, "#locator");
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of(101L, locator));
        Action result = detailsMapper.fromDTO(dto, references);
        CheckExistenceAction action = assertInstanceOf(CheckExistenceAction.class, result);

        assertEquals(locator, action.getLocatorForElementToActOn());
    }

    @DisplayName("Should map check existence action when mapping an action definition — position")
    @Test
    void fromDefinitionDTO_ShouldMapCheckExistenceAction_Position() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        CheckExistenceDetailsDTO details = new CheckExistenceDetailsDTO();
        details.setElementID(101L);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        Locator locator = new Locator(LocatorType.CSS, "#locator");
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of(101L, locator));
        Action result = detailsMapper.fromDTO(dto, references);
        CheckExistenceAction action = assertInstanceOf(CheckExistenceAction.class, result);

        assertEquals(mappedPosition, action.getPosition());
    }

    @DisplayName("Should map click action when mapping an action definition")
    @Test
    void fromDefinitionDTO_ShouldMapClickAction() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        ClickDetailsDTO details = new ClickDetailsDTO();
        details.setElementID(102L);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        Locator locator = new Locator(LocatorType.CSS, "#locator");
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);

        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of(102L, locator));
        Action result = detailsMapper.fromDTO(dto, references);
        assertInstanceOf(ClickAction.class, result);
    }

    @DisplayName("Should map coordinate click action without element lookup when mapping an action definition — viewport coordinates")
    @Test
    void fromDefinitionDTO_ShouldMapCoordinateClickActionWithoutElementLookup_ViewportCoordinates() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position position = new Position(BigDecimal.ONE, BigDecimal.TEN);
        CoordinateClickDetailsDTO details = new CoordinateClickDetailsDTO(ActionDetailsTypeDTO.COORDINATE_CLICK, 12,
                34);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(position);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        CoordinateClickAction action = assertInstanceOf(CoordinateClickAction.class,
                detailsMapper.fromDTO(dto, references));

        assertEquals(new ViewportCoordinates(12, 34), action.getViewportCoordinates());
    }

    @DisplayName("Should map coordinate click action without element lookup when mapping an action definition — action id")
    @Test
    void fromDefinitionDTO_ShouldMapCoordinateClickActionWithoutElementLookup_ActionId() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position position = new Position(BigDecimal.ONE, BigDecimal.TEN);
        CoordinateClickDetailsDTO details = new CoordinateClickDetailsDTO(ActionDetailsTypeDTO.COORDINATE_CLICK, 12,
                34);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(position);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        CoordinateClickAction action = assertInstanceOf(CoordinateClickAction.class,
                detailsMapper.fromDTO(dto, references));

        assertEquals(dto.getReferenceID(), action.getActionID());
    }

    @DisplayName("Should map coordinate click action without element lookup when mapping an action definition — label")
    @Test
    void fromDefinitionDTO_ShouldMapCoordinateClickActionWithoutElementLookup_Label() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position position = new Position(BigDecimal.ONE, BigDecimal.TEN);
        CoordinateClickDetailsDTO details = new CoordinateClickDetailsDTO(ActionDetailsTypeDTO.COORDINATE_CLICK, 12,
                34);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(position);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        CoordinateClickAction action = assertInstanceOf(CoordinateClickAction.class,
                detailsMapper.fromDTO(dto, references));

        assertEquals(dto.getLabel(), action.getLabel());
    }

    @DisplayName("Should map coordinate click action without element lookup when mapping an action definition — next actions")
    @Test
    void fromDefinitionDTO_ShouldMapCoordinateClickActionWithoutElementLookup_NextActions() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position position = new Position(BigDecimal.ONE, BigDecimal.TEN);
        CoordinateClickDetailsDTO details = new CoordinateClickDetailsDTO(ActionDetailsTypeDTO.COORDINATE_CLICK, 12,
                34);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(position);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        CoordinateClickAction action = assertInstanceOf(CoordinateClickAction.class,
                detailsMapper.fromDTO(dto, references));

        assertEquals(dto.getNextActions(), action.getNextActions());
    }

    @DisplayName("Should map coordinate click action without element lookup when mapping an action definition — position")
    @Test
    void fromDefinitionDTO_ShouldMapCoordinateClickActionWithoutElementLookup_Position() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position position = new Position(BigDecimal.ONE, BigDecimal.TEN);
        CoordinateClickDetailsDTO details = new CoordinateClickDetailsDTO(ActionDetailsTypeDTO.COORDINATE_CLICK, 12,
                34);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(position);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        CoordinateClickAction action = assertInstanceOf(CoordinateClickAction.class,
                detailsMapper.fromDTO(dto, references));

        assertEquals(position, action.getPosition());
    }

    @DisplayName("Should map coordinate click action without element lookup when mapping an action definition — avoid element lookup")
    @Test
    void fromDefinitionDTO_ShouldMapCoordinateClickActionWithoutElementLookup_AvoidElementLookup() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position position = new Position(BigDecimal.ONE, BigDecimal.TEN);
        CoordinateClickDetailsDTO details = new CoordinateClickDetailsDTO(ActionDetailsTypeDTO.COORDINATE_CLICK, 12,
                34);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(position);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        CoordinateClickAction action = assertInstanceOf(CoordinateClickAction.class,
                detailsMapper.fromDTO(dto, references));

        Mockito.verifyNoInteractions(elementDatabaseService);
    }
}
