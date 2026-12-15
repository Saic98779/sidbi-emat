package org.emat.diaportal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Maps ONLINEAPPLUAT.EMPANELLED_TPE_MSTR.
 *
 * <p>Audit trigger {@code AUD_EMPANELLED_TPE_MSTR} writes INSERT/UPDATE/DELETE rows to
 * {@code EMPANELLED_TPE_MSTR_AUD} (an UPDATE writes two audit rows: UO and UN); the audit table is
 * intentionally not mapped.
 */
@Entity
@Table(name = "EMPANELLED_TPE_MSTR")
@Getter
@Setter
@NoArgsConstructor
public class EmpanelledTpeMaster {

    // TODO: confirm the ID sequence name, then add @GeneratedValue/@SequenceGenerator
    //       (allocationSize = 1) as in EventDetails.
    @Id
    @Column(name = "ETM_ENTITY_ID")
    private Long entityId;

    @Column(name = "ETM_PAN_NO", length = 10)
    private String panNo;

    @Column(name = "ETM_NAME", length = 100)
    private String name;

    @Column(name = "ETM_MOBILE", length = 10)
    private String mobile;

    @Column(name = "ETM_EMAIL", length = 100)
    private String email;

    @Column(name = "ETM_SIDBI_BRANCH_CD", length = 3)
    private String sidbiBranchCode;

    @Column(name = "ETM_SIDBI_BRANCH_NAME", length = 100)
    private String sidbiBranchName;

    /**
     * Defaults to "N" in the database; initialised here because Hibernate sends NULL explicitly on
     * insert, which bypasses the Oracle DEFAULT.
     */
    @Column(name = "MAIL_SENT_FLAG", length = 1)
    private String mailSentFlag = "N";

    @Column(name = "VERTICAL_NAME", length = 20)
    private String verticalName;

    /**
     * Defaults to "N" in the database; initialised here because Hibernate sends NULL explicitly on
     * insert, which bypasses the Oracle DEFAULT.
     */
    @Column(name = "ADMIN_ENABLE", length = 1)
    private String adminEnable = "N";

    /**
     * Defaults to "V" in the database; initialised here because Hibernate sends NULL explicitly on
     * insert, which bypasses the Oracle DEFAULT.
     */
    @Column(name = "RP_PAYOUT_TERMS", length = 1)
    private String rpPayoutTerms = "V";

    @Column(name = "RP_UPFRONT_PERCENT")
    private BigDecimal rpUpfrontPercent;

    /**
     * Defaults to "N" in the database; initialised here because Hibernate sends NULL explicitly on
     * insert, which bypasses the Oracle DEFAULT.
     */
    @Column(name = "RP_AUTO_ACCEPT_FLAG", length = 1)
    private String rpAutoAcceptFlag = "N";

    @Column(name = "RRB_MAX_LOAN_AMOUNT")
    private BigDecimal rrbMaxLoanAmount;

    @Column(name = "RRB_LOAN_SHARE_PERCENT_OF_SIDBI")
    private BigDecimal rrbLoanSharePercentOfSidbi;

    @Column(name = "RRB_INT_RATE_APPLICABLE_FLAG", length = 20)
    private String rrbIntRateApplicableFlag;

    @Column(name = "ACTIVE_FLAG", length = 1)
    private String activeFlag;

    @Column(name = "ETM_SIDBI_MIS_BR_CD", length = 10)
    private String sidbiMisBranchCode;

    /**
     * Overwritten by trigger {@code TRG_EMPANELLED_TPE_MSTR_INSERT} on insert (set to {@code
     * TRUNC(SYSDATE)}). Mapped as {@code updatable = false}; the in-memory value is not reliable
     * until the entity is re-read.
     */
    @Column(name = "CREATED_DATE", updatable = false)
    private LocalDate createdDate;

    @Column(name = "EXPIRY_DATE")
    private LocalDate expiryDate;
}
