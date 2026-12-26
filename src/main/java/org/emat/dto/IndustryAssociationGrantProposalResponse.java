package org.emat.dto;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IndustryAssociationGrantProposalResponse {

    // Original sanctioned amounts from appraisal
    private BigDecimal grantProposedSalary;
    private BigDecimal grantProposedCapex;
    private BigDecimal grantProposedCapacityBuilding;

    /** Sum of grantProposedCapex + grantProposedCapacityBuilding + grantProposedSalary. */
    private BigDecimal sanctionAmount;

    // Aggregated additional budget amounts (sum across all additional budget records for this IA)
    private BigDecimal additionalCapexAmount;
    private BigDecimal additionalBseSalaryAmount;
    private BigDecimal additionalCapacityBuildingAmount;

    /** Sum of all additional amounts. */
    private BigDecimal totalAdditionalAmount;

    /** sanctionAmount + totalAdditionalAmount. */
    private BigDecimal totalBudget;

    /** grantProposedCapex + additionalCapexAmount. */
    private BigDecimal totalCapex;

    /** grantProposedSalary + additionalBseSalaryAmount. */
    private BigDecimal totalSalary;

    /** grantProposedCapacityBuilding + additionalCapacityBuildingAmount. */
    private BigDecimal totalCapacityBuilding;

    /** History of all additional budget records for this IA, ordered newest first. */
    private List<AdditionalBudgetResponse> additionalBudgets;
}
