package org.emat.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IndustryAssociationGrantProposalResponse {

    private BigDecimal grantProposedSalary;
    private BigDecimal grantProposedCapex;
    private BigDecimal grantProposedCapacityBuilding;
}
