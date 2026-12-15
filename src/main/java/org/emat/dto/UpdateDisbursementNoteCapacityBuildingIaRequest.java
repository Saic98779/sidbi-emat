package org.emat.dto;

import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonSerialize;
import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.emat.dto.serializer.PiiIdDecryptDeserializer;
import org.emat.dto.serializer.PiiIdEncryptSerializer;

/** DTO for updating an existing Disbursement Note for Capacity Building of IA members. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateDisbursementNoteCapacityBuildingIaRequest {

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    @JsonDeserialize(using = PiiIdDecryptDeserializer.class)
    private Long registrationId;

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    @JsonDeserialize(using = PiiIdDecryptDeserializer.class)
    private Long eventId;

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    @JsonDeserialize(using = PiiIdDecryptDeserializer.class)
    private Long webinarId;

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    @JsonDeserialize(using = PiiIdDecryptDeserializer.class)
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
}