package org.emat.service;

import java.util.List;
import org.emat.dto.StageHistoryResponse;
import org.emat.dto.StageResponse;
import org.emat.entity.Stage;

public interface StageService {

    List<StageHistoryResponse> getStageHistoryByRegistrationId(Long registrationId);

    List<StageResponse> getAllStages();

    Stage getStageOrThrow(Long stageId);

    void updateStage(Long registrationId, Long stageId, String comment, String createdBy);
}
