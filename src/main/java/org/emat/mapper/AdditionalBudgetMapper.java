package org.emat.mapper;

import org.emat.dto.AdditionalBudgetRequest;
import org.emat.dto.AdditionalBudgetResponse;
import org.emat.entity.AdditionalBudget;
import org.emat.entity.IndustryAssociationRegistration;
import org.springframework.stereotype.Component;

@Component
public class AdditionalBudgetMapper {

    public AdditionalBudget toEntity(
            AdditionalBudgetRequest request, IndustryAssociationRegistration registration) {
        return AdditionalBudget.builder()
                .registration(registration)
                .capexAdditionalAmount(request.getCapexAdditionalAmount())
                .bseSalaryAdditionalAmount(request.getBseSalaryAdditionalAmount())
                .capacityBuildingAdditionalAmount(request.getCapacityBuildingAdditionalAmount())
                .remarks(request.getRemarks())
                .build();
    }

    public void applyUpdate(AdditionalBudget entity, AdditionalBudgetRequest request) {
        entity.setCapexAdditionalAmount(request.getCapexAdditionalAmount());
        entity.setBseSalaryAdditionalAmount(request.getBseSalaryAdditionalAmount());
        entity.setCapacityBuildingAdditionalAmount(request.getCapacityBuildingAdditionalAmount());
        entity.setRemarks(request.getRemarks());
    }

    public AdditionalBudgetResponse toResponse(AdditionalBudget entity) {
        return AdditionalBudgetResponse.builder()
                .id(entity.getId())
                .registrationId(
                        entity.getRegistration() != null ? entity.getRegistration().getId() : null)
                .industryAssociationName(
                        entity.getRegistration() != null
                                ? entity.getRegistration().getIndustryAssociationName()
                                : null)
                .capexAdditionalAmount(entity.getCapexAdditionalAmount())
                .bseSalaryAdditionalAmount(entity.getBseSalaryAdditionalAmount())
                .capacityBuildingAdditionalAmount(entity.getCapacityBuildingAdditionalAmount())
                .remarks(entity.getRemarks())
                .currentStageId(StageLabels.idOf(entity.getCurrentStage()))
                .currentStage(StageLabels.labelOf(entity.getCurrentStage()))
                .stageRemark(entity.getStageRemark())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .createdBy(entity.getCreatedBy())
                .updatedBy(entity.getUpdatedBy())
                .build();
    }
}
