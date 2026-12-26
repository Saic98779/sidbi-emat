package org.emat.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * Entity representing an additional budget allocation for an Industry Association.
 * One IA can have many additional budget records (one-to-many).
 * Each record tracks the history of budget additions.
 */
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "IA_ADDITIONAL_BUDGET")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class AdditionalBudget extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_IA_ADDITIONAL_BUDGET")
    @SequenceGenerator(
            name = "SEQ_IA_ADDITIONAL_BUDGET",
            sequenceName = "SEQ_IA_ADDITIONAL_BUDGET",
            allocationSize = 1)
    @Column(name = "ID", nullable = false, updatable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "REGISTRATION_ID", nullable = false)
    private IndustryAssociationRegistration registration;

    @Column(name = "CAPEX_ADDITIONAL_AMOUNT", precision = 15, scale = 2)
    private BigDecimal capexAdditionalAmount;

    @Column(name = "BSE_SALARY_ADDITIONAL_AMOUNT", precision = 15, scale = 2)
    private BigDecimal bseSalaryAdditionalAmount;

    @Column(name = "CAPACITY_BUILDING_ADDITIONAL_AMOUNT", precision = 15, scale = 2)
    private BigDecimal capacityBuildingAdditionalAmount;

    @Column(name = "REMARKS", length = 2500)
    private String remarks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CURRENT_STAGE_ID")
    private Stage currentStage;

    @Column(name = "STAGE_REMARK", length = 255)
    private String stageRemark;
}
