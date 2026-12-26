package org.emat.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.emat.dto.AdditionalBudgetRequest;
import org.emat.dto.AdditionalBudgetResponse;
import org.emat.dto.StageUpdateRequest;
import org.emat.entity.AdditionalBudget;
import org.emat.entity.IndustryAssociationRegistration;
import org.emat.mapper.AdditionalBudgetMapper;
import org.emat.repository.AdditionalBudgetRepository;
import org.emat.service.AdditionalBudgetService;
import org.emat.service.StageService;
import org.emat.validator.AdditionalBudgetValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AdditionalBudgetServiceImpl implements AdditionalBudgetService {

    private final AdditionalBudgetRepository additionalBudgetRepository;
    private final AdditionalBudgetMapper additionalBudgetMapper;
    private final AdditionalBudgetValidator additionalBudgetValidator;
    private final StageService stageService;

    @Override
    public AdditionalBudgetResponse create(AdditionalBudgetRequest request) {
        IndustryAssociationRegistration registration =
                additionalBudgetValidator.getRegistrationOrThrow(request.getRegistrationId());
        AdditionalBudget entity = additionalBudgetMapper.toEntity(request, registration);
        return additionalBudgetMapper.toResponse(additionalBudgetRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public AdditionalBudgetResponse getById(Long id) {
        return additionalBudgetMapper.toResponse(additionalBudgetValidator.getByIdOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdditionalBudgetResponse> getAllByRegistrationId(Long registrationId) {
        additionalBudgetValidator.getRegistrationOrThrow(registrationId);
        return additionalBudgetRepository
                .findAllByRegistrationIdAndIsActiveTrueOrderByIdDesc(registrationId)
                .stream()
                .map(additionalBudgetMapper::toResponse)
                .toList();
    }

    @Override
    public AdditionalBudgetResponse update(Long id, AdditionalBudgetRequest request) {
        AdditionalBudget entity = additionalBudgetValidator.getByIdOrThrow(id);
        additionalBudgetMapper.applyUpdate(entity, request);
        return additionalBudgetMapper.toResponse(additionalBudgetRepository.save(entity));
    }

    @Override
    public AdditionalBudgetResponse updateStage(Long id, StageUpdateRequest request) {
        AdditionalBudget entity = additionalBudgetValidator.getByIdOrThrow(id);
        entity.setCurrentStage(stageService.getStageOrThrow(request.getStageId()));
        entity.setStageRemark(request.getStageRemark());
        return additionalBudgetMapper.toResponse(additionalBudgetRepository.save(entity));
    }

    @Override
    public void delete(Long id) {
        additionalBudgetRepository.delete(additionalBudgetValidator.getByIdOrThrow(id));
    }
}
