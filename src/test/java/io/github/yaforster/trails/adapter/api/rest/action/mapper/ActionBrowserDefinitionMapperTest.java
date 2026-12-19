package io.github.yaforster.trails.adapter.api.rest.action.mapper;

import io.github.yaforster.trails.adapter.api.rest.common.mapper.PositionMapper;
import io.github.yaforster.trails.adapter.api.rest.common.mapper.ValueComputationInstructionMapper;
import io.github.yaforster.trails.adapter.api.rest.model.*;
import io.github.yaforster.trails.app.services.ElementDatabaseService;
import io.github.yaforster.trails.core.test.Action;
import io.github.yaforster.trails.core.test.Position;
import io.github.yaforster.trails.core.test.action.browser.storage.CheckCookieAction;
import io.github.yaforster.trails.core.test.action.browser.storage.CheckLocalStorageAction;
import io.github.yaforster.trails.core.test.action.browser.storage.CheckSessionStorageAction;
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

class ActionBrowserDefinitionMapperTest {

    private final ElementDatabaseService elementDatabaseService = Mockito.mock(ElementDatabaseService.class);
    private final PositionMapper positionMapper = Mockito.mock(PositionMapper.class);
    private final ValueComputationInstructionMapper instructionMapper = Mockito.mock(
            ValueComputationInstructionMapper.class);
    private final ActionDetailsMapper detailsMapper = new ActionDetailsMapper(positionMapper, instructionMapper,
            ActionDetailsMappers.all());

    @DisplayName("Should map session storage search action when mapping an action definition")
    @Test
    void fromDefinitionDTO_ShouldMapSessionStorageSearchAction() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        SessionStorageSearchDetailsDTO details = new SessionStorageSearchDetailsDTO();
        details.setStorageKey("ss");
        details.setValueComputation(new FixedValueDTO(ValueComputationTypeDTO.FIXED, "x"));
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        ValueComputationInstruction mappedInstruction = new FixedValueInstruction("x");
        when(instructionMapper.fromDTO(details.getValueComputation())).thenReturn(mappedInstruction);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);

        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        assertInstanceOf(CheckSessionStorageAction.class, result);
    }

    @DisplayName("Should map local storage search action when mapping an action definition")
    @Test
    void fromDefinitionDTO_ShouldMapLocalStorageSearchAction() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        LocalStorageSearchDetailsDTO details = new LocalStorageSearchDetailsDTO();
        details.setStorageKey("ls");
        details.setValueComputation(new FixedValueDTO(ValueComputationTypeDTO.FIXED, "x"));
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        ValueComputationInstruction mappedInstruction = new FixedValueInstruction("x");
        when(instructionMapper.fromDTO(details.getValueComputation())).thenReturn(mappedInstruction);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);

        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        assertInstanceOf(CheckLocalStorageAction.class, result);
    }

    @DisplayName("Should map cookie search action when mapping an action definition")
    @Test
    void fromDefinitionDTO_ShouldMapCookieSearchAction() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        CookieSearchDetailsDTO details = new CookieSearchDetailsDTO();
        details.setCookieName("cookie");
        details.setValueComputation(new FixedValueDTO(ValueComputationTypeDTO.FIXED, "x"));
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        ValueComputationInstruction mappedInstruction = new FixedValueInstruction("x");
        when(instructionMapper.fromDTO(details.getValueComputation())).thenReturn(mappedInstruction);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);

        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        assertInstanceOf(CheckCookieAction.class, result);
    }

    @DisplayName("Should map explicit wait action when mapping an action definition — action id")
    @Test
    void fromDefinitionDTO_ShouldMapExplicitWaitAction_ActionId() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        ExplicitWaitDetailsDTO details = new ExplicitWaitDetailsDTO();
        details.setDelayMillis(250L);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        ExplicitWaitAction action = assertInstanceOf(ExplicitWaitAction.class, result);

        assertEquals(dto.getReferenceID(), action.getActionID());
    }

    @DisplayName("Should map explicit wait action when mapping an action definition — label")
    @Test
    void fromDefinitionDTO_ShouldMapExplicitWaitAction_Label() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        ExplicitWaitDetailsDTO details = new ExplicitWaitDetailsDTO();
        details.setDelayMillis(250L);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        ExplicitWaitAction action = assertInstanceOf(ExplicitWaitAction.class, result);

        assertEquals(dto.getLabel(), action.getLabel());
    }

    @DisplayName("Should map explicit wait action when mapping an action definition — next actions")
    @Test
    void fromDefinitionDTO_ShouldMapExplicitWaitAction_NextActions() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        ExplicitWaitDetailsDTO details = new ExplicitWaitDetailsDTO();
        details.setDelayMillis(250L);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        ExplicitWaitAction action = assertInstanceOf(ExplicitWaitAction.class, result);

        assertEquals(dto.getNextActions(), action.getNextActions());
    }

    @DisplayName("Should map explicit wait action when mapping an action definition — delay millis")
    @Test
    void fromDefinitionDTO_ShouldMapExplicitWaitAction_DelayMillis() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        ExplicitWaitDetailsDTO details = new ExplicitWaitDetailsDTO();
        details.setDelayMillis(250L);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        ExplicitWaitAction action = assertInstanceOf(ExplicitWaitAction.class, result);

        assertEquals(250L, action.getDelayMillis());
    }

    @DisplayName("Should map explicit wait action when mapping an action definition — position")
    @Test
    void fromDefinitionDTO_ShouldMapExplicitWaitAction_Position() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        ExplicitWaitDetailsDTO details = new ExplicitWaitDetailsDTO();
        details.setDelayMillis(250L);
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        ExplicitWaitAction action = assertInstanceOf(ExplicitWaitAction.class, result);

        assertEquals(mappedPosition, action.getPosition());
    }
}
