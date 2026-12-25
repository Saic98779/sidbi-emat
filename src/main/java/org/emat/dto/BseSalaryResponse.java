package org.emat.dto;

import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;
import lombok.Data;
import org.emat.dto.serializer.PiiIdEncryptSerializer;
import tools.jackson.databind.annotation.JsonSerialize;

@Data
@Builder
public class BseSalaryResponse {

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long id;

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long vendorId;

    private String manpowerAgencyName;

    private String salaryMonth;
    private String salaryYear;

    @JsonSerialize(contentUsing = PiiIdEncryptSerializer.class)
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

    private String status;
    private String createdBy;
    private String verifiedBy;
    private String approvedBy;

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long currentStageId;

    private String currentStage;
    private String stageRemark;

    private List<MonthlySalaryDetailsResponse> monthlySalaryDetails;
}
