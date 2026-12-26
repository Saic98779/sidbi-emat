package org.emat.controller;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.emat.dto.AdditionalBudgetRequest;
import org.emat.dto.AdditionalBudgetResponse;
import org.emat.dto.ApiResponse;
import org.emat.dto.StageUpdateRequest;
import org.emat.service.AdditionalBudgetService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/additional-budgets")
@RequiredArgsConstructor
@Slf4j
public class AdditionalBudgetController {

    private final AdditionalBudgetService additionalBudgetService;

    @PostMapping
    @PreAuthorize(
            "hasAnyRole(@endpointRolePolicyService.resolveRoles('additionalBudgetCreate'))")
    public ResponseEntity<ApiResponse<AdditionalBudgetResponse>> create(
            @RequestBody AdditionalBudgetRequest request) {
        log.info(
                "Received request to create additional budget for registration ID: {}",
                request.getRegistrationId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        ApiResponse.created(
                                "Additional budget created successfully",
                                additionalBudgetService.create(request)));
    }

    @GetMapping("/{id}")
    @PreAuthorize(
            "hasAnyRole(@endpointRolePolicyService.resolveRoles('additionalBudgetRead'))")
    public ResponseEntity<ApiResponse<AdditionalBudgetResponse>> getById(@PathVariable Long id) {
        log.info("Received request to fetch additional budget with ID: {}", id);
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Additional budget fetched successfully",
                        additionalBudgetService.getById(id)));
    }

    @GetMapping("/registration/{registrationId}")
    @PreAuthorize(
            "hasAnyRole(@endpointRolePolicyService.resolveRoles('additionalBudgetRead'))")
    public ResponseEntity<ApiResponse<List<AdditionalBudgetResponse>>> getAllByRegistrationId(
            @PathVariable Long registrationId) {
        log.info(
                "Received request to fetch all additional budgets for registration ID: {}",
                registrationId);
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Additional budgets fetched successfully",
                        additionalBudgetService.getAllByRegistrationId(registrationId)));
    }

    @PutMapping("/{id}")
    @PreAuthorize(
            "hasAnyRole(@endpointRolePolicyService.resolveRoles('additionalBudgetUpdate'))")
    public ResponseEntity<ApiResponse<AdditionalBudgetResponse>> update(
            @PathVariable Long id, @RequestBody AdditionalBudgetRequest request) {
        log.info("Received request to update additional budget with ID: {}", id);
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Additional budget updated successfully",
                        additionalBudgetService.update(id, request)));
    }

    @PatchMapping("/{id}/stage")
    @PreAuthorize(
            "hasAnyRole(@endpointRolePolicyService.resolveRoles('additionalBudgetStageUpdate'))")
    public ResponseEntity<ApiResponse<AdditionalBudgetResponse>> updateStage(
            @PathVariable Long id, @Valid @RequestBody StageUpdateRequest request) {
        log.info("Received request to update stage of additional budget with ID: {}", id);
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Additional budget stage updated successfully",
                        additionalBudgetService.updateStage(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize(
            "hasAnyRole(@endpointRolePolicyService.resolveRoles('additionalBudgetDelete'))")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        log.info("Received request to delete additional budget with ID: {}", id);
        additionalBudgetService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Additional budget deleted successfully", null));
    }
}
