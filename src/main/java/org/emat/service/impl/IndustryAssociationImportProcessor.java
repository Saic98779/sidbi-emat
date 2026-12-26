package org.emat.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.emat.dto.IndustryAssociationImportRowResult;
import org.emat.entity.ActionPlan;
import org.emat.entity.ActionPlanActivity;
import org.emat.entity.EligibilityMatrix;
import org.emat.entity.IndustryAssociationAppraisal;
import org.emat.entity.IndustryAssociationRegistration;
import org.emat.entity.Stage;
import org.emat.entity.StageHistory;
import org.emat.entity.SustainabilityMatrix;
import org.emat.enums.Status;
import org.emat.repository.ActionPlanRepository;
import org.emat.repository.EligibilityMatrixRepository;
import org.emat.repository.IndustryAssociationAppraisalRepository;
import org.emat.repository.IndustryAssociationRegistrationRepository;
import org.emat.repository.StageHistoryRepository;
import org.emat.repository.StageRepository;
import org.emat.repository.SustainabilityMatrixRepository;
import org.emat.validator.IndustryAssociationRegistrationValidator;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Processes a single Excel row during IA bulk import. Each call runs in its own
 * REQUIRES_NEW transaction so that one row's failure does not roll back others.
 *
 * <p>Column layout (0-indexed):
 * <ul>
 *   <li>0–48   : Registration fields</li>
 *   <li>49–70  : Eligibility Matrix (22 yes/no)</li>
 *   <li>71–90  : Appraisal fields</li>
 *   <li>91–115 : Sustainability Matrix (22 yes/no + 3 action-plan texts)</li>
 *   <li>116–139: Action Plan activities (3 × 8 columns)</li>
 * </ul>
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class IndustryAssociationImportProcessor {

    // -----------------------------------------------------------------------
    // Stage constants
    // -----------------------------------------------------------------------
    private static final long   IA_CREATED_STAGE_ID         = 1L;
    private static final String IN_PRINCIPLE_IA_SUBMISSION  = "IN_PRINCIPLE_APPROVAL_OF_IA_SUBMISSION";
    private static final String IN_PRINCIPLE_SDE_APPROVAL   = "IN_PRINCIPLE_APPROVAL_OF_SDE_APPROVAL";
    private static final String SUSTAINABILITY_MATRIX_STAGE = "SUSTAINABILITY_MATRIX";
    private static final String SM_SUBMITTED_SUB_STAGE      = "SUSTAINABILITY_MATRIX_SUBMITTED";
    private static final String ACTION_PLAN_STAGE           = "ACTION_PLAN";
    private static final String CLUSTER_EXPERT_APPROVED     = "CLUSTER_EXPERT_APPROVED";
    private static final String SM_AP_COMPLETED             = "SUSTAINABILITY_MATRIX_AND_ACTION_PLAN_COMPLETED";
    private static final String IMPORT_ACTOR                = "import";

    // -----------------------------------------------------------------------
    // Registration columns (0–48)
    // -----------------------------------------------------------------------
    static final int COL_STATE                   = 0;
    static final int COL_IA_NAME                 = 1;
    static final int COL_PAN_NO                  = 2;
    static final int COL_EMAIL                   = 3;
    static final int COL_CONSTITUTION_TYPE       = 4;
    static final int COL_CONSTITUTION_OTHER      = 5;
    static final int COL_INCORPORATION_DATE      = 6;
    static final int COL_IA_TYPE                 = 7;
    static final int COL_DISTRICT                = 8;
    static final int COL_PINCODE                 = 9;
    static final int COL_ADDRESS                 = 10;
    static final int COL_APEX_NAME               = 11;
    static final int COL_APEX_DESIGNATION        = 12;
    static final int COL_APEX_MOBILE             = 13;
    static final int COL_APEX_EMAIL              = 14;
    static final int COL_ADDRESS_PROOF_TYPE      = 15;
    static final int COL_ID_PROOF_TYPE           = 16;
    static final int COL_NODAL_NAME              = 17;
    static final int COL_NODAL_DESIGNATION       = 18;
    static final int COL_NODAL_MOBILE            = 19;
    static final int COL_NODAL_EMAIL             = 20;
    static final int COL_MAPPED_CLUSTER          = 21;
    static final int COL_CLUSTER_NAME            = 22;
    static final int COL_MAPPED_IMP_DISTRICT     = 23;
    static final int COL_DISTRICT_MSME_COUNT     = 24;
    static final int COL_ACTIVE_MEMBERS_200      = 25;
    static final int COL_ACTIVE_MEMBERS_COUNT    = 26;
    static final int COL_MSME_COUNT_NO_TRADERS   = 27;
    static final int COL_MEMBER_DIR_AVAILABLE    = 28;
    static final int COL_BUILDING_TYPE           = 29;
    static final int COL_DECLARATION_SIGNED      = 30;
    static final int COL_IT_INFRA                = 31;
    static final int COL_INFRA_TYPE              = 32;
    static final int COL_SECRETARIAT_STAFF_AVAIL = 33;
    static final int COL_WEBSITE_AVAILABLE       = 34;
    static final int COL_WEBSITE_URL             = 35;
    static final int COL_PAID_SERVICES           = 36;
    static final int COL_PAID_SERVICES_DETAILS   = 37;
    static final int COL_ADVERSE_REMARKS_AVAIL   = 38;
    static final int COL_ADVERSE_REMARKS         = 39;
    static final int COL_JUSTIFICATION           = 40;
    static final int COL_SELECTION_CRITERIA      = 41;
    static final int COL_WILLINGNESS_COMMENTS    = 42;
    static final int COL_WORKED_WITH_SIDBI       = 43;
    static final int COL_GRANT_PROPOSED          = 44;
    static final int COL_GRANT_DETAILS           = 45;
    static final int COL_ENVISAGED_OUTPUT        = 46;
    static final int COL_ENVISAGED_OUTCOME       = 47;
    static final int COL_ENVISAGED_IMPACT        = 48;

    // -----------------------------------------------------------------------
    // Eligibility Matrix columns (49–70)
    // -----------------------------------------------------------------------
    static final int COL_EM_ACTIVE_MEMBERS_200             = 49;
    static final int COL_EM_ACTIVE_MSMES                   = 50;
    static final int COL_EM_MEMBERSHIP_FEES_BELOW30        = 51;
    static final int COL_EM_BUSINESS_WITHIN_CLUSTER        = 52;
    static final int COL_EM_HANDICRAFT_ARTISANAL           = 53;
    static final int COL_EM_SOCIO_ECONOMIC_IMPACT          = 54;
    static final int COL_EM_SMALL_SECTOR_SUSTAINABLE       = 55;
    static final int COL_EM_REQUIRES_INSTITUTIONAL_SUPPORT = 56;
    static final int COL_EM_ADEQUATE_INFRASTRUCTURE        = 57;
    static final int COL_EM_CONDUCTS_FAIRS_INDIA           = 58;
    static final int COL_EM_PARTNERS_GOVT_EDP              = 59;
    static final int COL_EM_PAID_STAFF_AVAILABLE           = 60;
    static final int COL_EM_INTERNATIONAL_TRADE_FAIRS      = 61;
    static final int COL_EM_EARNS_RENTALS                  = 62;
    static final int COL_EM_OFFICE_BEARERS_MEETING         = 63;
    static final int COL_EM_APPLICATION_VOLUME_250CR       = 64;
    static final int COL_EM_CREDIT_FACILITIES              = 65;
    static final int COL_EM_GOVT_SCHEMES_PPP               = 66;
    static final int COL_EM_SUPPORTS_GST_DUTY              = 67;
    static final int COL_EM_GOVT_FINANCIAL_CONVERGENCE     = 68;
    static final int COL_EM_MEMBER_DIR_ADVERTISED          = 69;
    static final int COL_EM_SUPPORTS_GI_ACT                = 70;

    // -----------------------------------------------------------------------
    // Appraisal columns (71–90)
    // -----------------------------------------------------------------------
    static final int COL_AP_NABARD_BLACKLISTED          = 71;
    static final int COL_AP_CIBIL_RANKING               = 72;
    static final int COL_AP_CIBIL_REMARKS               = 73;
    static final int COL_AP_NGO_DARPAN_NUMBER           = 74;
    static final int COL_AP_MAJOR_SOURCES_INCOME        = 75;
    static final int COL_AP_ACTIVITIES_LAST_YEAR        = 76;
    static final int COL_AP_FORMALIZATION_COMMENTS      = 77;
    static final int COL_AP_REFERRAL_ARRANGEMENT_READY  = 78;
    static final int COL_AP_BSE_READINESS_READY         = 79;
    static final int COL_AP_FINANCING_SCOPE             = 80;
    static final int COL_AP_FINANCING_SCOPE_CRORE       = 81;
    static final int COL_AP_PROJECT_LOCATION            = 82;
    static final int COL_AP_CLUSTER_EXPERT_COMMENTS     = 83;
    static final int COL_AP_GRANT_PROPOSED_SALARY       = 84;
    static final int COL_AP_GRANT_PROPOSED_CAPEX        = 85;
    static final int COL_AP_GRANT_PROPOSED_CB           = 86;
    static final int COL_AP_RECOMMENDATION              = 87;
    static final int COL_AP_RECOMMENDATION_REMARKS      = 88;
    static final int COL_AP_BUDGET_ALLOCATED            = 89;
    static final int COL_AP_DOP_DATE                    = 90;

    // -----------------------------------------------------------------------
    // Sustainability Matrix columns (91–115)
    // -----------------------------------------------------------------------
    static final int COL_SM_ACTIVE_GOVERNING_BODY        = 91;
    static final int COL_SM_ELECTION                     = 92;
    static final int COL_SM_COMMITTEES                   = 93;
    static final int COL_SM_DOCUMENTED_POLICIES          = 94;
    static final int COL_SM_ATTENDANCE                   = 95;
    static final int COL_SM_AGM                          = 96;
    static final int COL_SM_ACTIVE_PAYING_MEMBERS        = 97;
    static final int COL_SM_RETENTION_RATE               = 98;
    static final int COL_SM_OWN_SOURCE_REVENUE           = 99;
    static final int COL_SM_ANNUAL_REVENUE_THRESHOLD     = 100;
    static final int COL_SM_PROGRAM_SERVICE_OFFERED      = 101;
    static final int COL_SM_WEBSITE                      = 102;
    static final int COL_SM_CRM                          = 103;
    static final int COL_SM_DIGITAL_MEMBER_DB            = 104;
    static final int COL_SM_SOCIAL_MEDIA                 = 105;
    static final int COL_SM_GOVERNMENT                   = 106;
    static final int COL_SM_BANKS                        = 107;
    static final int COL_SM_SIDBI                        = 108;
    static final int COL_SM_ACADEMIA                     = 109;
    static final int COL_SM_CORPORATES                   = 110;
    static final int COL_SM_DEDICATED_STAFF              = 111;
    static final int COL_SM_OPERATIONAL_PROCESSES        = 112;
    static final int COL_SM_ACTION_PLAN_1                = 113;
    static final int COL_SM_ACTION_PLAN_2                = 114;
    static final int COL_SM_ACTION_PLAN_3                = 115;

    // -----------------------------------------------------------------------
    // Action Plan Activity columns: 3 activities × 8 columns (116–139)
    // -----------------------------------------------------------------------
    private static final int AP_ACT_STRIDE = 8; // columns per activity
    static final int COL_ACT1_NAME          = 116;
    static final int COL_ACT1_MONTH         = 117;
    static final int COL_ACT1_TOTAL_COST    = 118;
    static final int COL_ACT1_PCT_SIDBI     = 119;
    static final int COL_ACT1_PCT_IA        = 120;
    static final int COL_ACT1_EXP_MEMBERS   = 121;
    static final int COL_ACT1_EXP_OUTPUT    = 122;
    static final int COL_ACT1_TSP           = 123;
    // Activity 2: 124–131, Activity 3: 132–139

    // -----------------------------------------------------------------------
    // Repositories
    // -----------------------------------------------------------------------
    private final IndustryAssociationRegistrationRepository registrationRepository;
    private final EligibilityMatrixRepository               eligibilityMatrixRepository;
    private final IndustryAssociationAppraisalRepository    appraisalRepository;
    private final SustainabilityMatrixRepository            sustainabilityMatrixRepository;
    private final ActionPlanRepository                      actionPlanRepository;
    private final IndustryAssociationRegistrationValidator  registrationValidator;
    private final StageRepository                           stageRepository;
    private final StageHistoryRepository                    stageHistoryRepository;

    // -----------------------------------------------------------------------
    // Main entry point – one row, one REQUIRES_NEW transaction
    // -----------------------------------------------------------------------

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public IndustryAssociationImportRowResult processRow(Row row, int displayRowNum) {
        String iaName = getCellStringValue(row, COL_IA_NAME);
        log.info("Import row {}: IA='{}' — parsing", displayRowNum, iaName);

        List<String> errors = new ArrayList<>();
        IndustryAssociationRegistration registration = parseRegistration(row, errors);

        if (!errors.isEmpty()) {
            log.warn("Row {} validation failed: {}", displayRowNum, errors);
            return failed(displayRowNum, iaName, errors);
        }

        try {
            registrationValidator.validateCreateRequest(toCreateRequest(registration));

            IndustryAssociationRegistration saved = registrationRepository.save(registration);
            log.info("Row {}: registration saved, ID={}", displayRowNum, saved.getId());
            applyStageById(saved, IA_CREATED_STAGE_ID, "Bulk imported - registration created");

            // ---- Eligibility Matrix (optional) ----
            EligibilityMatrix em = parseEligibilityMatrix(row, saved);
            if (em != null) {
                eligibilityMatrixRepository.save(em);
                log.info("Row {}: eligibility matrix saved for reg ID={}", displayRowNum, saved.getId());
                applyStageByName(saved, IN_PRINCIPLE_IA_SUBMISSION,
                        "Bulk imported - EM submitted, in-principle submission auto-applied");
                applyStageByName(saved, IN_PRINCIPLE_SDE_APPROVAL,
                        "Bulk imported - in-principle SDE approval auto-approved");
            }

            // ---- Appraisal (optional) ----
            IndustryAssociationAppraisal appraisal = parseAppraisal(row, saved);
            if (appraisal != null) {
                appraisalRepository.save(appraisal);
                log.info("Row {}: appraisal saved for reg ID={}", displayRowNum, saved.getId());
            }

            // ---- Sustainability Matrix (optional, requires appraisal) ----
            boolean smSaved = false;
            if (appraisal != null) {
                SustainabilityMatrix sm = parseSustainabilityMatrix(row, appraisal);
                if (sm != null) {
                    sustainabilityMatrixRepository.save(sm);
                    log.info("Row {}: sustainability matrix saved for reg ID={}", displayRowNum, saved.getId());
                    applyStageByNameAndSubStage(saved, SUSTAINABILITY_MATRIX_STAGE, SM_SUBMITTED_SUB_STAGE,
                            "Bulk imported - sustainability matrix submitted auto-applied");
                    smSaved = true;
                }
            }

            // ---- Action Plan + Activities (optional) ----
            boolean apSaved = false;
            ActionPlan actionPlan = parseActionPlan(row, saved);
            if (actionPlan != null) {
                actionPlanRepository.save(actionPlan);
                log.info("Row {}: action plan saved for reg ID={}", displayRowNum, saved.getId());
                applyStageByNameAndSubStage(saved, ACTION_PLAN_STAGE, CLUSTER_EXPERT_APPROVED,
                        "Bulk imported - action plan cluster-expert approval auto-applied");
                apSaved = true;
            }

            // ---- Auto-complete when both SM and AP are done ----
            if (smSaved && apSaved) {
                applyStageByName(saved, SM_AP_COMPLETED,
                        "Bulk imported - sustainability matrix & action plan completed");
                log.info("Row {}: SM+AP completed stage applied for reg ID={}", displayRowNum, saved.getId());
            }

            return IndustryAssociationImportRowResult.builder()
                    .rowNumber(displayRowNum)
                    .industryAssociationName(saved.getIndustryAssociationName())
                    .status("SUCCESS")
                    .registrationId(saved.getId())
                    .errors(List.of())
                    .build();

        } catch (Exception ex) {
            log.error("Row {} failed: {}", displayRowNum, ex.getMessage(), ex);
            return failed(displayRowNum, iaName,
                    List.of(ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName()));
        }
    }

    // -----------------------------------------------------------------------
    // Stage helpers – synchronous within REQUIRES_NEW txn
    // -----------------------------------------------------------------------

    private void applyStageById(IndustryAssociationRegistration reg, long stageId, String comment) {
        stageRepository.findById(stageId).ifPresentOrElse(
                stage -> persistStage(reg, stage, comment),
                () -> log.warn("Stage ID {} not found — skipping for reg ID={}", stageId, reg.getId()));
    }

    private void applyStageByName(IndustryAssociationRegistration reg, String stageName, String comment) {
        stageRepository.findFirstByStageIgnoreCase(stageName).ifPresentOrElse(
                stage -> persistStage(reg, stage, comment),
                () -> log.warn("Stage '{}' not found — skipping for reg ID={}", stageName, reg.getId()));
    }

    private void applyStageByNameAndSubStage(IndustryAssociationRegistration reg,
                                              String stageName, String subStage, String comment) {
        stageRepository.findFirstByStageIgnoreCaseAndSubStageIgnoreCase(stageName, subStage)
                .ifPresentOrElse(
                        stage -> persistStage(reg, stage, comment),
                        () -> log.warn("Stage '{}/{}' not found — skipping for reg ID={}",
                                stageName, subStage, reg.getId()));
    }

    private void persistStage(IndustryAssociationRegistration reg, Stage stage, String comment) {
        reg.setCurrentStage(stage);
        registrationRepository.save(reg);
        stageHistoryRepository.save(StageHistory.builder()
                .registration(reg)
                .stage(stage.getStage())
                .subStage(stage.getSubStage())
                .time(LocalDateTime.now())
                .createdBy(IMPORT_ACTOR)
                .comment(comment)
                .build());
        log.debug("Stage '{}/{}' applied to reg ID={}", stage.getStage(), stage.getSubStage(), reg.getId());
    }

    // -----------------------------------------------------------------------
    // Registration parser (cols 0–48)
    // -----------------------------------------------------------------------

    private IndustryAssociationRegistration parseRegistration(Row row, List<String> errors) {
        String state  = getCellStringValue(row, COL_STATE);
        String iaName = getCellStringValue(row, COL_IA_NAME);

        if (state == null  || state.isBlank())  errors.add("'State' is required");
        if (iaName == null || iaName.isBlank()) errors.add("'IA Name' is required");
        if (!errors.isEmpty()) return null;

        IndustryAssociationRegistration reg = new IndustryAssociationRegistration();
        reg.setState(state);
        reg.setIndustryAssociationName(iaName);
        reg.setPanNo(getCellStringValue(row, COL_PAN_NO));
        reg.setEmail(getCellStringValue(row, COL_EMAIL));
        reg.setConstitutionType(getCellStringValue(row, COL_CONSTITUTION_TYPE));
        reg.setConstitutionOther(getCellStringValue(row, COL_CONSTITUTION_OTHER));
        reg.setIaType(getCellStringValue(row, COL_IA_TYPE));
        reg.setDistrict(getCellStringValue(row, COL_DISTRICT));
        reg.setPincode(getCellStringValue(row, COL_PINCODE));
        reg.setAddress(getCellStringValue(row, COL_ADDRESS));
        reg.setApexHolderName(getCellStringValue(row, COL_APEX_NAME));
        reg.setApexHolderDesignation(getCellStringValue(row, COL_APEX_DESIGNATION));
        reg.setApexHolderMobile(getCellStringValue(row, COL_APEX_MOBILE));
        reg.setApexHolderEmail(getCellStringValue(row, COL_APEX_EMAIL));
        reg.setAddressProofType(getCellStringValue(row, COL_ADDRESS_PROOF_TYPE));
        reg.setIdProofType(getCellStringValue(row, COL_ID_PROOF_TYPE));
        reg.setNodalName(getCellStringValue(row, COL_NODAL_NAME));
        reg.setNodalDesignation(getCellStringValue(row, COL_NODAL_DESIGNATION));
        reg.setNodalMobile(getCellStringValue(row, COL_NODAL_MOBILE));
        reg.setNodalEmail(getCellStringValue(row, COL_NODAL_EMAIL));
        reg.setMappedWithCluster(parseBooleanCell(row, COL_MAPPED_CLUSTER));
        reg.setClusterName(getCellStringValue(row, COL_CLUSTER_NAME));
        reg.setMappedWithImportantDistrict(parseBooleanCell(row, COL_MAPPED_IMP_DISTRICT));
        reg.setDistrictMsmeCount(parseIntCell(row, COL_DISTRICT_MSME_COUNT));
        reg.setActiveMembersAbove200(parseBooleanCell(row, COL_ACTIVE_MEMBERS_200));
        reg.setActiveMembersCount(parseIntCell(row, COL_ACTIVE_MEMBERS_COUNT));
        reg.setMsmeCountWithoutTraders(parseIntCell(row, COL_MSME_COUNT_NO_TRADERS));
        reg.setMemberDirectoryAvailable(parseBooleanCell(row, COL_MEMBER_DIR_AVAILABLE));
        reg.setBuildingType(getCellStringValue(row, COL_BUILDING_TYPE));
        reg.setDeclarationSigned(parseBooleanCell(row, COL_DECLARATION_SIGNED));
        reg.setItInfrastructureAvailable(parseBooleanCell(row, COL_IT_INFRA));
        reg.setInfrastructureType(getCellStringValue(row, COL_INFRA_TYPE));
        reg.setSecretariatStaffAvailable(parseBooleanCell(row, COL_SECRETARIAT_STAFF_AVAIL));
        reg.setWebsiteAvailable(parseBooleanCell(row, COL_WEBSITE_AVAILABLE));
        reg.setWebsiteUrl(getCellStringValue(row, COL_WEBSITE_URL));
        reg.setPaidServicesAvailable(parseBooleanCell(row, COL_PAID_SERVICES));
        reg.setPaidServicesDetails(getCellStringValue(row, COL_PAID_SERVICES_DETAILS));
        reg.setAdverseRemarksAvailable(parseBooleanCell(row, COL_ADVERSE_REMARKS_AVAIL));
        reg.setAdverseRemarks(getCellStringValue(row, COL_ADVERSE_REMARKS));
        reg.setJustification(getCellStringValue(row, COL_JUSTIFICATION));
        reg.setSelectionCriteria(getCellStringValue(row, COL_SELECTION_CRITERIA));
        reg.setWillingnessComments(getCellStringValue(row, COL_WILLINGNESS_COMMENTS));
        reg.setWorkedWithSidbiBefore(parseBooleanCell(row, COL_WORKED_WITH_SIDBI));
        reg.setGrantDetails(getCellStringValue(row, COL_GRANT_DETAILS));
        reg.setEnvisagedOutput(getCellStringValue(row, COL_ENVISAGED_OUTPUT));
        reg.setEnvisagedOutcome(getCellStringValue(row, COL_ENVISAGED_OUTCOME));
        reg.setEnvisagedImpact(getCellStringValue(row, COL_ENVISAGED_IMPACT));

        String dateStr = getCellStringValue(row, COL_INCORPORATION_DATE);
        if (dateStr != null && !dateStr.isBlank()) {
            try {
                reg.setIncorporationDate(LocalDate.parse(dateStr.trim()));
            } catch (DateTimeParseException ex) {
                errors.add("'Incorporation Date' must be YYYY-MM-DD, got: " + dateStr);
            }
        }

        reg.setGrantProposed(parseBigDecimalCell(row, COL_GRANT_PROPOSED, errors));
        return errors.isEmpty() ? reg : null;
    }

    // -----------------------------------------------------------------------
    // Eligibility Matrix parser (cols 49–70) — returns null if all blank
    // -----------------------------------------------------------------------

    private EligibilityMatrix parseEligibilityMatrix(Row row, IndustryAssociationRegistration saved) {
        Boolean[] vals = {
            parseBooleanCell(row, COL_EM_ACTIVE_MEMBERS_200),
            parseBooleanCell(row, COL_EM_ACTIVE_MSMES),
            parseBooleanCell(row, COL_EM_MEMBERSHIP_FEES_BELOW30),
            parseBooleanCell(row, COL_EM_BUSINESS_WITHIN_CLUSTER),
            parseBooleanCell(row, COL_EM_HANDICRAFT_ARTISANAL),
            parseBooleanCell(row, COL_EM_SOCIO_ECONOMIC_IMPACT),
            parseBooleanCell(row, COL_EM_SMALL_SECTOR_SUSTAINABLE),
            parseBooleanCell(row, COL_EM_REQUIRES_INSTITUTIONAL_SUPPORT),
            parseBooleanCell(row, COL_EM_ADEQUATE_INFRASTRUCTURE),
            parseBooleanCell(row, COL_EM_CONDUCTS_FAIRS_INDIA),
            parseBooleanCell(row, COL_EM_PARTNERS_GOVT_EDP),
            parseBooleanCell(row, COL_EM_PAID_STAFF_AVAILABLE),
            parseBooleanCell(row, COL_EM_INTERNATIONAL_TRADE_FAIRS),
            parseBooleanCell(row, COL_EM_EARNS_RENTALS),
            parseBooleanCell(row, COL_EM_OFFICE_BEARERS_MEETING),
            parseBooleanCell(row, COL_EM_APPLICATION_VOLUME_250CR),
            parseBooleanCell(row, COL_EM_CREDIT_FACILITIES),
            parseBooleanCell(row, COL_EM_GOVT_SCHEMES_PPP),
            parseBooleanCell(row, COL_EM_SUPPORTS_GST_DUTY),
            parseBooleanCell(row, COL_EM_GOVT_FINANCIAL_CONVERGENCE),
            parseBooleanCell(row, COL_EM_MEMBER_DIR_ADVERTISED),
            parseBooleanCell(row, COL_EM_SUPPORTS_GI_ACT),
        };
        if (allNull(vals)) return null;

        int score = 0;
        for (Boolean v : vals) if (Boolean.TRUE.equals(v)) score++;

        EligibilityMatrix em = new EligibilityMatrix();
        em.setRegistration(saved);
        em.setActiveMembers200(vals[0]);
        em.setActiveMsmes(vals[1]);
        em.setMembershipFeesBelow30(vals[2]);
        em.setBusinessWithinCluster(vals[3]);
        em.setHandicraftArtisanal10Percent(vals[4]);
        em.setSocioEconomicDevelopmentalImpact(vals[5]);
        em.setSmallSectorFocussedSustainableGrowth(vals[6]);
        em.setRequiresInstitutionalSupport(vals[7]);
        em.setAdequateInfrastructure(vals[8]);
        em.setConductsFairsInIndia(vals[9]);
        em.setPartnersGovtEdpSkillDevelopment(vals[10]);
        em.setPaidStaffAvailable(vals[11]);
        em.setConductsInternationalTradeFairs(vals[12]);
        em.setEarnsRentalsFromInfrastructure(vals[13]);
        em.setIaOfficeBearersMeetingConfirmed(vals[14]);
        em.setApplicationVolume250Cr(vals[15]);
        em.setProvidesCreditFacilities(vals[16]);
        em.setUtilisesGovtSchemesPpp(vals[17]);
        em.setSupportsGstCapitalGoodsDuty(vals[18]);
        em.setSupportsGovtFinancialConvergence(vals[19]);
        em.setMemberDirectoryAdvertised(vals[20]);
        em.setSupportsGiAct(vals[21]);
        em.setTotalScore(score);
        return em;
    }

    // -----------------------------------------------------------------------
    // Appraisal parser (cols 71–90) — returns null if all blank
    // Auto-copies duplicate fields from registration; sets isSidbeApproved=true
    // -----------------------------------------------------------------------

    private IndustryAssociationAppraisal parseAppraisal(Row row,
                                                         IndustryAssociationRegistration reg) {
        // Check if any appraisal-specific column is filled
        boolean anyFilled = false;
        for (int c = COL_AP_NABARD_BLACKLISTED; c <= COL_AP_DOP_DATE; c++) {
            if (getCellStringValue(row, c) != null) { anyFilled = true; break; }
        }
        if (!anyFilled) return null;

        IndustryAssociationAppraisal a = new IndustryAssociationAppraisal();
        a.setRegistration(reg);

        // Copy fields shared with registration
        a.setApexHolderName(reg.getApexHolderName());
        a.setApexHolderDesignation(reg.getApexHolderDesignation());
        a.setApexHolderMobile(reg.getApexHolderMobile());
        a.setApexHolderEmail(reg.getApexHolderEmail());
        a.setAddressProofType(reg.getAddressProofType());
        a.setIdProofType(reg.getIdProofType());
        a.setNodalName(reg.getNodalName());
        a.setNodalDesignation(reg.getNodalDesignation());
        a.setNodalMobile(reg.getNodalMobile());
        a.setNodalEmail(reg.getNodalEmail());
        a.setMappedWithCluster(reg.getMappedWithCluster());
        a.setClusterName(reg.getClusterName());
        a.setMappedWithImportantDistrict(reg.getMappedWithImportantDistrict());
        a.setDistrictMsmeCount(reg.getDistrictMsmeCount());
        a.setActiveMembersAbove200(reg.getActiveMembersAbove200());
        a.setActiveMembersCount(reg.getActiveMembersCount());
        a.setMsmeCountWithoutTraders(reg.getMsmeCountWithoutTraders());
        a.setMemberDirectoryAvailable(reg.getMemberDirectoryAvailable());
        a.setBuildingType(reg.getBuildingType());
        a.setDeclarationSigned(reg.getDeclarationSigned());
        a.setItInfrastructureAvailable(reg.getItInfrastructureAvailable());
        a.setInfrastructureType(reg.getInfrastructureType());
        a.setSecretariatStaffAvailable(reg.getSecretariatStaffAvailable());
        a.setWebsiteAvailable(reg.getWebsiteAvailable());
        a.setWebsiteUrl(reg.getWebsiteUrl());
        a.setPaidServicesAvailable(reg.getPaidServicesAvailable());
        a.setAdverseRemarksAvailable(reg.getAdverseRemarksAvailable());
        a.setAdverseRemarks(reg.getAdverseRemarks());
        a.setWillingnessComments(reg.getWillingnessComments());
        a.setWorkedWithSidbiBefore(reg.getWorkedWithSidbiBefore());
        a.setJustification(reg.getJustification());
        a.setEnvisagedOutput(reg.getEnvisagedOutput());
        a.setEnvisagedOutcome(reg.getEnvisagedOutcome());

        // Appraisal-specific fields from Excel
        a.setNabardBlacklisted(parseBooleanCell(row, COL_AP_NABARD_BLACKLISTED));
        a.setCibilRanking(getCellStringValue(row, COL_AP_CIBIL_RANKING));
        a.setCibilRemarks(getCellStringValue(row, COL_AP_CIBIL_REMARKS));
        a.setNgoDarpanNumber(getCellStringValue(row, COL_AP_NGO_DARPAN_NUMBER));
        a.setMajorSourcesOfIncome(getCellStringValue(row, COL_AP_MAJOR_SOURCES_INCOME));
        a.setActivitiesLastYear(getCellStringValue(row, COL_AP_ACTIVITIES_LAST_YEAR));
        a.setFormalizationComments(getCellStringValue(row, COL_AP_FORMALIZATION_COMMENTS));
        a.setReferralArrangementReady(parseBooleanCell(row, COL_AP_REFERRAL_ARRANGEMENT_READY));
        a.setBseReadinessReady(parseBooleanCell(row, COL_AP_BSE_READINESS_READY));
        a.setFinancingScope(getCellStringValue(row, COL_AP_FINANCING_SCOPE));
        a.setFinancingScopeCrore(parseBigDecimalSilent(row, COL_AP_FINANCING_SCOPE_CRORE));
        a.setProjectLocation(getCellStringValue(row, COL_AP_PROJECT_LOCATION));
        a.setClusterExpertComments(getCellStringValue(row, COL_AP_CLUSTER_EXPERT_COMMENTS));
        a.setGrantProposedSalary(parseBigDecimalSilent(row, COL_AP_GRANT_PROPOSED_SALARY));
        a.setGrantProposedCapex(parseBigDecimalSilent(row, COL_AP_GRANT_PROPOSED_CAPEX));
        a.setGrantProposedCapacityBuilding(parseBigDecimalSilent(row, COL_AP_GRANT_PROPOSED_CB));
        a.setRecommendation(getCellStringValue(row, COL_AP_RECOMMENDATION));
        a.setRecommendationRemarks(getCellStringValue(row, COL_AP_RECOMMENDATION_REMARKS));
        a.setBudgetAllocated(parseBigDecimalSilent(row, COL_AP_BUDGET_ALLOCATED));

        String dopDateStr = getCellStringValue(row, COL_AP_DOP_DATE);
        if (dopDateStr != null && !dopDateStr.isBlank()) {
            try { a.setDopDate(LocalDate.parse(dopDateStr.trim())); }
            catch (DateTimeParseException e) { log.warn("Invalid dopDate '{}' — skipped", dopDateStr); }
        }

        // Auto-approve SIDBI appraisal — skips manual approval step
        a.setIsSidbeApproved(true);

        return a;
    }

    // -----------------------------------------------------------------------
    // Sustainability Matrix parser (cols 91–115) — returns null if all blank
    // -----------------------------------------------------------------------

    private SustainabilityMatrix parseSustainabilityMatrix(Row row,
                                                             IndustryAssociationAppraisal appraisal) {
        Boolean[] vals = {
            parseBooleanCell(row, COL_SM_ACTIVE_GOVERNING_BODY),
            parseBooleanCell(row, COL_SM_ELECTION),
            parseBooleanCell(row, COL_SM_COMMITTEES),
            parseBooleanCell(row, COL_SM_DOCUMENTED_POLICIES),
            parseBooleanCell(row, COL_SM_ATTENDANCE),
            parseBooleanCell(row, COL_SM_AGM),
            parseBooleanCell(row, COL_SM_ACTIVE_PAYING_MEMBERS),
            parseBooleanCell(row, COL_SM_RETENTION_RATE),
            parseBooleanCell(row, COL_SM_OWN_SOURCE_REVENUE),
            parseBooleanCell(row, COL_SM_ANNUAL_REVENUE_THRESHOLD),
            parseBooleanCell(row, COL_SM_PROGRAM_SERVICE_OFFERED),
            parseBooleanCell(row, COL_SM_WEBSITE),
            parseBooleanCell(row, COL_SM_CRM),
            parseBooleanCell(row, COL_SM_DIGITAL_MEMBER_DB),
            parseBooleanCell(row, COL_SM_SOCIAL_MEDIA),
            parseBooleanCell(row, COL_SM_GOVERNMENT),
            parseBooleanCell(row, COL_SM_BANKS),
            parseBooleanCell(row, COL_SM_SIDBI),
            parseBooleanCell(row, COL_SM_ACADEMIA),
            parseBooleanCell(row, COL_SM_CORPORATES),
            parseBooleanCell(row, COL_SM_DEDICATED_STAFF),
            parseBooleanCell(row, COL_SM_OPERATIONAL_PROCESSES),
        };

        String ap1 = getCellStringValue(row, COL_SM_ACTION_PLAN_1);
        String ap2 = getCellStringValue(row, COL_SM_ACTION_PLAN_2);
        String ap3 = getCellStringValue(row, COL_SM_ACTION_PLAN_3);

        if (allNull(vals) && ap1 == null && ap2 == null && ap3 == null) return null;

        int score = 0;
        for (Boolean v : vals) if (Boolean.TRUE.equals(v)) score++;

        SustainabilityMatrix sm = new SustainabilityMatrix();
        sm.setIndustryAssociationAppraisal(appraisal);
        sm.setActiveGoverningBody(vals[0]);
        sm.setElection(vals[1]);
        sm.setCommittees(vals[2]);
        sm.setDocumentedPolicies(vals[3]);
        sm.setAttendance(vals[4]);
        sm.setAgm(vals[5]);
        sm.setActivePayingMembers(vals[6]);
        sm.setRetentionRate(vals[7]);
        sm.setOwnSourceRevenueReserves(vals[8]);
        sm.setAnnualRevenueThreshold(vals[9]);
        sm.setProgramServiceOffered(vals[10]);
        sm.setWebsite(vals[11]);
        sm.setCrm(vals[12]);
        sm.setDigitalMemberDatabase(vals[13]);
        sm.setSocialMedia(vals[14]);
        sm.setGovernment(vals[15]);
        sm.setBanks(vals[16]);
        sm.setSidbi(vals[17]);
        sm.setAcademia(vals[18]);
        sm.setCorporates(vals[19]);
        sm.setDedicatedStaff(vals[20]);
        sm.setOperationalProcesses(vals[21]);
        sm.setTotalScore(score);

        List<String> plans = new ArrayList<>();
        if (ap1 != null) plans.add(ap1);
        if (ap2 != null) plans.add(ap2);
        if (ap3 != null) plans.add(ap3);
        sm.setActionPlans(plans);

        return sm;
    }

    // -----------------------------------------------------------------------
    // Action Plan + Activities parser (cols 116–139) — returns null if all blank
    // Auto-sets makerStatus=APPROVED, checkerStatus=APPROVED, approvedDate=today
    // -----------------------------------------------------------------------

    private ActionPlan parseActionPlan(Row row, IndustryAssociationRegistration reg) {
        // Check if any activity name is filled across all 3 activities
        boolean anyFilled = false;
        for (int i = 0; i < 3; i++) {
            int base = COL_ACT1_NAME + i * AP_ACT_STRIDE;
            if (getCellStringValue(row, base) != null) { anyFilled = true; break; }
        }
        if (!anyFilled) return null;

        ActionPlan plan = new ActionPlan();
        plan.setRegistration(reg);
        plan.setState(reg.getState());
        // Auto-approve — skips maker/checker workflow
        plan.setMakerStatus(Status.APPROVED);
        plan.setCheckerStatus(Status.APPROVED);
        plan.setApprovedDate(LocalDate.now());

        List<ActionPlanActivity> activities = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            int base = COL_ACT1_NAME + i * AP_ACT_STRIDE;
            String name = getCellStringValue(row, base);
            if (name == null) continue;

            ActionPlanActivity act = new ActionPlanActivity();
            act.setActionPlan(plan);
            act.setActivityNo(i + 1);
            act.setNameOfActivity(name);
            act.setMonthToBeHeld(getCellStringValue(row, base + 1));
            act.setTotalCost(parseBigDecimalSilent(row, base + 2));
            act.setPercentSupportBySidbi(parseBigDecimalSilent(row, base + 3));
            act.setPercentContributionByIa(parseBigDecimalSilent(row, base + 4));
            act.setExpectedParticipantMembers(parseIntCell(row, base + 5));
            act.setExpectedOutput(getCellStringValue(row, base + 6));
            act.setTechnicalServiceProvider(getCellStringValue(row, base + 7));
            activities.add(act);
        }
        plan.setActivities(activities);
        return plan;
    }

    // -----------------------------------------------------------------------
    // Adapter for the validator
    // -----------------------------------------------------------------------

    private org.emat.dto.CreateIndustryAssociationRegistrationRequest toCreateRequest(
            IndustryAssociationRegistration reg) {
        return org.emat.dto.CreateIndustryAssociationRegistrationRequest.builder()
                .industryAssociationName(reg.getIndustryAssociationName())
                .state(reg.getState())
                .panNo(reg.getPanNo())
                .build();
    }

    // -----------------------------------------------------------------------
    // Cell helpers
    // -----------------------------------------------------------------------

    String getCellStringValue(Row row, int colIdx) {
        Cell cell = row.getCell(colIdx);
        if (cell == null) return null;
        return switch (cell.getCellType()) {
            case STRING -> {
                String val = cell.getStringCellValue().trim();
                yield val.isEmpty() ? null : val;
            }
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCachedFormulaResultType() == CellType.STRING
                    ? cell.getStringCellValue().trim()
                    : String.valueOf((long) cell.getNumericCellValue());
            default -> null;
        };
    }

    Boolean parseBooleanCell(Row row, int colIdx) {
        String val = getCellStringValue(row, colIdx);
        if (val == null) return null;
        return "YES".equalsIgnoreCase(val) || "TRUE".equalsIgnoreCase(val) || "1".equals(val);
    }

    Integer parseIntCell(Row row, int colIdx) {
        Cell cell = row.getCell(colIdx);
        if (cell == null) return null;
        if (cell.getCellType() == CellType.NUMERIC) return (int) cell.getNumericCellValue();
        String val = getCellStringValue(row, colIdx);
        if (val == null || val.isBlank()) return null;
        try { return Integer.parseInt(val.trim()); }
        catch (NumberFormatException ex) { return null; }
    }

    BigDecimal parseBigDecimalCell(Row row, int colIdx, List<String> errors) {
        Cell cell = row.getCell(colIdx);
        if (cell == null) return null;
        if (cell.getCellType() == CellType.NUMERIC)
            return BigDecimal.valueOf(cell.getNumericCellValue());
        String val = getCellStringValue(row, colIdx);
        if (val == null || val.isBlank()) return null;
        try { return new BigDecimal(val.trim()); }
        catch (NumberFormatException ex) {
            errors.add("'Grant Proposed' must be numeric, got: " + val);
            return null;
        }
    }

    /** Same as parseBigDecimalCell but logs a warning instead of adding to errors. */
    private BigDecimal parseBigDecimalSilent(Row row, int colIdx) {
        Cell cell = row.getCell(colIdx);
        if (cell == null) return null;
        if (cell.getCellType() == CellType.NUMERIC)
            return BigDecimal.valueOf(cell.getNumericCellValue());
        String val = getCellStringValue(row, colIdx);
        if (val == null || val.isBlank()) return null;
        try { return new BigDecimal(val.trim()); }
        catch (NumberFormatException ex) {
            log.warn("Non-numeric decimal value at col {}: '{}'", colIdx, val);
            return null;
        }
    }

    boolean isRowEmpty(Row row) {
        for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
            Cell cell = row.getCell(c);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                String val = getCellStringValue(row, c);
                if (val != null && !val.isBlank()) return false;
            }
        }
        return true;
    }

    private boolean allNull(Boolean[] arr) {
        for (Boolean b : arr) if (b != null) return false;
        return true;
    }

    private IndustryAssociationImportRowResult failed(int row, String name, List<String> errors) {
        return IndustryAssociationImportRowResult.builder()
                .rowNumber(row)
                .industryAssociationName(name)
                .status("FAILED")
                .errors(errors)
                .build();
    }
}
