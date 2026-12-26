package org.emat.validator;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.emat.entity.IndustryAssociationBseRecommendation;
import org.emat.repository.IndustryAssociationBseRecommendationRepository;
import org.emat.repository.IndustryAssociationRegistrationRepository;
import org.emat.repository.VendorRepository;
import org.junit.jupiter.api.Test;

class IndustryAssociationBseRecommendationValidatorTest {

    private static final String TAKEN = "taken@example.com";

    private final IndustryAssociationBseRecommendationRepository repository =
            mock(IndustryAssociationBseRecommendationRepository.class);
    private final IndustryAssociationBseRecommendationValidator validator =
            new IndustryAssociationBseRecommendationValidator(
                    repository,
                    mock(IndustryAssociationRegistrationRepository.class),
                    mock(VendorRepository.class));

    @Test
    void createRejectsTakenEmail() {
        when(repository.existsByEmailIdIgnoreCaseAndIsActiveTrue(TAKEN)).thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> validator.validateEmailUniquenessForCreate(TAKEN));
    }

    @Test
    void updateRejectsEmailOfAnotherRecord() {
        when(repository.existsByEmailIdIgnoreCaseAndIdNotAndIsActiveTrue(TAKEN, 1L))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> validator.validateEmailUniquenessForUpdate(record("own@example.com"), TAKEN));
    }

    @Test
    void updateAllowsFreeEmail() {
        assertDoesNotThrow(
                () ->
                        validator.validateEmailUniquenessForUpdate(
                                record("own@example.com"), "free@example.com"));
    }

    @Test
    void updateSkipsCheckForUnchangedOrMissingEmail() {
        validator.validateEmailUniquenessForUpdate(record("own@example.com"), "OWN@example.com");
        validator.validateEmailUniquenessForUpdate(record("own@example.com"), null);

        verifyNoInteractions(repository);
    }

    private static IndustryAssociationBseRecommendation record(String email) {
        return IndustryAssociationBseRecommendation.builder().id(1L).emailId(email).build();
    }
}
