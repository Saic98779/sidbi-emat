package org.emat.service.impl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.emat.dto.ApprovalRequest;
import org.emat.dto.CreateIndustryAssociationRegistrationRequest;
import org.emat.dto.IndustryAssociationImportResponse;
import org.emat.dto.IndustryAssociationImportRowResult;
import org.emat.dto.IndustryAssociationRegistrationResponse;
import org.emat.dto.RegistrationDropdownDto;
import org.emat.dto.StageHistoryResponse;
import org.emat.dto.StageResponse;
import org.emat.dto.UpdateIndustryAssociationRegistrationRequest;
import org.emat.entity.IndustryAssociationRegistration;
import org.emat.entity.User;
import org.emat.enums.Role;
import org.emat.exception.EntityNotFoundException;
import org.emat.mapper.IndustryAssociationRegistrationMapper;
import org.emat.repository.BranchRepository;
import org.emat.repository.IndustryAssociationRegistrationRepository;
import org.emat.repository.RegionalOfficeRepository;
import org.emat.repository.SidbiSdeRepository;
import org.emat.repository.UserRepository;
import org.emat.service.IndustryAssociationRegistrationService;
import org.emat.service.StageService;
import org.emat.util.CommonUtil;
import org.emat.validator.IndustryAssociationRegistrationValidator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class IndustryAssociationRegistrationServiceImpl
        implements IndustryAssociationRegistrationService {

    private static final String REGISTRATION_NOT_FOUND_MESSAGE = "Registration not found with ID: ";
    private static final String USER_NOT_FOUND_WITH_USERNAME_MESSAGE =
            "User not found with username: ";
    private static final String IN_PRINCIPLE_APPROVAL_OF_IA_SUBMISSION =
            "IN_PRINCIPLE_APPROVAL_OF_IA_SUBMISSION";
    private static final String IN_PRINCIPLE_APPROVAL_OF_SDE_APPROVAL =
            "IN_PRINCIPLE_APPROVAL_OF_SDE_APPROVAL";
    private static final String FROM_PRINCIPLE_COMMENT = "from principle";
    private static final Long IA_REGISTRATION_CREATED_STAGE_ID = 1L;

    private final IndustryAssociationRegistrationRepository repository;
    private final BranchRepository branchRepository;
    private final RegionalOfficeRepository regionalOfficeRepository;
    private final SidbiSdeRepository sidbiSdeRepository;
    private final UserRepository userRepository;
    private final IndustryAssociationRegistrationMapper registrationMapper;
    private final CommonUtil commonUtil;
    private final IndustryAssociationRegistrationValidator registrationValidator;
    private final StageService stageService;
    private final IndustryAssociationImportProcessor importProcessor;

    @Override
    public IndustryAssociationRegistrationResponse createRegistration(
            CreateIndustryAssociationRegistrationRequest request) {
        log.info(
                "Creating new Industry Association Registration for: {}",
                request.getIndustryAssociationName());
        registrationValidator.validateCreateRequest(request);

        boolean isSidbiSdeCaller = commonUtil.isCurrentUserSidbiSde();
        User sidbiApprover =
                commonUtil.resolveSidbiApprover(
                        request.getSidbeApprovedByUserId(), isSidbiSdeCaller);

        IndustryAssociationRegistration registration =
                registrationMapper.toEntity(request, isSidbiSdeCaller, sidbiApprover);
        applySidbiMappings(
                registration,
                request.getBranchIds(),
                request.getRegionalOfficeIds(),
                request.getSdeIds());

        IndustryAssociationRegistration saved = repository.save(registration);
        log.info(
                "Industry Association Registration created successfully with ID: {}",
                saved.getId());

        if (saved != null) {
            stageService.updateStage(
                    saved.getId(),
                    request.getStageId(),
                    request.getStageComments(),
                    commonUtil.getCurrentUsername());
        }

        return registrationMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public IndustryAssociationRegistrationResponse getRegistrationById(Long id) {
        log.debug("Fetching Industry Association Registration with ID: {}", id);
        IndustryAssociationRegistration registration = getRegistrationOrThrow(id);
        return registrationMapper.toResponse(registration);
    }

    @Override
    @Transactional(readOnly = true)
    public List<IndustryAssociationRegistrationResponse> getAllRegistrations() {
        Optional<User> currentUser = commonUtil.resolveCurrentUser();
        String username = currentUser.map(User::getUsername).orElse(commonUtil.getCurrentUsername());
        if (isGtFieldTeam(currentUser)) {
            log.debug(
                    "Fetching active Industry Association Registrations created by GT_FIELD_TEAM user: {}",
                    username);
            return repository.findAllByIsActiveTrueAndCreatedByIgnoreCase(username).stream()
                    .map(registrationMapper::toResponse)
                    .toList();
        }

        log.debug("Fetching all active Industry Association Registrations for user: {}", username);
        return repository.findAllByIsActiveTrue().stream().map(registrationMapper::toResponse).toList();
    }

    @Override
    public IndustryAssociationRegistrationResponse updateRegistration(
            Long id, UpdateIndustryAssociationRegistrationRequest request) {
        log.info("Updating Industry Association Registration with ID: {}", id);
        IndustryAssociationRegistration registration = getRegistrationOrThrow(id);

        registrationMapper.applyUpdateRequest(registration, request);
        applySidbiMappings(
                registration,
                request.getBranchIds(),
                request.getRegionalOfficeIds(),
                request.getSdeIds());

        IndustryAssociationRegistration updated = repository.save(registration);

        stageService.updateStage(
                updated.getId(),
                request.getStageId(),
                request.getStageComments(),
                commonUtil.getCurrentUsername());

        log.info("Industry Association Registration updated successfully with ID: {}", id);
        return registrationMapper.toResponse(updated);
    }

    @Override
    public void deleteRegistration(Long id) {
        log.info("Deleting (soft delete) Industry Association Registration with ID: {}", id);
        IndustryAssociationRegistration registration = getRegistrationOrThrow(id);

        registration.setIsActive(false);
        repository.save(registration);
        log.info("Industry Association Registration deleted successfully with ID: {}", id);
    }

    @Override
    public IndustryAssociationRegistrationResponse approveBySidbe(
            Long id, ApprovalRequest approvalRequest, String username) {
        log.info(
                "Processing SIDBE approval for registration with ID: {} by user: {}", id, username);
        IndustryAssociationRegistration registration = getRegistrationOrThrow(id);
        assertGtFieldTeamAccess(registration);

        User approver = getUserByUsernameOrThrow(username);

        registration.setSidbeApprovedByUser(approver);

        IndustryAssociationRegistration updated = repository.save(registration);
        log.info(
                "SIDBE approval processed successfully for registration ID: {} by user: {}",
                id,
                username);

        return registrationMapper.toResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StageHistoryResponse> getStageHistoryByRegistrationId(Long registrationId) {
        assertGtFieldTeamAccess(getRegistrationOrThrow(registrationId));
        return stageService.getStageHistoryByRegistrationId(registrationId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StageResponse> getAllStages() {
        return stageService.getAllStages();
    }

    @Override
    @Transactional(readOnly = true)
    public List<IndustryAssociationRegistrationResponse> getRegistrationsByStageId(Long stageId) {
        Optional<User> currentUser = commonUtil.resolveCurrentUser();
        String username = currentUser.map(User::getUsername).orElse(commonUtil.getCurrentUsername());
        if (isGtFieldTeam(currentUser)) {
            log.debug(
                    "Fetching Industry Association Registrations for stage ID: {} created by GT_FIELD_TEAM user: {}",
                    stageId,
                    username);
            return repository
                    .findAllByIsActiveTrueAndCurrentStageIdAndCreatedByIgnoreCase(stageId, username)
                    .stream()
                    .map(registrationMapper::toResponse)
                    .toList();
        }

        log.debug("Fetching Industry Association Registrations for stage ID: {} for user: {}", stageId, username);
        return repository.findAllByIsActiveTrueAndCurrentStageId(stageId).stream()
                .map(registrationMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistrationDropdownDto> getRegistrationDropdown(
            Long stageId, String state, String createdBy, String district) {
        Optional<User> currentUser = commonUtil.resolveCurrentUser();
        if (isGtFieldTeam(currentUser)) {
            // GT_FIELD_TEAM users only ever see their own Industry Associations.
            createdBy = currentUser.map(User::getUsername).orElse(commonUtil.getCurrentUsername());
        } else {
            // Other roles can use the requested filter (or none).
            createdBy = (createdBy != null && !createdBy.isBlank()) ? createdBy : null;
        }
        log.debug(
                "Fetching registration dropdown with filters stageId={}, state={}, createdBy={}, district={}",
                stageId,
                state,
                createdBy,
                district);
        return repository.findDropdown(stageId, state, createdBy, district);
    }

    private boolean isGtFieldTeam(Optional<User> currentUser) {
        return currentUser.map(user -> user.getRole() == Role.GT_FIELD_TEAM).orElse(false);
    }

    private void assertGtFieldTeamAccess(IndustryAssociationRegistration registration) {
        Optional<User> currentUser = commonUtil.resolveCurrentUser();
        if (!isGtFieldTeam(currentUser)) {
            return;
        }
        String username = currentUser.map(User::getUsername).orElse(commonUtil.getCurrentUsername());
        if (registration.getCreatedBy() == null || !registration.getCreatedBy().equalsIgnoreCase(username)) {
            throw new EntityNotFoundException(REGISTRATION_NOT_FOUND_MESSAGE + registration.getId());
        }
    }

    /**
     * Replaces the Branch / Regional Office / SDE mappings for each list that is non-null. A null
     * list leaves that mapping untouched; an empty list clears it.
     */
    private void applySidbiMappings(
            IndustryAssociationRegistration registration,
            List<Long> branchIds,
            List<Long> regionalOfficeIds,
            List<Long> sdeIds) {
        if (branchIds != null) {
            registration.setBranches(findAllOrThrow(branchRepository, branchIds, "Branch"));
        }
        if (regionalOfficeIds != null) {
            registration.setRegionalOffices(
                    findAllOrThrow(regionalOfficeRepository, regionalOfficeIds, "Regional Office"));
        }
        if (sdeIds != null) {
            registration.setSdes(findAllOrThrow(sidbiSdeRepository, sdeIds, "SIDBI SDE"));
        }
    }

    private <T> Set<T> findAllOrThrow(
            JpaRepository<T, Long> repo, List<Long> ids, String entityName) {
        Set<Long> uniqueIds = new HashSet<>(ids);
        uniqueIds.remove(null);
        List<T> found = repo.findAllById(uniqueIds);
        if (found.size() != uniqueIds.size()) {
            throw new EntityNotFoundException(
                    "One or more " + entityName + " records not found for IDs: " + uniqueIds);
        }
        return new HashSet<>(found);
    }

    private IndustryAssociationRegistration getRegistrationOrThrow(Long id) {
        return repository
                .findById(id)
                .orElseThrow(
                        () -> {
                            log.error(REGISTRATION_NOT_FOUND_MESSAGE + id);
                            return new EntityNotFoundException(REGISTRATION_NOT_FOUND_MESSAGE + id);
                        });
    }

    private User getUserByUsernameOrThrow(String username) {
        return userRepository
                .findByUsername(username)
                .orElseThrow(
                        () -> {
                            log.error("User not found with username: {}", username);
                            return new EntityNotFoundException(
                                    USER_NOT_FOUND_WITH_USERNAME_MESSAGE + username);
                        });
    }

    // ---------------------------------------------------------------------------
    // Excel Import  (delegated to IndustryAssociationImportProcessor per row)
    // ---------------------------------------------------------------------------

    /**
     * Headers for the 71-column import template.
     * Column order MUST match the COL_* constants defined in IndustryAssociationImportProcessor.
     */
    private static final String[] TEMPLATE_HEADERS = {
        // ---- Registration (0–48) ----
        /* 0 */  "State*",
        /* 1 */  "IA Name*",
        /* 2 */  "PAN No",
        /* 3 */  "Primary Contact Email",
        /* 4 */  "Constitution Type",
        /* 5 */  "Constitution Other",
        /* 6 */  "Incorporation Date (YYYY-MM-DD)",
        /* 7 */  "IA Type",
        /* 8 */  "District",
        /* 9 */  "Pincode",
        /* 10 */ "Address",
        /* 11 */ "Apex Holder Name",
        /* 12 */ "Apex Holder Designation",
        /* 13 */ "Apex Holder Mobile",
        /* 14 */ "Apex Holder Email",
        /* 15 */ "Address Proof Type",
        /* 16 */ "ID Proof Type",
        /* 17 */ "Nodal Name",
        /* 18 */ "Nodal Designation",
        /* 19 */ "Nodal Mobile",
        /* 20 */ "Nodal Email",
        /* 21 */ "Mapped With Cluster (YES/NO)",
        /* 22 */ "Cluster Name",
        /* 23 */ "Mapped With Important District (YES/NO)",
        /* 24 */ "District MSME Count",
        /* 25 */ "Active Members Above 200 (YES/NO)",
        /* 26 */ "Active Members Count",
        /* 27 */ "MSME Count Without Traders",
        /* 28 */ "Member Directory Available (YES/NO)",
        /* 29 */ "Building Type",
        /* 30 */ "Declaration Signed (YES/NO)",
        /* 31 */ "IT Infrastructure Available (YES/NO)",
        /* 32 */ "Infrastructure Type",
        /* 33 */ "Secretariat Staff Available (YES/NO)",
        /* 34 */ "Website Available (YES/NO)",
        /* 35 */ "Website URL",
        /* 36 */ "Paid Services Available (YES/NO)",
        /* 37 */ "Paid Services Details",
        /* 38 */ "Adverse Remarks Available (YES/NO)",
        /* 39 */ "Adverse Remarks",
        /* 40 */ "Justification",
        /* 41 */ "Selection Criteria",
        /* 42 */ "Willingness Comments",
        /* 43 */ "Worked With SIDBI Before (YES/NO)",
        /* 44 */ "Grant Proposed",
        /* 45 */ "Grant Details",
        /* 46 */ "Envisaged Output",
        /* 47 */ "Envisaged Outcome",
        /* 48 */ "Envisaged Impact",
        // ---- Eligibility Matrix (49–70) ----
        /* 49 */ "EM1: Active Members >= 200 (YES/NO)",
        /* 50 */ "EM2: Active MSMEs within Membership (YES/NO)",
        /* 51 */ "EM3: Membership Fees Below 30% (YES/NO)",
        /* 52 */ "EM4: Business within Identified Cluster (YES/NO)",
        /* 53 */ "EM5: 10% IA Handicraft/Artisanal Sector (YES/NO)",
        /* 54 */ "EM6: Socio-Economic Developmental Impact (YES/NO)",
        /* 55 */ "EM7: Small Sector Focussed & Sustainable Growth (YES/NO)",
        /* 56 */ "EM8: Requires Institutional Support (YES/NO)",
        /* 57 */ "EM9: Adequate Physical & Organisational Infrastructure (YES/NO)",
        /* 58 */ "EM10: Conducts Fairs in India (YES/NO)",
        /* 59 */ "EM11: Partners Govt for EDP/Skill Development (YES/NO)",
        /* 60 */ "EM12: Paid Staff Available & Verifiable (YES/NO)",
        /* 61 */ "EM13: Conducts International Trade Fairs (YES/NO)",
        /* 62 */ "EM14: Earns Rentals from Infrastructure (YES/NO)",
        /* 63 */ "EM15: IA Office Bearers Meeting Confirmed (YES/NO)",
        /* 64 */ "EM16: Application Volume >= 250 Cr (YES/NO)",
        /* 65 */ "EM17: Provides Credit Facilities to MSMEs (YES/NO)",
        /* 66 */ "EM18: Utilises Govt Schemes (PPP Mode) (YES/NO)",
        /* 67 */ "EM19: Supports GST/Capital Goods/Import Duty Rationalisation (YES/NO)",
        /* 68 */ "EM20: Supports Govt & Financial Convergence (YES/NO)",
        /* 69 */ "EM21: Member Directory Advertised via Magazines/Bulletins (YES/NO)",
        /* 70 */ "EM22: Supports GI Act Registration & Litigation (YES/NO)",
        // ---- Appraisal (71–90) ----
        /* 71 */ "Appraisal: NABARD Blacklisted (YES/NO)",
        /* 72 */ "Appraisal: CIBIL Ranking",
        /* 73 */ "Appraisal: CIBIL Remarks",
        /* 74 */ "Appraisal: NGO Darpan Number",
        /* 75 */ "Appraisal: Major Sources of Income",
        /* 76 */ "Appraisal: Activities Last Year",
        /* 77 */ "Appraisal: Formalization Comments",
        /* 78 */ "Appraisal: Referral Arrangement Ready (YES/NO)",
        /* 79 */ "Appraisal: BSE Readiness Ready (YES/NO)",
        /* 80 */ "Appraisal: Financing Scope",
        /* 81 */ "Appraisal: Financing Scope (Crore)",
        /* 82 */ "Appraisal: Project Location",
        /* 83 */ "Appraisal: Cluster Expert Comments",
        /* 84 */ "Appraisal: Grant Proposed Salary",
        /* 85 */ "Appraisal: Grant Proposed Capex",
        /* 86 */ "Appraisal: Grant Proposed Capacity Building",
        /* 87 */ "Appraisal: Recommendation",
        /* 88 */ "Appraisal: Recommendation Remarks",
        /* 89 */ "Appraisal: Budget Allocated",
        /* 90 */ "Appraisal: DOP Date (YYYY-MM-DD)",
        // ---- Sustainability Matrix (91–115) ----
        /* 91 */  "SM1: Active Governing Body (YES/NO)",
        /* 92 */  "SM2: Election (YES/NO)",
        /* 93 */  "SM3: Committees (YES/NO)",
        /* 94 */  "SM4: Documented Policies (YES/NO)",
        /* 95 */  "SM5: Attendance (YES/NO)",
        /* 96 */  "SM6: AGM (YES/NO)",
        /* 97 */  "SM7: Active Paying Members (YES/NO)",
        /* 98 */  "SM8: Retention Rate (YES/NO)",
        /* 99 */  "SM9: Own Source Revenue & Reserves (YES/NO)",
        /* 100 */ "SM10: Annual Revenue Threshold (YES/NO)",
        /* 101 */ "SM11: Program/Service Offered (YES/NO)",
        /* 102 */ "SM12: Website (YES/NO)",
        /* 103 */ "SM13: CRM (YES/NO)",
        /* 104 */ "SM14: Digital Member Database (YES/NO)",
        /* 105 */ "SM15: Social Media (YES/NO)",
        /* 106 */ "SM16: Government (YES/NO)",
        /* 107 */ "SM17: Banks (YES/NO)",
        /* 108 */ "SM18: SIDBI (YES/NO)",
        /* 109 */ "SM19: Academia (YES/NO)",
        /* 110 */ "SM20: Corporates (YES/NO)",
        /* 111 */ "SM21: Dedicated Staff (YES/NO)",
        /* 112 */ "SM22: Operational Processes (YES/NO)",
        /* 113 */ "SM Action Plan Text 1",
        /* 114 */ "SM Action Plan Text 2",
        /* 115 */ "SM Action Plan Text 3",
        // ---- Action Plan Activity 1 (116–123) ----
        /* 116 */ "AP Act1: Activity Name",
        /* 117 */ "AP Act1: Month To Be Held",
        /* 118 */ "AP Act1: Total Cost",
        /* 119 */ "AP Act1: % Support By SIDBI",
        /* 120 */ "AP Act1: % Contribution By IA",
        /* 121 */ "AP Act1: Expected Participant Members",
        /* 122 */ "AP Act1: Expected Output",
        /* 123 */ "AP Act1: Technical Service Provider",
        // ---- Action Plan Activity 2 (124–131) ----
        /* 124 */ "AP Act2: Activity Name",
        /* 125 */ "AP Act2: Month To Be Held",
        /* 126 */ "AP Act2: Total Cost",
        /* 127 */ "AP Act2: % Support By SIDBI",
        /* 128 */ "AP Act2: % Contribution By IA",
        /* 129 */ "AP Act2: Expected Participant Members",
        /* 130 */ "AP Act2: Expected Output",
        /* 131 */ "AP Act2: Technical Service Provider",
        // ---- Action Plan Activity 3 (132–139) ----
        /* 132 */ "AP Act3: Activity Name",
        /* 133 */ "AP Act3: Month To Be Held",
        /* 134 */ "AP Act3: Total Cost",
        /* 135 */ "AP Act3: % Support By SIDBI",
        /* 136 */ "AP Act3: % Contribution By IA",
        /* 137 */ "AP Act3: Expected Participant Members",
        /* 138 */ "AP Act3: Expected Output",
        /* 139 */ "AP Act3: Technical Service Provider",
    };

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public IndustryAssociationImportResponse importFromExcel(MultipartFile file) {
        log.info(
                "Starting Excel import for Industry Association Registrations, file: {}",
                file.getOriginalFilename());
        List<IndustryAssociationImportRowResult> results = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            int lastRowNum = sheet.getLastRowNum();
            log.info("Total rows in sheet (including header): {}", lastRowNum + 1);

            // Row 0 = section-banner row, Row 1 = column-header row → data starts at index 2
            for (int rowIdx = 2; rowIdx <= lastRowNum; rowIdx++) {
                Row row = sheet.getRow(rowIdx);
                if (row == null || importProcessor.isRowEmpty(row)) {
                    log.debug("Skipping empty row at index {}", rowIdx);
                    continue;
                }
                // Each row runs in its own REQUIRES_NEW transaction in the processor
                results.add(importProcessor.processRow(row, rowIdx + 1));
            }

        } catch (IOException ex) {
            log.error("Failed to read Excel file: {}", ex.getMessage(), ex);
            throw new IllegalArgumentException(
                    "Failed to read Excel file: " + ex.getMessage(), ex);
        }

        long successCount =
                results.stream().filter(r -> "SUCCESS".equals(r.getStatus())).count();
        long failedCount =
                results.stream().filter(r -> "FAILED".equals(r.getStatus())).count();
        log.info(
                "Excel import completed. Total: {}, Success: {}, Failed: {}",
                results.size(),
                successCount,
                failedCount);

        return IndustryAssociationImportResponse.builder()
                .totalRows(results.size())
                .successCount((int) successCount)
                .failedCount((int) failedCount)
                .results(results)
                .build();
    }

    @Override
    public byte[] generateImportTemplate() {
        log.info("Generating Industry Association import Excel template");
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("IA Complete Onboarding");

            // ---- Header styles ----
            XSSFCellStyle regStyle  = headerStyle(workbook, IndexedColors.DARK_BLUE,  true);
            XSSFCellStyle emStyle   = headerStyle(workbook, IndexedColors.DARK_GREEN, true);
            XSSFCellStyle apStyle   = headerStyle(workbook, IndexedColors.DARK_RED,   true);
            XSSFCellStyle smStyle   = headerStyle(workbook, IndexedColors.DARK_TEAL,  true);
            XSSFCellStyle actStyle  = headerStyle(workbook, IndexedColors.VIOLET,     true);

            // ---- Row 0: Section banner row (merged cells per section) ----
            Row bannerRow = sheet.createRow(0);
            String[][] sections = {
                {"REGISTRATION (required)",                                  "0",  "48"},
                {"ELIGIBILITY MATRIX (optional)",                            "49", "70"},
                {"APPRAISAL (optional)",                                     "71", "90"},
                {"SUSTAINABILITY MATRIX (optional)",                         "91", "115"},
                {"ACTION PLAN – 3 ACTIVITIES (optional)",                   "116","139"},
            };
            XSSFCellStyle[] bannerStyles = {regStyle, emStyle, apStyle, smStyle, actStyle};
            for (int s2 = 0; s2 < sections.length; s2++) {
                int startCol = Integer.parseInt(sections[s2][1]);
                int endCol   = Integer.parseInt(sections[s2][2]);
                sheet.addMergedRegion(new CellRangeAddress(0, 0, startCol, endCol));
                Cell bannerCell = bannerRow.createCell(startCol);
                bannerCell.setCellValue(sections[s2][0]);
                bannerCell.setCellStyle(bannerStyles[s2]);
            }

            // ---- Row 1: Column header row ----
            Row headerRow = sheet.createRow(1);
            for (int i = 0; i < TEMPLATE_HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(TEMPLATE_HEADERS[i]);
                if      (i <= 48)  cell.setCellStyle(regStyle);
                else if (i <= 70)  cell.setCellStyle(emStyle);
                else if (i <= 90)  cell.setCellStyle(apStyle);
                else if (i <= 115) cell.setCellStyle(smStyle);
                else               cell.setCellStyle(actStyle);
                sheet.setColumnWidth(i, 7000);
            }

            // ---- Row 2: Sample data row ----
            Row s = sheet.createRow(2);
            // Registration
            s.createCell(0).setCellValue("Maharashtra");
            s.createCell(1).setCellValue("Pune MSME Association");
            s.createCell(2).setCellValue("XYZPQ5678G");
            s.createCell(3).setCellValue("contact@punemsme.org");
            s.createCell(4).setCellValue("Trust");
            s.createCell(5).setCellValue("");
            s.createCell(6).setCellValue("2010-04-01");
            s.createCell(7).setCellValue("MSME");
            s.createCell(8).setCellValue("Pune");
            s.createCell(9).setCellValue("411001");
            s.createCell(10).setCellValue("123 MG Road, Pune");
            s.createCell(11).setCellValue("Ramesh Kumar");
            s.createCell(12).setCellValue("President");
            s.createCell(13).setCellValue("9876543210");
            s.createCell(14).setCellValue("president@punemsme.org");
            s.createCell(15).setCellValue("Aadhar Card");
            s.createCell(16).setCellValue("PAN Card");
            s.createCell(17).setCellValue("Suresh Sharma");
            s.createCell(18).setCellValue("Secretary");
            s.createCell(19).setCellValue("9123456789");
            s.createCell(20).setCellValue("secretary@punemsme.org");
            s.createCell(21).setCellValue("YES");
            s.createCell(22).setCellValue("Pune Auto Cluster");
            s.createCell(23).setCellValue("YES");
            s.createCell(24).setCellValue(500);
            s.createCell(25).setCellValue("YES");
            s.createCell(26).setCellValue(350);
            s.createCell(27).setCellValue(300);
            s.createCell(28).setCellValue("YES");
            s.createCell(29).setCellValue("Owned");
            s.createCell(30).setCellValue("YES");
            s.createCell(31).setCellValue("YES");
            s.createCell(32).setCellValue("Computer Lab");
            s.createCell(33).setCellValue("YES");
            s.createCell(34).setCellValue("YES");
            s.createCell(35).setCellValue("https://punemsme.org");
            s.createCell(36).setCellValue("NO");
            s.createCell(37).setCellValue("");
            s.createCell(38).setCellValue("NO");
            s.createCell(39).setCellValue("");
            s.createCell(40).setCellValue("Strong MSME base in Pune region");
            s.createCell(41).setCellValue("Industry presence, member count, infrastructure");
            s.createCell(42).setCellValue("Willing to participate in SIDBI programs");
            s.createCell(43).setCellValue("NO");
            s.createCell(44).setCellValue(500000);
            s.createCell(45).setCellValue("Equipment, Capacity Building");
            s.createCell(46).setCellValue("100 MSMEs trained");
            s.createCell(47).setCellValue("Improved productivity");
            s.createCell(48).setCellValue("Higher regional exports");
            // Eligibility Matrix
            s.createCell(49).setCellValue("YES");
            s.createCell(50).setCellValue("YES");
            s.createCell(51).setCellValue("YES");
            s.createCell(52).setCellValue("YES");
            s.createCell(53).setCellValue("NO");
            s.createCell(54).setCellValue("YES");
            s.createCell(55).setCellValue("YES");
            s.createCell(56).setCellValue("YES");
            s.createCell(57).setCellValue("YES");
            s.createCell(58).setCellValue("YES");
            s.createCell(59).setCellValue("YES");
            s.createCell(60).setCellValue("YES");
            s.createCell(61).setCellValue("NO");
            s.createCell(62).setCellValue("YES");
            s.createCell(63).setCellValue("YES");
            s.createCell(64).setCellValue("YES");
            s.createCell(65).setCellValue("YES");
            s.createCell(66).setCellValue("YES");
            s.createCell(67).setCellValue("YES");
            s.createCell(68).setCellValue("YES");
            s.createCell(69).setCellValue("YES");
            s.createCell(70).setCellValue("NO");
            // Appraisal
            s.createCell(71).setCellValue("NO");
            s.createCell(72).setCellValue("CMR2");
            s.createCell(73).setCellValue("Good CIBIL standing");
            s.createCell(74).setCellValue("NGO-DRP-2023-001");
            s.createCell(75).setCellValue("Membership fees, Training income");
            s.createCell(76).setCellValue("3 workshops, 2 trade expos, 5 B2B events");
            s.createCell(77).setCellValue("Formal registration under Societies Act done");
            s.createCell(78).setCellValue("YES");
            s.createCell(79).setCellValue("YES");
            s.createCell(80).setCellValue("Credit facilitation for MSMEs");
            s.createCell(81).setCellValue(5.5);
            s.createCell(82).setCellValue("Pune, Maharashtra");
            s.createCell(83).setCellValue("Strong cluster potential identified");
            s.createCell(84).setCellValue(200000);
            s.createCell(85).setCellValue(150000);
            s.createCell(86).setCellValue(100000);
            s.createCell(87).setCellValue("RECOMMENDED");
            s.createCell(88).setCellValue("Association meets all eligibility criteria");
            s.createCell(89).setCellValue(450000);
            s.createCell(90).setCellValue("2024-03-15");
            // Sustainability Matrix
            s.createCell(91).setCellValue("YES");
            s.createCell(92).setCellValue("YES");
            s.createCell(93).setCellValue("YES");
            s.createCell(94).setCellValue("YES");
            s.createCell(95).setCellValue("YES");
            s.createCell(96).setCellValue("YES");
            s.createCell(97).setCellValue("YES");
            s.createCell(98).setCellValue("YES");
            s.createCell(99).setCellValue("YES");
            s.createCell(100).setCellValue("YES");
            s.createCell(101).setCellValue("YES");
            s.createCell(102).setCellValue("YES");
            s.createCell(103).setCellValue("NO");
            s.createCell(104).setCellValue("YES");
            s.createCell(105).setCellValue("YES");
            s.createCell(106).setCellValue("YES");
            s.createCell(107).setCellValue("YES");
            s.createCell(108).setCellValue("YES");
            s.createCell(109).setCellValue("NO");
            s.createCell(110).setCellValue("YES");
            s.createCell(111).setCellValue("YES");
            s.createCell(112).setCellValue("YES");
            s.createCell(113).setCellValue("Conduct quarterly MSME skill development workshops");
            s.createCell(114).setCellValue("Establish digital member portal by Q2");
            s.createCell(115).setCellValue("Partner with 3 banks for credit facilitation");
            // Action Plan Activity 1
            s.createCell(116).setCellValue("MSME Skill Development Workshop");
            s.createCell(117).setCellValue("April 2024");
            s.createCell(118).setCellValue(80000);
            s.createCell(119).setCellValue(70);
            s.createCell(120).setCellValue(20);
            s.createCell(121).setCellValue(50);
            s.createCell(122).setCellValue("50 MSMEs trained in digital tools");
            s.createCell(123).setCellValue("NIESBUD");
            // Action Plan Activity 2
            s.createCell(124).setCellValue("Trade Exhibition & B2B Matchmaking");
            s.createCell(125).setCellValue("July 2024");
            s.createCell(126).setCellValue(120000);
            s.createCell(127).setCellValue(60);
            s.createCell(128).setCellValue(25);
            s.createCell(129).setCellValue(80);
            s.createCell(130).setCellValue("80 MSMEs connected to buyers");
            s.createCell(131).setCellValue("FICCI");
            // Action Plan Activity 3
            s.createCell(132).setCellValue("Credit Facilitation Camp");
            s.createCell(133).setCellValue("October 2024");
            s.createCell(134).setCellValue(50000);
            s.createCell(135).setCellValue(80);
            s.createCell(136).setCellValue(10);
            s.createCell(137).setCellValue(40);
            s.createCell(138).setCellValue("40 MSMEs linked to bank credit");
            s.createCell(139).setCellValue("SBI MSME Branch");

            workbook.write(out);
            log.info("Excel template generated successfully ({} columns)", TEMPLATE_HEADERS.length);
            return out.toByteArray();

        } catch (IOException ex) {
            log.error("Failed to generate Excel template: {}", ex.getMessage(), ex);
            throw new IllegalStateException("Failed to generate import template", ex);
        }
    }

    private XSSFCellStyle headerStyle(XSSFWorkbook wb, IndexedColors bg, boolean whiteText) {
        XSSFCellStyle style = wb.createCellStyle();
        XSSFFont font = wb.createFont();
        font.setBold(true);
        font.setColor(whiteText ? IndexedColors.WHITE.getIndex() : IndexedColors.BLACK1.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(bg.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }
}
