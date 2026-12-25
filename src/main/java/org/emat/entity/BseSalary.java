package org.emat.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "BSE_SALARY")
public class BseSalary extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_BSE_SALARY")
    @SequenceGenerator(name = "SEQ_BSE_SALARY", sequenceName = "SEQ_BSE_SALARY", allocationSize = 1)
    @Column(name = "ID")
    private Long id;

    //manpower agency
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "VENDOR_ID")
    private Vendor vendor;

    @Column(name = "SALARY_MONTH")
    private String salaryMonth;

    @Column(name = "SALARY_YEAR")
    private String salaryYear;

    @ElementCollection
    @CollectionTable(name = "BSE_SALARY_SELECTED_BSE", joinColumns = @JoinColumn(name = "BSE_SALARY_ID"))
    @Column(name = "BSE_ID")
    private List<Long> selectedBseIds = new ArrayList<>();

    @OneToMany(mappedBy = "bseSalary", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MonthlySalaryDetails> monthlySalaryDetails = new ArrayList<>();

    @Column(name = "DISBURSEMENT_SOUGHT_IN")
    private BigDecimal disbursementSoughtIn;

    @Column(name = "NATURE_OF_PAYMENT", length = 2500)
    private String natureOfPayment;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "DISBURSEMENT_BSE_SALARY_IA_INVOICE",
            joinColumns = @JoinColumn(name = "NOTE_ID"))
    private List<Invoice> invoices;

    @Column(name = "TDS_APPLICABLE")
    private Boolean tdsApplicable;

    @Column(name = "TDS_NOT_APPLICABLE_REASON", length = 2500)
    private String tdsNotApplicableReason;

    @Column(name = "GSTIN_NOT_APPLICABLE_REASON", length = 2500)
    private String gstinNotApplicableReason;

    @Column(name = "COMPLIANCE_TERMS", length = 2500)
    private String complianceTerms;

    @Column(name = "ACCOUNT_CODE")
    private String accountCode;
    //---------------------------------------------------------------------------
    @Column(name = "RECOMMENDED_DISBURSEMENT_AMOUNT")
    private BigDecimal recommendedDisbursementAmount;

    @Column(name = "RECOMMENDATION", length = 2500)
    private Boolean recommendation;

    // Workflow
    @Column(name = "STATUS")
    private String status;

    @Column(name = "CREATED_BY")
    private String createdBy;

    @Column(name = "VERIFIED_BY")
    private String verifiedBy;

    @Column(name = "APPROVED_BY")
    private String approvedBy;

    @ManyToOne
    @JoinColumn(name = "current_stage_id")
    private Stage currentStage;

    @Column(name = "STAGE_REMARK")
    private String stageRemark;
}
