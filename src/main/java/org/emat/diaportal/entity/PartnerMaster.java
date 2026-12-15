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
 * Maps ONLINEAPPLUAT.PARTNER_MASTER.
 *
 * <p>Audit trigger {@code AUD_PARTNER_MASTER} writes INSERT/UPDATE/DELETE rows to {@code
 * PARTNER_MASTER_AUD} (an UPDATE writes two audit rows: UO and UN); the audit table is
 * intentionally not mapped. AFTER INSERT trigger {@code TRG_AI_PARTNER_MASTER_REF} copies PP/RP/TPE
 * registrations into {@code OA_PARTNER_MASTER_REF}. Disabled trigger {@code T_UPD_RP_STATUS} may
 * rewrite REG_TYPE from RP to RP_DIV.
 */
@Entity
@Table(name = "PARTNER_MASTER")
@Getter
@Setter
@NoArgsConstructor
public class PartnerMaster {

    // TODO: confirm the ID sequence name, then add @GeneratedValue/@SequenceGenerator
    //       (allocationSize = 1) as in EventDetails.
    @Id
    @Column(name = "PARTNER_ID", nullable = false)
    private Long partnerId;

    @Column(name = "LOGIN_ID", nullable = false, unique = true, length = 200)
    private String loginId;

    @Column(name = "PARTNER_NAME", length = 200)
    private String partnerName;

    /**
     * Sensitive value; must never be returned in API responses or logged, and must only be exposed
     * through dedicated DTOs.
     */
    @Column(name = "PASSWORD", length = 255)
    private String password;

    @Column(name = "LAST_LOGIN")
    private LocalDateTime lastLogin;

    @Column(name = "USER_ACTIVE", length = 1)
    private String userActive;

    @Column(name = "FIRST_TIME_LOGIN", length = 3)
    private String firstTimeLogin;

    @Column(name = "INCORRECT_PASS_COUNT")
    private Long incorrectPassCount;

    @Column(name = "PARTNER_MOBILE_NO", nullable = false, length = 20)
    private String partnerMobileNo;

    /**
     * Sensitive value; must never be returned in API responses or logged, and must only be exposed
     * through dedicated DTOs.
     */
    @Column(name = "OTP", length = 7)
    private String otp;

    @Column(name = "INCORRECT_OTP_COUNT")
    private Long incorrectOtpCount;

    @Column(name = "PAN", nullable = false, unique = true, length = 20)
    private String pan;

    @Column(name = "KEY_PERSON", length = 100)
    private String keyPerson;

    @Column(name = "PARTNER_ADDRESS", length = 200)
    private String partnerAddress;

    @Column(name = "CITY", length = 100)
    private String city;

    @Column(name = "STATE", length = 100)
    private String state;

    @Column(name = "PINCODE")
    private Long pincode;

    @Column(name = "UPDATED_BY", length = 50)
    private String updatedBy;

    @Column(name = "UPDATED_DATE")
    private LocalDateTime updatedDate;

    @Column(name = "MAIL_HIT_CURRENT_DATE", length = 20)
    private String mailHitCurrentDate;

    @Column(name = "MAIL_HIT_COUNT")
    private Long mailHitCount;

    @Column(name = "TPE_TYPE", length = 20)
    private String tpeType;

    @Column(name = "ENTITY_CATEGORY", length = 50)
    private String entityCategory;

    @Column(name = "CREATED_DATE")
    private LocalDateTime createdDate;

    /**
     * Sensitive value; must never be returned in API responses or logged, and must only be exposed
     * through dedicated DTOs.
     */
    @Column(name = "SALT_KEY", length = 255)
    private String saltKey;

    /**
     * Registration type: RP (Referral), TPE (Facilitator/consultant), PP (Industry
     * Association/promo), RP_DIV (referral partner division, set by disabled trigger {@code
     * T_UPD_RP_STATUS}).
     */
    @Column(name = "REG_TYPE", length = 20)
    private String regType;

    /**
     * Defaults to 0 in the database; initialised here because Hibernate sends NULL explicitly on
     * insert, which bypasses the Oracle DEFAULT.
     */
    @Column(name = "PARTNER_REF_ID")
    private Long partnerRefId = 0L;

    /**
     * Logical reference to {@code EMPANELLED_TPE_MSTR.ETM_ENTITY_ID}. No foreign key constraint
     * exists in the database, so this is stored as a plain identifier rather than a JPA association.
     * 0 means "no empanelled entity". Defaults to 0 in the database; initialised here because
     * Hibernate sends NULL explicitly on insert, which bypasses the Oracle DEFAULT.
     */
    @Column(name = "ETM_ENTITY_ID")
    private Long etmEntityId = 0L;

    @Column(name = "RES_OTP_COUNT")
    private Long resOtpCount;

    @Column(name = "RESEND_OTP_DATE")
    private LocalDateTime resendOtpDate;

    /** Column name is spelled INCRPOFBMO in the database. */
    @Column(name = "INCRPOFBMO")
    private LocalDate bmoIncorporationDate;

    @Column(name = "GST_BMO", length = 50)
    private String gstBmo;

    @Column(name = "LANDLINE_NO")
    private Long landlineNo;

    @Column(name = "WEBSITE_BMO", length = 255)
    private String websiteBmo;

    @Column(name = "EMAIL_KEYPERSN_NO", length = 100)
    private String emailKeyPersonNo;

    /** Column name is spelled PRESENSE_BMO in the database. */
    @Column(name = "PRESENSE_BMO", length = 100)
    private String bmoPresence;

    @Column(name = "NO_OTHR_STATES")
    private Long noOtherStates;

    @Column(name = "CLUSTERS", length = 200)
    private String clusters;

    @Column(name = "ASS_OTHER_CLUSTERS", length = 200)
    private String associatedOtherClusters;

    @Column(name = "NO_MSME_MEM_BMO")
    private Long noMsmeMemberBmo;

    @Column(name = "OWN_OFC", length = 100)
    private String ownOffice;

    /** Column name is spelled DATE_SNTNUNDER_PROMO in the database. */
    @Column(name = "DATE_SNTNUNDER_PROMO")
    private LocalDate promoSanctionDate;

    /** Column name is spelled AMNT_GRNTUBDER_PROMO in the database. */
    @Column(name = "AMNT_GRNTUBDER_PROMO")
    private BigDecimal promoAmountGranted;

    /** Column name is spelled AGRTMNT_WITH_SIDBI in the database. */
    @Column(name = "AGRTMNT_WITH_SIDBI")
    private LocalDate sidbiAgreementDate;

    @Column(name = "LOGIN_STATUS", length = 2)
    private String loginStatus;

    @Column(name = "LOGIN_TIME", length = 20)
    private String loginTime;

    @Column(name = "DIA_MASTER_USER", length = 100)
    private String diaMasterUser;

    @Column(name = "EXPIRY_DATE")
    private LocalDate expiryDate;

    @Column(name = "EV_USER", length = 5)
    private String evUser;
}
