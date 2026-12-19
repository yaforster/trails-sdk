package io.github.yaforster.trails.adapter.api.rest.action.mapper;

import io.github.yaforster.trails.adapter.api.rest.common.mapper.PositionMapper;
import io.github.yaforster.trails.adapter.api.rest.common.mapper.ValueComputationInstructionMapper;
import io.github.yaforster.trails.adapter.api.rest.model.*;
import io.github.yaforster.trails.app.services.ElementDatabaseService;
import io.github.yaforster.trails.core.test.Action;
import io.github.yaforster.trails.core.test.Position;
import io.github.yaforster.trails.core.test.action.browser.viewport.MoveViewportAction;
import io.github.yaforster.trails.core.test.action.browser.viewport.ViewportMove;
import io.github.yaforster.trails.core.test.action.browser.viewport.ViewportMoveDirection;
import io.github.yaforster.trails.core.test.action.browser.viewport.ViewportMoveUnit;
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

class ActionViewportDetailsMapperTest {

    private final ElementDatabaseService elementDatabaseService = Mockito.mock(ElementDatabaseService.class);
    private final PositionMapper positionMapper = Mockito.mock(PositionMapper.class);
    private final ValueComputationInstructionMapper instructionMapper = Mockito.mock(
            ValueComputationInstructionMapper.class);
    private final ActionDetailsMapper detailsMapper = new ActionDetailsMapper(positionMapper, instructionMapper,
            ActionDetailsMappers.all());

    @DisplayName("Should map move viewport action when mapping action details — details type")
    @Test
    void getDetails_ShouldMapMoveViewportAction_DetailsType() {
        MoveViewportAction action = Mockito.mock(MoveViewportAction.class);
        when(action.getMovement()).thenReturn(ViewportMove.SCROLL_BY);
        when(action.getDirection()).thenReturn(ViewportMoveDirection.DOWN);
        when(action.getAmount()).thenReturn(0.5D);
        when(action.getUnit()).thenReturn(ViewportMoveUnit.VIEWPORTS);
        when(action.getDelayAfterMoveMillis()).thenReturn(250L);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        ActionDetailsDTO details = detailsMapper.toDTO(action, references);
        ViewportMoveDetailsDTO moveDetails = assertInstanceOf(ViewportMoveDetailsDTO.class, details);

        assertEquals(ActionDetailsTypeDTO.VIEWPORT_MOVE, moveDetails.getDetailsType());
    }

    @DisplayName("Should map move viewport action when mapping action details — movement")
    @Test
    void getDetails_ShouldMapMoveViewportAction_Movement() {
        MoveViewportAction action = Mockito.mock(MoveViewportAction.class);
        when(action.getMovement()).thenReturn(ViewportMove.SCROLL_BY);
        when(action.getDirection()).thenReturn(ViewportMoveDirection.DOWN);
        when(action.getAmount()).thenReturn(0.5D);
        when(action.getUnit()).thenReturn(ViewportMoveUnit.VIEWPORTS);
        when(action.getDelayAfterMoveMillis()).thenReturn(250L);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        ActionDetailsDTO details = detailsMapper.toDTO(action, references);
        ViewportMoveDetailsDTO moveDetails = assertInstanceOf(ViewportMoveDetailsDTO.class, details);

        assertEquals(ViewportMoveDTO.SCROLL_BY, moveDetails.getMovement());
    }

    @DisplayName("Should map move viewport action when mapping action details — direction")
    @Test
    void getDetails_ShouldMapMoveViewportAction_Direction() {
        MoveViewportAction action = Mockito.mock(MoveViewportAction.class);
        when(action.getMovement()).thenReturn(ViewportMove.SCROLL_BY);
        when(action.getDirection()).thenReturn(ViewportMoveDirection.DOWN);
        when(action.getAmount()).thenReturn(0.5D);
        when(action.getUnit()).thenReturn(ViewportMoveUnit.VIEWPORTS);
        when(action.getDelayAfterMoveMillis()).thenReturn(250L);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        ActionDetailsDTO details = detailsMapper.toDTO(action, references);
        ViewportMoveDetailsDTO moveDetails = assertInstanceOf(ViewportMoveDetailsDTO.class, details);

        assertEquals(ViewportMoveDirectionDTO.DOWN, moveDetails.getDirection());
    }

