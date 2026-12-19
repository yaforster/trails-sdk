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

class ActionDownloadDefinitionMapperTest {

    private final ElementDatabaseService elementDatabaseService = Mockito.mock(ElementDatabaseService.class);
    private final PositionMapper positionMapper = Mockito.mock(PositionMapper.class);
    private final ValueComputationInstructionMapper instructionMapper = Mockito.mock(
            ValueComputationInstructionMapper.class);
    private final ActionDetailsMapper detailsMapper = new ActionDetailsMapper(positionMapper, instructionMapper,
            ActionDetailsMappers.all());

    @DisplayName("Should map downloaded file check action when mapping an action definition — action id")
    @Test
    void fromDefinitionDTO_ShouldMapDownloadedFileCheckAction_ActionId() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        DownloadedFileCheckDetailsDTO details = new DownloadedFileCheckDetailsDTO();
        details.setFileName("report.pdf");
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        CheckDownloadedFileAction action = assertInstanceOf(CheckDownloadedFileAction.class, result);

        assertEquals(dto.getReferenceID(), action.getActionID());
    }

    @DisplayName("Should map downloaded file check action when mapping an action definition — label")
    @Test
    void fromDefinitionDTO_ShouldMapDownloadedFileCheckAction_Label() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        DownloadedFileCheckDetailsDTO details = new DownloadedFileCheckDetailsDTO();
        details.setFileName("report.pdf");
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        CheckDownloadedFileAction action = assertInstanceOf(CheckDownloadedFileAction.class, result);

        assertEquals(dto.getLabel(), action.getLabel());
    }

    @DisplayName("Should map downloaded file check action when mapping an action definition — next actions")
    @Test
    void fromDefinitionDTO_ShouldMapDownloadedFileCheckAction_NextActions() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        DownloadedFileCheckDetailsDTO details = new DownloadedFileCheckDetailsDTO();
        details.setFileName("report.pdf");
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        CheckDownloadedFileAction action = assertInstanceOf(CheckDownloadedFileAction.class, result);

        assertEquals(dto.getNextActions(), action.getNextActions());
    }

    @DisplayName("Should map downloaded file check action when mapping an action definition — file name")
    @Test
    void fromDefinitionDTO_ShouldMapDownloadedFileCheckAction_FileName() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        DownloadedFileCheckDetailsDTO details = new DownloadedFileCheckDetailsDTO();
        details.setFileName("report.pdf");
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        CheckDownloadedFileAction action = assertInstanceOf(CheckDownloadedFileAction.class, result);

        assertEquals("report.pdf", action.getFileName());
    }

    @DisplayName("Should map downloaded file check action when mapping an action definition — position")
    @Test
    void fromDefinitionDTO_ShouldMapDownloadedFileCheckAction_Position() {
        PositionDTO positionDTO = new PositionDTO().xCoordinate(BigDecimal.ONE)
                                                   .yCoordinate(BigDecimal.TEN);
        Position mappedPosition = new Position(BigDecimal.ONE, BigDecimal.TEN);
        DownloadedFileCheckDetailsDTO details = new DownloadedFileCheckDetailsDTO();
        details.setFileName("report.pdf");
        ActionDefinitionDTO dto = new ActionDefinitionDTO().referenceID(99L)
                                                           .label("label")
                                                           .nextActions(List.of(1L, 2L))
                                                           .position(positionDTO)
                                                           .details(details);
        when(positionMapper.fromDTO(positionDTO)).thenReturn(mappedPosition);
        ActionElementReferences references = new ActionElementReferences(Map.of(), Map.of());
        Action result = detailsMapper.fromDTO(dto, references);
        CheckDownloadedFileAction action = assertInstanceOf(CheckDownloadedFileAction.class, result);

        assertEquals(mappedPosition, action.getPosition());
    }
}
