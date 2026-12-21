package org.emat.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "MONTHLY_SALARY_DETAIL")
public class MonthlySalaryDetails extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_MONTHLY_SALARY_DETAIL")
    @SequenceGenerator(
            name = "SEQ_MONTHLY_SALARY_DETAIL",
            sequenceName = "SEQ_MONTHLY_SALARY_DETAIL",
            allocationSize = 1)
    @Column(name = "ID")
    private Long id;

    // BSE Recommendation relation
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "BSE_ID")
    private IndustryAssociationBseRecommendation bse;

    // Parent BSE Salary
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "BSE_SALARY_ID", nullable = false)
    private BseSalary bseSalary;

    @Column(name = "SALARY_MONTH")
    private String salaryMonth;

    @Column(name = "SALARY_YEAR")
    private Integer salaryYear;

    @Column(name = "WORKING_DAYS")
    private Integer workingDays;

    //Provident Fund
    @Column(name = "PF")
    private BigDecimal pf;

    @Column(name = "DEDUCTION_AMOUNT")
    private BigDecimal deductionAmount;

    @Column(name = "ADDITIONAL_AMOUNT")
    private BigDecimal additionalAmount;

    @Column(name = "ADDITIONAL_AMOUNT_REASON", length = 1250)
    private String additionalAmountReason;

    @Column(name = "PAYMENT_TO_BSE")
    private BigDecimal paymentToBse;

    //net salary
    @Column(name = "MONTHLY_SALARY")
    private BigDecimal monthlySalary;

    @Column(name = "STAGE_REMARK")
    private String stageRemark;

}
