package org.emat.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BseIndustryAssociationResponse {

    private IndustryAssociationRegistrationResponse registration;
    private IndustryAssociationAppraisalResponse appraisal;
}
