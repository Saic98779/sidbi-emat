package org.emat.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import lombok.*;
import lombok.experimental.SuperBuilder;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "DISBURSEMENT_CAPEX")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class DisbursementCapex extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_DISBURSEMENT_CAPEX")
    @SequenceGenerator(
            name = "SEQ_DISBURSEMENT_CAPEX",
            sequenceName = "SEQ_DISBURSEMENT_CAPEX",
            allocationSize = 1)
    @Column(name = "ID", nullable = false, updatable = false)
    private Long id;

    // Industry Association Registration
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "REGISTRATION_ID", nullable = false)
    private IndustryAssociationRegistration registration;

   // Disbursement sought
    @Column(name = "DISBURSEMENT_SOUGHT", precision = 15, scale = 2)
    private BigDecimal disbursementSought;

    // Invoice Date
    @Column(name = "INVOICE_DATE")
    private LocalDate invoiceDate;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "DISBURSEMENT_CAPEX_IA_INVOICE",
            joinColumns = @JoinColumn(name = "NOTE_ID"))
    private List<Invoice> invoices;

    // Capex item attachments (uploaded file URLs / paths)
    @ElementCollection
    @CollectionTable(
            name = "DISBURSEMENT_CAPEX_ITEM_ATTACHMENT",
            joinColumns = @JoinColumn(name = "CAPEX_ID"))
    @OrderColumn(name = "ATTACHMENT_ORDER")
    @Column(name = "ATTACHMENT", length = 2050)
    private List<String> capexItemAttachments;

    // Nature of Payment
    @Column(name = "NATURE_OF_PAYMENT", length = 2500)
    private String natureOfPayment;

    // Compliance of Pre-disbursement Terms and Conditions
    @Column(name = "PRE_DISBURSEMENT_COMPLIANCE", length = 2500)
    private String preDisbursementCompliance;

    // GT Comments on CAPEX Verification in IA premises
    @Column(name = "GT_CAPEX_VERIFICATION_COMMENTS", length = 2500)
    private String gtCapexVerificationComments;

    // Amount Recommended for Disbursement
    @Column(name = "AMOUNT_RECOMMENDED_FOR_DISBURSEMENT", precision = 15, scale = 2)
    private BigDecimal amountRecommendedForDisbursement;

    // Account Code payment to be made
    @Column(name = "ACCOUNT_CODE", length = 125)
    private String accountCode;

    // Recommendation
    @Column(name = "RECOMMENDATION", length = 2500)
    private Boolean recommendation;

    @ManyToOne
    @JoinColumn(name = "current_stage_id")
    private Stage currentStage;

    @Column(name = "STAGE_REMARK")
    private String stageRemark;
}
