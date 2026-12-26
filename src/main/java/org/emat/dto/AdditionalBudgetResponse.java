package org.emat.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.emat.dto.serializer.PiiIdEncryptSerializer;
import tools.jackson.databind.annotation.JsonSerialize;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdditionalBudgetResponse {

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long id;

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long registrationId;

    private String industryAssociationName;
    private BigDecimal capexAdditionalAmount;
    private BigDecimal bseSalaryAdditionalAmount;
    private BigDecimal capacityBuildingAdditionalAmount;
    private String remarks;

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long currentStageId;

    private String currentStage;
    private String stageRemark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
}
