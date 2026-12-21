package org.emat.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;
import org.emat.dto.serializer.PiiIdEncryptSerializer;
import tools.jackson.databind.annotation.JsonSerialize;

@Data
@Builder
public class MonthlySalaryDetailsResponse {

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long id;

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long bseId;

    private String bseName;
    private String manpowerAgencyName;
    private String salaryMonth;
    private Integer salaryYear;
    private Integer workingDays;
    private BigDecimal pf;
    private BigDecimal deductionAmount;
    private BigDecimal additionalAmount;
    private String additionalAmountReason;
    private BigDecimal paymentToBse;
    private BigDecimal monthlySalary;
    private String stageRemark;
}
