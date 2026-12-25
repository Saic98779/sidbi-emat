package org.emat.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.emat.dto.DisbursementNoteCapacityBuildingIaOfficialsResponse;
import org.emat.dto.StageUpdateRequest;
import org.emat.entity.DisbursementNoteCapacityBuildingIaOfficials;
import org.emat.entity.Stage;
import org.emat.exception.EntityNotFoundException;
import org.emat.mapper.DisbursementNoteCapacityBuildingIaOfficialsMapper;
import org.emat.repository.DisbursementNoteCapacityBuildingIaOfficialsRepository;
import org.emat.service.StageService;
import org.emat.validator.DisbursementNoteCapacityBuildingIaOfficialsValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DisbursementNoteCapacityBuildingIaOfficialsServiceImplTest {

    private final DisbursementNoteCapacityBuildingIaOfficialsRepository repository =
            mock(DisbursementNoteCapacityBuildingIaOfficialsRepository.class);
    private final DisbursementNoteCapacityBuildingIaOfficialsValidator validator =
            mock(DisbursementNoteCapacityBuildingIaOfficialsValidator.class);
    private final StageService stageService = mock(StageService.class);
    private final DisbursementNoteCapacityBuildingIaOfficialsServiceImpl service =
            new DisbursementNoteCapacityBuildingIaOfficialsServiceImpl(
                    repository,
                    new DisbursementNoteCapacityBuildingIaOfficialsMapper(),
                    validator,
                    stageService);

    private final DisbursementNoteCapacityBuildingIaOfficials note =
            new DisbursementNoteCapacityBuildingIaOfficials();

    @BeforeEach
    void setUp() {
        note.setId(1L);
        when(validator.getByIdOrThrow(1L)).thenReturn(note);
        when(repository.save(note)).thenReturn(note);
    }

    @Test
    void updateStageSavesAndReturnsStageAndRemark() {
        when(stageService.getStageOrThrow(5L)).thenReturn(new Stage(5L, "PMU", "REVIEW"));

        DisbursementNoteCapacityBuildingIaOfficialsResponse response =
                service.updateStage(1L, request(5L, "Looks fine"));

        verify(repository).save(note);
        assertEquals(5L, response.getCurrentStageId());
        assertEquals("PMU.REVIEW", response.getCurrentStage());
        assertEquals("Looks fine", response.getStageRemark());
    }

    @Test
    void unknownStageLeavesNoteUnchanged() {
        when(stageService.getStageOrThrow(99L)).thenThrow(new EntityNotFoundException("no stage"));

        assertThrows(
                EntityNotFoundException.class, () -> service.updateStage(1L, request(99L, "x")));
        assertNull(note.getCurrentStage());
        verify(repository, never()).save(any());
    }

    @Test
    void noteWithoutStageIsStillReadable() {
        DisbursementNoteCapacityBuildingIaOfficialsResponse response = service.getById(1L);

        assertNull(response.getCurrentStageId());
        assertNull(response.getCurrentStage());
    }

    private static StageUpdateRequest request(Long stageId, String remark) {
        StageUpdateRequest request = new StageUpdateRequest();
        request.setStageId(stageId);
        request.setStageRemark(remark);
        return request;
    }
}
