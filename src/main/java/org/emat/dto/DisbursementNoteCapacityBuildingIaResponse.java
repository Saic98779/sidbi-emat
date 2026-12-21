package org.emat.dto;

import tools.jackson.databind.annotation.JsonSerialize;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.emat.dto.serializer.PiiIdEncryptSerializer;
import org.emat.enums.Status;

/** DTO for Disbursement Note for Capacity Building of IA members response. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DisbursementNoteCapacityBuildingIaResponse {

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long id;

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long registrationId;

    private String registrationName;

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long eventId;

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long webinarId;

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long exposureVisitId;

    private BigDecimal disbursementSought;
    private String natureOfPayment;
    private List<InvoiceDto> invoices;
    private Boolean tdsApplicable;
    private String tdsNotApplicableReason;
    private BigDecimal amountRecommendedForDisbursement;
    private String accountCodeForPayment;
    private String gtCommentsOnEventOutcomeImpact;
    private String compliancePreDisbursementTerms;
    private Boolean recommendation;

    private Status status;
    private String remark;
    private LocalDate approvedDate;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
    private Boolean isActive;

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long currentStageId;

    private String currentStage;
    private String stageRemark;
}