    @DisplayName("Should map move viewport action when mapping action details — amount")
    @Test
    void getDetails_ShouldMapMoveViewportAction_Amount() {
        MoveViewportAction action = Mockito.mock(MoveViewportAction.class);
        when(action.getMovement()).thenReturn(ViewportMove.SCROLL_BY);
        when(action.getDirection()).thenReturn(ViewportMoveDirection.DOWN);
        when(action.getAmount()).thenReturn(0.5D);
        when(action.getUnit()).thenReturn(ViewportMoveUnit.VIEWPORTS);
        when(action.getDelayAfterMoveMillis()).thenReturn(250L);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        ActionDetailsDTO details = detailsMapper.toDTO(action, references);
        ViewportMoveDetailsDTO moveDetails = assertInstanceOf(ViewportMoveDetailsDTO.class, details);

        assertEquals(0.5D, moveDetails.getAmount());
    }

    @DisplayName("Should map move viewport action when mapping action details — unit")
    @Test
    void getDetails_ShouldMapMoveViewportAction_Unit() {
        MoveViewportAction action = Mockito.mock(MoveViewportAction.class);
        when(action.getMovement()).thenReturn(ViewportMove.SCROLL_BY);
        when(action.getDirection()).thenReturn(ViewportMoveDirection.DOWN);
        when(action.getAmount()).thenReturn(0.5D);
        when(action.getUnit()).thenReturn(ViewportMoveUnit.VIEWPORTS);
        when(action.getDelayAfterMoveMillis()).thenReturn(250L);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        ActionDetailsDTO details = detailsMapper.toDTO(action, references);
        ViewportMoveDetailsDTO moveDetails = assertInstanceOf(ViewportMoveDetailsDTO.class, details);

        assertEquals(ViewportMoveUnitDTO.VIEWPORTS, moveDetails.getUnit());
    }

    @DisplayName("Should map move viewport action when mapping action details — delay after move millis")
    @Test
    void getDetails_ShouldMapMoveViewportAction_DelayAfterMoveMillis() {
        MoveViewportAction action = Mockito.mock(MoveViewportAction.class);
        when(action.getMovement()).thenReturn(ViewportMove.SCROLL_BY);
        when(action.getDirection()).thenReturn(ViewportMoveDirection.DOWN);
        when(action.getAmount()).thenReturn(0.5D);
        when(action.getUnit()).thenReturn(ViewportMoveUnit.VIEWPORTS);
        when(action.getDelayAfterMoveMillis()).thenReturn(250L);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        ActionDetailsDTO details = detailsMapper.toDTO(action, references);
        ViewportMoveDetailsDTO moveDetails = assertInstanceOf(ViewportMoveDetailsDTO.class, details);

        assertEquals(250L, moveDetails.getDelayAfterMoveMillis());
    }

    @DisplayName("Should map move viewport action when mapping an action definition — action id")
    @Test
    void fromDefinitionDTO_ShouldMapMoveViewportAction_ActionId() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        ViewportMoveDetailsDTO details = new ViewportMoveDetailsDTO();
        details.setMovement(ViewportMoveDTO.PAGE_FLIP);
        details.setDirection(ViewportMoveDirectionDTO.UP);
        details.setAmount(2D);
        details.setUnit(ViewportMoveUnitDTO.VIEWPORTS);
        details.setDelayAfterMoveMillis(300L);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        MoveViewportAction action = assertInstanceOf(MoveViewportAction.class, result);

