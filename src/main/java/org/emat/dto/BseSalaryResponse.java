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

    private BigDecimal disbursementSoughtIn;
    private String natureOfPayment;
    private List<InvoiceDto> invoices;

    private String complianceTerms;
    private BigDecimal recommendedDisbursementAmount;
    private String accountCode;
    private Boolean recommendation;

    private String status;
    private String createdBy;
    private String verifiedBy;
    private String approvedBy;

    private List<MonthlySalaryDetailsResponse> monthlySalaryDetails;
}
