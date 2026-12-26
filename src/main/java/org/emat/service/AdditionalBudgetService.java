package org.emat.service;

import java.util.List;
import org.emat.dto.AdditionalBudgetRequest;
import org.emat.dto.AdditionalBudgetResponse;
import org.emat.dto.StageUpdateRequest;

public interface AdditionalBudgetService {

    AdditionalBudgetResponse create(AdditionalBudgetRequest request);

    AdditionalBudgetResponse getById(Long id);

    List<AdditionalBudgetResponse> getAllByRegistrationId(Long registrationId);

    AdditionalBudgetResponse update(Long id, AdditionalBudgetRequest request);

    AdditionalBudgetResponse updateStage(Long id, StageUpdateRequest request);

    void delete(Long id);
}