        assertEquals(dto.getReferenceID(), action.getActionID());
    }

    @DisplayName("Should map move viewport action when mapping an action definition — label")
    @Test
    void fromDefinitionDTO_ShouldMapMoveViewportAction_Label() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        ViewportMoveDetailsDTO details = new ViewportMoveDetailsDTO();
        details.setMovement(ViewportMoveDTO.PAGE_FLIP);
        details.setDirection(ViewportMoveDirectionDTO.UP);
        details.setAmount(2D);
        details.setUnit(ViewportMoveUnitDTO.VIEWPORTS);
        details.setDelayAfterMoveMillis(300L);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        MoveViewportAction action = assertInstanceOf(MoveViewportAction.class, result);

        assertEquals(dto.getLabel(), action.getLabel());
    }

    @DisplayName("Should map move viewport action when mapping an action definition — next actions")
    @Test
    void fromDefinitionDTO_ShouldMapMoveViewportAction_NextActions() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        ViewportMoveDetailsDTO details = new ViewportMoveDetailsDTO();
        details.setMovement(ViewportMoveDTO.PAGE_FLIP);
        details.setDirection(ViewportMoveDirectionDTO.UP);
        details.setAmount(2D);
        details.setUnit(ViewportMoveUnitDTO.VIEWPORTS);
        details.setDelayAfterMoveMillis(300L);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        MoveViewportAction action = assertInstanceOf(MoveViewportAction.class, result);

        assertEquals(dto.getNextActions(), action.getNextActions());
    }

    @DisplayName("Should map move viewport action when mapping an action definition — movement")
    @Test
    void fromDefinitionDTO_ShouldMapMoveViewportAction_Movement() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        ViewportMoveDetailsDTO details = new ViewportMoveDetailsDTO();
        details.setMovement(ViewportMoveDTO.PAGE_FLIP);
        details.setDirection(ViewportMoveDirectionDTO.UP);
        details.setAmount(2D);
        details.setUnit(ViewportMoveUnitDTO.VIEWPORTS);
        details.setDelayAfterMoveMillis(300L);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        MoveViewportAction action = assertInstanceOf(MoveViewportAction.class, result);

        assertEquals(ViewportMove.PAGE_FLIP, action.getMovement());
    }

    @DisplayName("Should map move viewport action when mapping an action definition — direction")
    @Test
    void fromDefinitionDTO_ShouldMapMoveViewportAction_Direction() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        ViewportMoveDetailsDTO details = new ViewportMoveDetailsDTO();
        details.setMovement(ViewportMoveDTO.PAGE_FLIP);
        details.setDirection(ViewportMoveDirectionDTO.UP);
        details.setAmount(2D);
        details.setUnit(ViewportMoveUnitDTO.VIEWPORTS);
        details.setDelayAfterMoveMillis(300L);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        MoveViewportAction action = assertInstanceOf(MoveViewportAction.class, result);

        assertEquals(ViewportMoveDirection.UP, action.getDirection());
    }

    @DisplayName("Should map move viewport action when mapping an action definition — amount")
    @Test
    void fromDefinitionDTO_ShouldMapMoveViewportAction_Amount() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        ViewportMoveDetailsDTO details = new ViewportMoveDetailsDTO();
        details.setMovement(ViewportMoveDTO.PAGE_FLIP);
        details.setDirection(ViewportMoveDirectionDTO.UP);
        details.setAmount(2D);
        details.setUnit(ViewportMoveUnitDTO.VIEWPORTS);
        details.setDelayAfterMoveMillis(300L);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        MoveViewportAction action = assertInstanceOf(MoveViewportAction.class, result);

        assertEquals(2D, action.getAmount());
    }

    @DisplayName("Should map move viewport action when mapping an action definition — unit")
    @Test
    void fromDefinitionDTO_ShouldMapMoveViewportAction_Unit() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        ViewportMoveDetailsDTO details = new ViewportMoveDetailsDTO();
        details.setMovement(ViewportMoveDTO.PAGE_FLIP);
        details.setDirection(ViewportMoveDirectionDTO.UP);
        details.setAmount(2D);
        details.setUnit(ViewportMoveUnitDTO.VIEWPORTS);
        details.setDelayAfterMoveMillis(300L);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        MoveViewportAction action = assertInstanceOf(MoveViewportAction.class, result);

        assertEquals(ViewportMoveUnit.VIEWPORTS, action.getUnit());
    }

    @DisplayName("Should map move viewport action when mapping an action definition — delay after move millis")
    @Test
    void fromDefinitionDTO_ShouldMapMoveViewportAction_DelayAfterMoveMillis() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        ViewportMoveDetailsDTO details = new ViewportMoveDetailsDTO();
        details.setMovement(ViewportMoveDTO.PAGE_FLIP);
        details.setDirection(ViewportMoveDirectionDTO.UP);
        details.setAmount(2D);
        details.setUnit(ViewportMoveUnitDTO.VIEWPORTS);
        details.setDelayAfterMoveMillis(300L);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        MoveViewportAction action = assertInstanceOf(MoveViewportAction.class, result);

        assertEquals(300L, action.getDelayAfterMoveMillis());
    }

    @DisplayName("Should map move viewport action when mapping an action definition — position")
    @Test
    void fromDefinitionDTO_ShouldMapMoveViewportAction_Position() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        ViewportMoveDetailsDTO details = new ViewportMoveDetailsDTO();
        details.setMovement(ViewportMoveDTO.PAGE_FLIP);
        details.setDirection(ViewportMoveDirectionDTO.UP);
        details.setAmount(2D);
        details.setUnit(ViewportMoveUnitDTO.VIEWPORTS);
        details.setDelayAfterMoveMillis(300L);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        MoveViewportAction action = assertInstanceOf(MoveViewportAction.class, result);

        assertEquals(mappedPosition, action.getPosition());
    }
}
