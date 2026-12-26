package org.emat.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.emat.dto.BseIndustryAssociationResponse;
import org.emat.dto.BseRecommendationResponse;
import org.emat.dto.CreateBseRecommendationRequest;
import org.emat.dto.CreateUserRequest;
import org.emat.dto.UpdateBseRecommendationRequest;
import org.emat.entity.IndustryAssociationBseRecommendation;
import org.emat.entity.IndustryAssociationRegistration;
import org.emat.entity.User;
import org.emat.entity.Vendor;
import org.emat.enums.Role;
import org.emat.mapper.IndustryAssociationAppraisalMapper;
import org.emat.mapper.IndustryAssociationBseRecommendationMapper;
import org.emat.mapper.IndustryAssociationRegistrationMapper;
import org.emat.repository.IndustryAssociationAppraisalRepository;
import org.emat.repository.IndustryAssociationBseRecommendationRepository;
import org.emat.repository.UserRepository;
import org.emat.service.IndustryAssociationBseRecommendationService;
import org.emat.service.UserService;
import org.emat.util.CommonUtil;
import org.emat.validator.IndustryAssociationBseRecommendationValidator;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Slf4j
public class IndustryAssociationBseRecommendationServiceImpl
        implements IndustryAssociationBseRecommendationService {

    private static final String RECOMMENDED = "Selected";
    private static final String DEFAULT_BSE_PASSWORD = "Password@123";

    private final IndustryAssociationBseRecommendationRepository bseRecommendationRepository;
    private final IndustryAssociationAppraisalRepository appraisalRepository;
    private final IndustryAssociationBseRecommendationMapper bseRecommendationMapper;
    private final IndustryAssociationRegistrationMapper registrationMapper;
    private final IndustryAssociationAppraisalMapper appraisalMapper;
    private final IndustryAssociationBseRecommendationValidator bseRecommendationValidator;
    private final UserRepository userRepository;
    private final UserService userService;
    private final CommonUtil commonUtil;

    @Override
    @Transactional
    public BseRecommendationResponse createBseRecommendation(
            CreateBseRecommendationRequest request) {
        log.info("Creating BSE recommendation for registration: {}", request.getRegistrationId());

        IndustryAssociationRegistration registration =
                bseRecommendationValidator.getRegistrationOrThrow(request.getRegistrationId());
        bseRecommendationValidator.validateEmailUniquenessForCreate(request.getEmailId());
        Vendor vendor = bseRecommendationValidator.getVendorOrNull(request.getVendorId());

        IndustryAssociationBseRecommendation bseRecommendation =
                bseRecommendationMapper.toEntity(
                        request, registration, vendor, commonUtil.getCurrentUsername());

        IndustryAssociationBseRecommendation saved =
                bseRecommendationRepository.save(bseRecommendation);
        log.info("BSE recommendation created successfully with ID: {}", saved.getId());

        createBseUserIfRecommended(saved);

        return bseRecommendationMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BseRecommendationResponse> getAllBseRecommendations() {
        log.info("Fetching all BSE recommendations");
        return bseRecommendationRepository.findByIsActiveTrue().stream()
                .map(bseRecommendationMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BseRecommendationResponse getBseRecommendationById(Long id) {
        log.info("Fetching BSE recommendation with ID: {}", id);
        IndustryAssociationBseRecommendation bseRecommendation =
                bseRecommendationValidator.getActiveRecommendationOrThrow(id);
        return bseRecommendationMapper.toResponse(bseRecommendation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BseRecommendationResponse> getBseRecommendationsByRegistration(
            Long registrationId) {
        log.info("Fetching BSE recommendations for registration: {}", registrationId);
        return bseRecommendationRepository.findByRegistrationId(registrationId).stream()
                .map(bseRecommendationMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public BseRecommendationResponse updateBseRecommendation(
            Long id, UpdateBseRecommendationRequest request) {
        log.info("Updating BSE recommendation with ID: {}", id);

        IndustryAssociationBseRecommendation bseRecommendation =
                bseRecommendationValidator.getActiveRecommendationOrThrow(id);
        bseRecommendationValidator.validateEmailUniquenessForUpdate(
                bseRecommendation, request.getEmailId());
        Vendor vendor = bseRecommendationValidator.getVendorOrNull(request.getVendorId());

        bseRecommendationMapper.applyUpdateRequest(
                request, bseRecommendation, vendor, commonUtil.getCurrentUsername());

        IndustryAssociationBseRecommendation updated =
                bseRecommendationRepository.save(bseRecommendation);
        log.info("BSE recommendation updated successfully with ID: {}", id);

        createBseUserIfRecommended(updated);

        return bseRecommendationMapper.toResponse(updated);
    }

    /**
     * Creates the BSE login once the committee has recommended the candidate. Works on the saved
     * record, not the request, so it also applies when the email is added after the approval.
     */
    private void createBseUserIfRecommended(IndustryAssociationBseRecommendation bse) {
        String committeeRecommendation = bse.getCommitteeRecommendation();
        if (!StringUtils.hasText(committeeRecommendation)) {
            return;
        }
        if (!RECOMMENDED.equalsIgnoreCase(committeeRecommendation.trim())) {
            log.info(
                    "Skipping BSE user creation for recommendation {}: committee recommendation is"
                            + " not '{}'",
                    bse.getId(),
                    RECOMMENDED);
            return;
        }
        if (!StringUtils.hasText(bse.getEmailId())) {
            log.warn(
                    "Skipping BSE user creation for recommendation {}: emailId is not provided",
                    bse.getId());
            return;
        }
        String emailId = bse.getEmailId().trim();
        if (userRepository.existsByUsername(emailId)
                || userRepository.findFirstByEmailIgnoreCase(emailId).isPresent()) {
            log.info(
                    "Skipping BSE user creation for recommendation {}: user already exists",
                    bse.getId());
            return;
        }

        CreateUserRequest userRequest = new CreateUserRequest();
        userRequest.setUsername(emailId);
        userRequest.setPassword(DEFAULT_BSE_PASSWORD);
        userRequest.setEmail(emailId);
        userRequest.setFirstName(bse.getBseName());
        userRequest.setContactNo(bse.getMobileNumber());
        userRequest.setRole(Role.BSE);
        userRequest.setDistrict(bse.getDistrict());
        userRequest.setState(bse.getState());
        userService.createUser(userRequest);
        log.info("Created BSE user for recommendation {}", bse.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BseRecommendationResponse> searchByBseName(String bseName) {
        log.info("Searching BSE recommendations by name: {}", bseName);
        return bseRecommendationRepository
                .findByBseNameContainingIgnoreCaseAndIsActiveTrue(bseName)
                .stream()
                .map(bseRecommendationMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BseRecommendationResponse> getByGtRecommendation(boolean isRecommended) {
        List<IndustryAssociationBseRecommendation> list =
                isRecommended
                        ? bseRecommendationRepository
                                .findByGtRecommendationIsNotNullAndIsActiveTrue()
                        : bseRecommendationRepository.findByGtRecommendationIsNullAndIsActiveTrue();
        return list.stream().map(bseRecommendationMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BseRecommendationResponse> getByPmuRecommendation(boolean isRecommended) {
        List<IndustryAssociationBseRecommendation> list =
                isRecommended
                        ? bseRecommendationRepository
                                .findByPmuRecommendationIsNotNullAndIsActiveTrue()
                        : bseRecommendationRepository
                                .findByPmuRecommendationIsNullAndIsActiveTrue();
        return list.stream().map(bseRecommendationMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BseRecommendationResponse> getByHoRecommendation(boolean isRecommended) {
        List<IndustryAssociationBseRecommendation> list =
                isRecommended
                        ? bseRecommendationRepository
                                .findByHoRecommendationIsNotNullAndIsActiveTrue()
                        : bseRecommendationRepository.findByHoRecommendationIsNullAndIsActiveTrue();
        return list.stream().map(bseRecommendationMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BseRecommendationResponse> getByMappedStatus(Boolean iaMapped) {
        return bseRecommendationRepository.findByIaMappedAndIsActiveTrue(iaMapped).stream()
                .map(bseRecommendationMapper::toResponse)
                .toList();
    }


    @Override
    public List<BseRecommendationResponse> getSelectedBseByVendor(Long vendorId) {
        return bseRecommendationRepository
                .findByVendorId(vendorId)
                .stream()
                .map(bseRecommendationMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public BseRecommendationResponse reassignIa(Long bseId, Long registrationId) {
        log.info("Re-assigning BSE recommendation {} to IA {}", bseId, registrationId);

        IndustryAssociationBseRecommendation bse =
                bseRecommendationValidator.getActiveRecommendationOrThrow(bseId);
        IndustryAssociationRegistration newRegistration =
                bseRecommendationValidator.getRegistrationOrThrow(registrationId);

        bse.setRegistration(newRegistration);
        bse.setIaMapped(false);
        bse.setIaSelected(false);

        IndustryAssociationBseRecommendation saved = bseRecommendationRepository.save(bse);
        log.info(
                "BSE recommendation {} re-assigned to IA {} successfully",
                bseId,
                registrationId);
        return bseRecommendationMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BseIndustryAssociationResponse> getIndustryAssociationsForCurrentBse() {
        User currentUser =
                commonUtil
                        .resolveCurrentUser()
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "Authenticated user not found"));

        if (currentUser.getRole() != Role.BSE) {
            throw new AccessDeniedException("BSE role required");
        }

        String username = currentUser.getUsername();
        String email =
                StringUtils.hasText(currentUser.getEmail())
                        ? currentUser.getEmail()
                        : username;


        return bseRecommendationRepository
                .findActiveRegistrationsByBseIdentity(username, email)
                .stream()
                .map(
                        registration ->
                                BseIndustryAssociationResponse.builder()
                                        .registration(registrationMapper.toResponse(registration))
                                        .appraisal(
                                                appraisalRepository
                                                        .findByRegistrationId(registration.getId())
                                                        .map(appraisalMapper::toResponse)
                                                        .orElse(null))
                                        .build())
                .toList();
    }
}
