package org.emat.validator;

import lombok.RequiredArgsConstructor;
import org.emat.entity.AdditionalBudget;
import org.emat.entity.IndustryAssociationRegistration;
import org.emat.exception.EntityNotFoundException;
import org.emat.repository.AdditionalBudgetRepository;
import org.emat.repository.IndustryAssociationRegistrationRepository;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdditionalBudgetValidator {

    private static final String NOT_FOUND = "Additional budget not found with ID: ";
    private static final String REGISTRATION_NOT_FOUND = "Registration not found with ID: ";

    private final AdditionalBudgetRepository additionalBudgetRepository;
    private final IndustryAssociationRegistrationRepository registrationRepository;

    public AdditionalBudget getByIdOrThrow(Long id) {
        return additionalBudgetRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException(NOT_FOUND + id));
    }

    public IndustryAssociationRegistration getRegistrationOrThrow(Long registrationId) {
        return registrationRepository
                .findById(registrationId)
                .orElseThrow(
                        () -> new EntityNotFoundException(REGISTRATION_NOT_FOUND + registrationId));
    }
}
