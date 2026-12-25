package org.emat.dto;

import java.math.BigDecimal;
import java.util.List;
import lombok.Data;
import org.emat.dto.serializer.PiiIdDecryptDeserializer;
import org.emat.dto.serializer.PiiIdEncryptSerializer;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonSerialize;

@Data
public class BseSalaryUpdateRequest {

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    @JsonDeserialize(using = PiiIdDecryptDeserializer.class)
    private Long bseId;

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    @JsonDeserialize(using = PiiIdDecryptDeserializer.class)
    private Long vendorId;

    private String salaryMonth;
    private String salaryYear;

    @JsonSerialize(contentUsing = PiiIdEncryptSerializer.class)
    @JsonDeserialize(contentUsing = PiiIdDecryptDeserializer.class)
    private List<Long> selectedBseIds;

    private BigDecimal disbursementSoughtIn;
    private String natureOfPayment;
    private List<InvoiceDto> invoices;
    private Boolean tdsApplicable;
    private String tdsNotApplicableReason;
    private String gstinNotApplicableReason;

    private String complianceTerms;
    private BigDecimal recommendedDisbursementAmount;
    private String accountCode;
    private Boolean recommendation;

    // Workflow
    private String status;
    private String createdBy;
    private String verifiedBy;
    private String approvedBy;

    // Monthly salary details
    private List<MonthlySalaryDetailsUpdateRequest> details;
}
