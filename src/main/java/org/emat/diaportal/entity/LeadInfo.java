package org.emat.diaportal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Maps ONLINEAPPLUAT.LEAD_INFO.
 *
 * <p>Audit trigger {@code AUD_LEAD_INFO} writes INSERT/UPDATE/DELETE rows to {@code LEAD_INFO_AUD}
 * (an UPDATE writes two audit rows: UO and UN); the audit table is intentionally not mapped.
 * Inserts also fire {@code TR_INSRT_ONLINE_LEAD_FROM_SIDBI}, which copies the lead into {@code
 * LEADS_FROM_SIDBI}.
 */
@Entity
@Table(name = "LEAD_INFO")
@Getter
@Setter
@NoArgsConstructor
public class LeadInfo {

    // TODO: confirm the ID sequence name, then add @GeneratedValue/@SequenceGenerator
    //       (allocationSize = 1) as in EventDetails.
    @Id
    @Column(name = "LEAD_ID", nullable = false)
    private Long leadId;

    @Column(name = "ENTITY_NAME", length = 200)
    private String entityName;

    @Column(name = "PAN", nullable = false, unique = true, length = 20)
    private String pan;

    /**
     * Stored in lakhs. Trigger {@code TR_INSRT_ONLINE_LEAD_FROM_SIDBI} multiplies this value by
     * 100000 when copying the lead into {@code LEADS_FROM_SIDBI}.
     */
    @Column(name = "LOAN_AMOUNT", nullable = false)
    private BigDecimal loanAmount;

    @Column(name = "LOAN_TYPE", nullable = false, length = 50)
    private String loanType;

    @Column(name = "CUSTOMER_TYPE", length = 20)
    private String customerType;

    @Column(name = "ITR_FILING", length = 2)
    private String itrFiling;

    @Column(name = "BANK_STATEMENT", length = 2)
    private String bankStatement;

    @Column(name = "GST_REGIME", length = 2)
    private String gstRegime;

    @Column(name = "MOBILE_NO", nullable = false, length = 20)
    private String mobileNo;

    @Column(name = "EMAIL_ID", nullable = false, unique = true, length = 200)
    private String emailId;

    @Column(name = "OFFICE_ADDRESS", length = 500)
    private String officeAddress;

    @Column(name = "CITY", length = 20)
    private String city;

    @Column(name = "STATE", length = 20)
    private String state;

    @Column(name = "PINCODE")
    private Long pincode;

    @Column(name = "DATE_OF_INCORP")
    private LocalDate dateOfIncorp;

    /** Column name is spelled APPLICATION_FILLING_BY in the database. */
    @Column(name = "APPLICATION_FILLING_BY", length = 20)
    private String applicationFiledBy;

    @Column(name = "BRANCH_NAME", length = 50)
    private String branchName;

    @Column(name = "CUSTOMER_CONSENT", length = 2)
    private String customerConsent;

    @Column(name = "LEAD_STATUS", length = 20)
    private String leadStatus;

    /**
     * Sensitive value; must never be returned in API responses or logged, and must only be exposed
     * through dedicated DTOs.
     */
    @Column(name = "OTP", length = 7)
    private String otp;

    @Column(name = "INCORRECT_OTP_COUNT")
    private Long incorrectOtpCount;

    /**
     * Logical reference to {@code PARTNER_MASTER.PARTNER_ID}. No foreign key constraint exists in
     * the database, so this is stored as a plain identifier rather than a JPA association.
     */
    @Column(name = "PARTNER_ID", nullable = false)
    private Long partnerId;

    @Column(name = "UPDATED_BY", length = 50)
    private String updatedBy;

    @Column(name = "UPDATED_DATE")
    private LocalDateTime updatedDate;

    @Column(name = "ONLINE_APPLICATION_ID")
    private Long onlineApplicationId;

    @Column(name = "CREATED_DATE")
    private LocalDateTime createdDate;

    /** Column name is spelled INWARDNUMBER in the database. */
    @Column(name = "INWARDNUMBER", length = 50)
    private String inwardNumber;

    @Column(name = "PROPOSAL_STATUS", length = 100)
    private String proposalStatus;

    /**
     * Defaults to "N" in the database; initialised here because Hibernate sends NULL explicitly on
     * insert, which bypasses the Oracle DEFAULT.
     */
    @Column(name = "GREEN_FLAG", length = 1)
    private String greenFlag = "N";

    @Column(name = "LEAD_TYPE", length = 100)
    private String leadType;

    @Column(name = "SOLAR_PROJECT_TYPE", length = 100)
    private String solarProjectType;

    @Column(name = "CAPACITY_KW")
    private BigDecimal capacityKw;

    @Column(name = "SENT_TO_LMS_FLAG", length = 1)
    private String sentToLmsFlag;

    @Column(name = "OLD_ONLINE_APPLICATION_ID")
    private Long oldOnlineApplicationId;

    @Column(name = "DIA_MASTER_USER", length = 100)
    private String diaMasterUser;

    @Column(name = "DELINK_FLAG", length = 1)
    private String delinkFlag;
}
