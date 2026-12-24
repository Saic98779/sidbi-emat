package org.emat.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.*;
import org.emat.dto.serializer.PiiIdDecryptDeserializer;
import org.emat.dto.serializer.PiiIdEncryptSerializer;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonSerialize;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DisbursementCapexRequest {

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    @JsonDeserialize(using = PiiIdDecryptDeserializer.class)
    private Long id;

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    @JsonDeserialize(using = PiiIdDecryptDeserializer.class)
    private Long registrationId;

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
}
