package org.emat.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.emat.dto.CreateBseRecommendationRequest;
import org.emat.dto.CreateUserRequest;
import org.emat.dto.UpdateBseRecommendationRequest;
import org.emat.entity.IndustryAssociationBseRecommendation;
import org.emat.entity.IndustryAssociationRegistration;
import org.emat.entity.User;
import org.emat.enums.Role;
import org.emat.mapper.IndustryAssociationAppraisalMapper;
import org.emat.mapper.IndustryAssociationBseRecommendationMapper;
import org.emat.mapper.IndustryAssociationRegistrationMapper;
import org.emat.repository.IndustryAssociationAppraisalRepository;
import org.emat.repository.IndustryAssociationBseRecommendationRepository;
import org.emat.repository.UserRepository;
import org.emat.service.UserService;
import org.emat.util.CommonUtil;
import org.emat.validator.IndustryAssociationBseRecommendationValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

class IndustryAssociationBseRecommendationServiceImplTest {

    private static final String EMAIL = "bse@example.com";

    private final IndustryAssociationBseRecommendationRepository repository =
            mock(IndustryAssociationBseRecommendationRepository.class);
    private final IndustryAssociationBseRecommendationValidator validator =
            mock(IndustryAssociationBseRecommendationValidator.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final UserService userService = mock(UserService.class);
    private final IndustryAssociationBseRecommendationServiceImpl service =
            new IndustryAssociationBseRecommendationServiceImpl(
                    repository,
                    mock(IndustryAssociationAppraisalRepository.class),
                    new IndustryAssociationBseRecommendationMapper(),
                    mock(IndustryAssociationRegistrationMapper.class),
                    mock(IndustryAssociationAppraisalMapper.class),
                    validator,
                    userRepository,
                    userService,
                    mock(CommonUtil.class));

    @BeforeEach
    void setUp() {
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Recommended", "RECOMMENDED", "recommended", " Recommended "})
    void approvalCreatesBseUser(String value) {
        existing(null, EMAIL);

        service.updateBseRecommendation(1L, approval(value));

        assertUserCreated();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "Not Recommended", "Rejected"})
    void otherValuesDoNotCreateUser(String value) {
        existing(null, EMAIL);

        service.updateBseRecommendation(1L, approval(value));

        verifyNoInteractions(userService);
    }

    @Test
    void emailAddedAfterApprovalCreatesUser() {
        existing("Recommended", null);

        service.updateBseRecommendation(
                1L, UpdateBseRecommendationRequest.builder().emailId(EMAIL).build());

        assertUserCreated();
    }

    @Test
    void recordCreatedAsRecommendedCreatesUser() {
        when(validator.getRegistrationOrThrow(5L))
                .thenReturn(new IndustryAssociationRegistration());

        service.createBseRecommendation(
                CreateBseRecommendationRequest.builder()
                        .registrationId(5L)
                        .emailId(EMAIL)
                        .committeeRecommendation("Recommended")
                        .build());

        assertUserCreated();
    }

    @Test
    void existingUserIsNotCreatedAgain() {
        existing(null, EMAIL);
        when(userRepository.findFirstByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(new User()));

        service.updateBseRecommendation(1L, approval("Recommended"));

        verifyNoInteractions(userService);
    }

    @Test
    void missingEmailDoesNotFailTheApproval() {
        existing(null, null);

        service.updateBseRecommendation(1L, approval("Recommended"));

        verifyNoInteractions(userService);
    }

    private void existing(String committeeRecommendation, String email) {
        when(validator.getActiveRecommendationOrThrow(1L))
                .thenReturn(
                        IndustryAssociationBseRecommendation.builder()
                                .id(1L)
                                .registration(new IndustryAssociationRegistration())
                                .committeeRecommendation(committeeRecommendation)
                                .emailId(email)
                                .build());
    }

    private static UpdateBseRecommendationRequest approval(String value) {
        return UpdateBseRecommendationRequest.builder().committeeRecommendation(value).build();
    }

    private void assertUserCreated() {
        ArgumentCaptor<CreateUserRequest> request =
                ArgumentCaptor.forClass(CreateUserRequest.class);
        verify(userService).createUser(request.capture());
        assertEquals(EMAIL, request.getValue().getUsername());
        assertEquals(EMAIL, request.getValue().getEmail());
        assertEquals(Role.BSE, request.getValue().getRole());
    }
}
