package org.emat.controller;

import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.emat.dto.ApiResponse;
import org.emat.dto.ApprovalRequest;
import org.emat.dto.CreateIndustryAssociationRegistrationRequest;
import org.emat.dto.IndustryAssociationImportResponse;
import org.emat.dto.IndustryAssociationRegistrationResponse;
import org.emat.dto.RegistrationDropdownDto;
import org.emat.dto.StageHistoryResponse;
import org.emat.dto.StageResponse;
import org.emat.dto.UpdateIndustryAssociationRegistrationRequest;
import org.emat.service.EndpointRolePolicyService;
import org.emat.service.IndustryAssociationRegistrationService;
import org.emat.util.PiiEncryptionService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/industry-association-registrations")
@RequiredArgsConstructor
@Slf4j
public class IndustryAssociationRegistrationController {

    private final IndustryAssociationRegistrationService service;
    private final EndpointRolePolicyService endpointRolePolicyService;
    private final PiiEncryptionService encryptionService;

    @PostMapping
    @PreAuthorize("hasAnyRole(@endpointRolePolicyService.resolveRoles('industryAssociationWrite'))")
    public ResponseEntity<ApiResponse<IndustryAssociationRegistrationResponse>> createRegistration(
            @RequestBody CreateIndustryAssociationRegistrationRequest request) {
        log.info("Received request to create new Industry Association Registration");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        ApiResponse.created(
                                "Registration created successfully",
                                service.createRegistration(request)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole(@endpointRolePolicyService.resolveRoles('industryAssociationRead'))")
    public ResponseEntity<ApiResponse<IndustryAssociationRegistrationResponse>> getRegistrationById(
            @PathVariable Long id) {
        log.info("Received request to fetch registration with ID: {}", id);
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Registration fetched successfully", service.getRegistrationById(id)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole(@endpointRolePolicyService.resolveRoles('industryAssociationRead'))")
    public ResponseEntity<ApiResponse<List<IndustryAssociationRegistrationResponse>>>
            getAllRegistrations() {
        log.info("Received request to fetch all registrations");
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Registrations fetched successfully", service.getAllRegistrations()));
    }

    @GetMapping("/dropdown")
    @PreAuthorize("hasAnyRole(@endpointRolePolicyService.resolveRoles('industryAssociationDropDown'))")
    public ResponseEntity<ApiResponse<List<RegistrationDropdownDto>>> getRegistrationDropdown(
            @RequestParam(required = false) String stageId,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String createdBy,
            @RequestParam(required = false) String district) {
        log.info("Received request to fetch registration dropdown");
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Registration dropdown fetched successfully",
                        service.getRegistrationDropdown(
                                requireEncryptedId(stageId), state, createdBy, district)));
    }

    private Long requireEncryptedId(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        if (!encryptionService.isEncrypted(id)) {
            throw new IllegalArgumentException(
                    "stageId must be provided as an encrypted identifier starting with ENC:");
        }
        return encryptionService.decryptId(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole(@endpointRolePolicyService.resolveRoles('industryAssociationWrite'))")
    public ResponseEntity<ApiResponse<IndustryAssociationRegistrationResponse>> updateRegistration(
            @PathVariable Long id,
            @RequestBody UpdateIndustryAssociationRegistrationRequest request) {
        log.info("Received request to update registration with ID: {}", id);
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Registration updated successfully",
                        service.updateRegistration(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole(@endpointRolePolicyService.resolveRoles('sidbiSde'))")
    public ResponseEntity<ApiResponse<Void>> deleteRegistration(@PathVariable Long id) {
        log.info("Received request to delete registration with ID: {}", id);
        service.deleteRegistration(id);
        return ResponseEntity.ok(ApiResponse.success("Registration deleted successfully", null));
    }

    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole(@endpointRolePolicyService.resolveRoles('sidbiSde'))")
    public ResponseEntity<ApiResponse<IndustryAssociationRegistrationResponse>> approveBySidbe(
            @PathVariable Long id,
            @RequestBody ApprovalRequest approvalRequest,
            Authentication authentication) {
        log.info("Received SIDBE approval request for registration with ID: {}", id);
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Registration approved successfully",
                        service.approveBySidbe(id, approvalRequest, authentication.getName())));
    }

    @GetMapping("/{registrationId}/stage-history")
    @PreAuthorize("hasAnyRole(@endpointRolePolicyService.resolveRoles('industryAssociationRead'))")
    public ResponseEntity<ApiResponse<List<StageHistoryResponse>>> getStageHistoryByRegistrationId(
            @PathVariable Long registrationId) {
        log.info("Received request to fetch stage history for registration ID: {}", registrationId);
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Stage history fetched successfully",
                        service.getStageHistoryByRegistrationId(registrationId)));
    }

    @Operation(
            summary = "Get all stages",
            description = "Retrieves all stages with their ID, stage and sub-stage.")
    @GetMapping("/stages")
    public ResponseEntity<ApiResponse<List<StageResponse>>> getAllStages() {
        log.info("Received request to fetch all stages");
        return ResponseEntity.ok(
                ApiResponse.success("Stages fetched successfully", service.getAllStages()));
    }

    @Operation(
            summary = "Get registrations by stage ID",
            description =
                    "Retrieves all active Industry Association Registrations that are currently at"
                            + " the given stage.")
    @GetMapping("/stage/{stageId}")
    public ResponseEntity<ApiResponse<List<IndustryAssociationRegistrationResponse>>>
            getRegistrationsByStageId(@PathVariable Long stageId) {
        log.info("Received request to fetch registrations for stage ID: {}", stageId);
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Registrations fetched successfully",
                        service.getRegistrationsByStageId(stageId)));
    }

    @Operation(
            summary = "Import Industry Associations from Excel",
            description =
                    "Accepts an .xlsx file and bulk-imports Industry Association Registrations."
                            + " Returns per-row results with success/failure details.")
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize(
            "hasAnyRole(@endpointRolePolicyService.resolveRoles('industryAssociationWrite'))")
    public ResponseEntity<ApiResponse<IndustryAssociationImportResponse>> importFromExcel(
            @RequestParam("file") MultipartFile file) {
        log.info(
                "Received Excel import request, filename: {}, size: {} bytes",
                file.getOriginalFilename(),
                file.getSize());
        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, "Uploaded file is empty"));
        }
        IndustryAssociationImportResponse response = service.importFromExcel(file);
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Import completed. Success: "
                                + response.getSuccessCount()
                                + ", Failed: "
                                + response.getFailedCount(),
                        response));
    }

    @Operation(
            summary = "Download Industry Association import template",
            description =
                    "Returns a pre-formatted .xlsx template with headers and a sample row for"
                            + " bulk import.")
    @GetMapping("/import/template")
    public ResponseEntity<byte[]> downloadImportTemplate() {
        log.info("Received request to download IA import template");
        byte[] templateBytes = service.generateImportTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(
                MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename("industry_association_import_template.xlsx")
                        .build());
        return ResponseEntity.ok().headers(headers).body(templateBytes);
    }
}
