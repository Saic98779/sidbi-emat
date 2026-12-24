package org.emat.dto;

import java.math.BigDecimal;
import lombok.Data;
import org.emat.dto.serializer.PiiIdDecryptDeserializer;
import org.emat.dto.serializer.PiiIdEncryptSerializer;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonSerialize;

@Data
public class MonthlySalaryDetailsUpdateRequest {

    /** ID of the saved row to update; leave out to add a new row. */
    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    @JsonDeserialize(using = PiiIdDecryptDeserializer.class)
    private Long id;

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    @JsonDeserialize(using = PiiIdDecryptDeserializer.class)
    private Long iaId;

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    @JsonDeserialize(using = PiiIdDecryptDeserializer.class)
    private Long bseId;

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
