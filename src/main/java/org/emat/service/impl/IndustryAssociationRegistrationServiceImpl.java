package org.emat.service.impl;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.emat.dto.ApprovalRequest;
import org.emat.dto.CreateIndustryAssociationRegistrationRequest;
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
import org.springframework.transaction.annotation.Transactional;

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
}
