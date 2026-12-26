package org.emat.validator;

import lombok.RequiredArgsConstructor;
import org.emat.entity.IndustryAssociationBseRecommendation;
import org.emat.entity.IndustryAssociationRegistration;
import org.emat.entity.Vendor;
import org.emat.exception.EntityNotFoundException;
import org.emat.repository.IndustryAssociationBseRecommendationRepository;
import org.emat.repository.IndustryAssociationRegistrationRepository;
import org.emat.repository.VendorRepository;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class IndustryAssociationBseRecommendationValidator {

    private static final String REGISTRATION_NOT_FOUND_MESSAGE =
            "Industry Association Registration not found with ID: ";
    private static final String BSE_RECOMMENDATION_NOT_FOUND_MESSAGE =
            "BSE Recommendation not found with ID: ";
    private static final String VENDOR_NOT_FOUND_MESSAGE = "Vendor not found with ID: ";
    private static final String DUPLICATE_EMAIL_MESSAGE = "Email ID already exists";

    private final IndustryAssociationBseRecommendationRepository bseRecommendationRepository;
    private final IndustryAssociationRegistrationRepository registrationRepository;
    private final VendorRepository vendorRepository;

    public IndustryAssociationRegistration getRegistrationOrThrow(Long registrationId) {
        return registrationRepository
                .findById(registrationId)
                .orElseThrow(
                        () ->
                                new EntityNotFoundException(
                                        REGISTRATION_NOT_FOUND_MESSAGE + registrationId));
    }

    public IndustryAssociationBseRecommendation getActiveRecommendationOrThrow(Long id) {
        return bseRecommendationRepository
                .findByIdAndIsActiveTrue(id)
                .orElseThrow(
                        () ->
                                new EntityNotFoundException(
                                        BSE_RECOMMENDATION_NOT_FOUND_MESSAGE + id));
    }

    public void validateEmailUniquenessForCreate(String emailId) {
        if (StringUtils.hasText(emailId)
                && bseRecommendationRepository.existsByEmailIdIgnoreCaseAndIsActiveTrue(
                        emailId.trim())) {
            throw new IllegalArgumentException(DUPLICATE_EMAIL_MESSAGE);
        }
    }

    /**
     * Only a changed email is checked, so records that already share an email can still be updated
     * in their other fields.
     */
    public void validateEmailUniquenessForUpdate(
            IndustryAssociationBseRecommendation existing, String newEmailId) {
        if (!StringUtils.hasText(newEmailId)) {
            return;
        }
        String emailId = newEmailId.trim();
        if (existing.getEmailId() != null
                && emailId.equalsIgnoreCase(existing.getEmailId().trim())) {
            return;
        }
        if (bseRecommendationRepository.existsByEmailIdIgnoreCaseAndIdNotAndIsActiveTrue(
                emailId, existing.getId())) {
            throw new IllegalArgumentException(DUPLICATE_EMAIL_MESSAGE);
        }
    }

    public Vendor getVendorOrNull(Long vendorId) {
        if (vendorId == null) {
            return null;
        }
        return vendorRepository
                .findById(vendorId)
                .orElseThrow(() -> new EntityNotFoundException(VENDOR_NOT_FOUND_MESSAGE + vendorId));
    }
}
