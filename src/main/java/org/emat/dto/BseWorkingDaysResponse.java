package org.emat.dto;

import lombok.Builder;
import lombok.Data;
import org.emat.dto.serializer.PiiIdEncryptSerializer;
import tools.jackson.databind.annotation.JsonSerialize;

/** Field names match {@link MonthlySalaryDetailsRequest}, which the agency submits afterwards. */
@Data
@Builder
public class BseWorkingDaysResponse {

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long bseId;

    private String bseName;
    private String salaryMonth;
    private Integer salaryYear;
    private Integer workingDays;
}
