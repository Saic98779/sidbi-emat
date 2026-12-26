package org.emat.dto;

import tools.jackson.databind.annotation.JsonSerialize;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.emat.dto.AdditionalBudgetResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.emat.dto.serializer.PiiIdEncryptSerializer;
import org.emat.dto.serializer.PiiStringEncryptSerializer;
import org.emat.entity.IndustryAssociationAppraisal;

/** DTO for Industry Association Appraisal response. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IndustryAssociationAppraisalResponse {

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long id;

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long registrationId;

    private String registrationName;
    private String sidbiBranch;
    private String sidbiBranchName;

    // Due Diligence
    private String cibilReportReferenceNo;
    private LocalDate cibilReportDate;
    private String cibilRanking;
    private String cibilRemarks;
    private String ngoDarpanNumber;
    private Boolean nabardBlacklisted;
    private String smartReportReferenceNo;
    private LocalDate smartReportDate;
    private String smartReportRemarks;
    private Boolean webSearchVerified;
    private String webSearchDocument;

    // Beneficial Owners
    private String beneficialOwnerCibilRemarks;
    private String beneficialOwnerSmartRemarks;

    // Infrastructure
    private String majorSourcesOfIncome;
    private String activitiesLastYear;

    // MANPOWER_AGENCY Details
    private String formalizationComments;
    private String referralArrangementComments;
    private Boolean referralArrangementReady;
    private String bseReadinessComments;
    private Boolean bseReadinessReady;
    private List<IndustryAssociationAppraisal.SectorDetail> sectors;
    private LocalDate financialYear;
    private String financingScope;
    private BigDecimal financingScopeCrore;
    private String projectLocation;

    // Cluster Expert
    private String clusterExpertComments;

    // Budget
    private BigDecimal budgetAllocated;
    private BigDecimal utilizedAmount;
    private BigDecimal availableBudget;

    // Terms
    private List<String> termsAndConditions;
    private List<AnnexureVResponse> annexureVList;
    private List<AnnexureVIResponse> annexureVIList;

    // DoP
    private LocalDate dopDate;

    // Recommendation
    private String recommendation;
    private String recommendationRemarks;

    // SIDBE Approval
    private Boolean isSidbeApproved;

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long sidbeApprovedByUserId;
    private String sidbeApprovedByUsername;

    // Audit Fields
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
    private Boolean isActive;

    // Apex Holder Information (KYC)
    private String apexHolderName;
    private String apexHolderDesignation;

    @JsonSerialize(using = PiiStringEncryptSerializer.class)
    private String apexHolderMobile;

    @JsonSerialize(using = PiiStringEncryptSerializer.class)
    private String apexHolderEmail;

    private String addressProofType;
    private String addressProof;
    private String idProofType;
    private String idProof;

    // Nodal Contact Information
    private String nodalName;
    private String nodalDesignation;

    @JsonSerialize(using = PiiStringEncryptSerializer.class)
    private String nodalMobile;

    @JsonSerialize(using = PiiStringEncryptSerializer.class)
    private String nodalEmail;

    // Cluster Details
    private Boolean mappedWithCluster;
    private String clusterName;
    private Boolean mappedWithImportantDistrict;
    private Integer districtMsmeCount;

    // Existing Infrastructure
    private Boolean activeMembersAbove200;
    private Integer activeMembersCount;

    // Documentation and Justification
    private String justification;
    private String approvalLetter;
    private Integer msmeCountWithoutTraders;

    // Infrastructure & Services
    private Boolean memberDirectoryAvailable;
    private String buildingType;
    private Boolean declarationSigned;
    private String electricityBill;
    private String telephoneBill;
    private Boolean itInfrastructureAvailable;
    private String infrastructureType;
    private Boolean secretariatStaffAvailable;
    private String secretariatStaffDetail;
    private String pennalApprovalLetter;
    private Boolean websiteAvailable;
    private String websiteUrl;
    private Boolean paidServicesAvailable;
    private Boolean adverseRemarksAvailable;
    private String adverseRemarks;
    private String webReport;

    // Willingness & Output
    private String willingnessComments;
    private Boolean workedWithSidbiBefore;

    // Grant Details
    private BigDecimal grantProposedCapex;
    private BigDecimal grantProposedSalary;
    private BigDecimal grantProposedCapacityBuilding;
    private String grantDetails;

    // Additional Budget summary (aggregated across all additional budget records for this IA)
    private BigDecimal additionalCapexAmount;
    private BigDecimal additionalBseSalaryAmount;
    private BigDecimal additionalCapacityBuildingAmount;
    private BigDecimal totalCapex;
    private BigDecimal totalSalary;
    private BigDecimal totalCapacityBuilding;
    private List<AdditionalBudgetResponse> additionalBudgets;

    // Envisaged Outputs, Outcomes, and Impacts
    private String envisagedOutput;
    private String envisagedOutcome;
    private String envisagedImpact;

    private String holderCibilReferenceNo;
    private LocalDate holderCibilDate;
    private String holderCibilScore;
    private String holderCibilRemarks;
    private String holderCibilFile;

    private Boolean holderSmartAvailable;
    private LocalDate holderSmartDate;
    private String holderSmartRemarks;

    private String beneficialOwnerCibilReferenceNo;
    private LocalDate beneficialOwnerCibilDate;
    private String beneficialOwnerCibilRanking;
    private String beneficialOwnerCibilFile;

    private Boolean beneficialOwnerSmartAvailable;
    private LocalDate beneficialOwnerSmartDate;

    private String paidServicesDetails;

    private Boolean smartReportAvailable;

    private String ngoDarpanFile;

    private String nabardBlacklistFile;

    private String sanctionMarking;
    private String dopReference;
    private String committeeComments;
}
