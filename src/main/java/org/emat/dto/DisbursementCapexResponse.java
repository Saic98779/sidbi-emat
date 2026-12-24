package org.emat.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.*;
import org.emat.dto.serializer.PiiIdEncryptSerializer;
import tools.jackson.databind.annotation.JsonSerialize;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DisbursementCapexResponse {

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long id;

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long registrationId;

    private String industryAssociationName;

    private BigDecimal disbursementSought;
    private LocalDate invoiceDate;
    private List<InvoiceDto> invoices;
    private List<String> capexItemAttachments;
    private String natureOfPayment;
    private String preDisbursementCompliance;
    private String gtCapexVerificationComments;
    private BigDecimal amountRecommendedForDisbursement;
    private String accountCode;
    private Boolean recommendation;

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long currentStageId;

    private String currentStage;
    private String stageRemark;
}
