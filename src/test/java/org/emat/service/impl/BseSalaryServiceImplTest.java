package org.emat.service.impl;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.emat.dto.BseSalaryRequest;
import org.emat.dto.BseSalaryResponse;
import org.emat.dto.BseSalaryUpdateRequest;
import org.emat.entity.BseSalary;
import org.emat.entity.User;
import org.emat.enums.Role;
import org.emat.mapper.BseSalaryMapper;
import org.emat.repository.BseSalaryRepository;
import org.emat.repository.IndustryAssociationRegistrationRepository;
import org.emat.service.StageService;
import org.emat.util.CommonUtil;
import org.emat.validator.BseSalaryValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.data.repository.query.parser.PartTree;
import org.springframework.security.access.AccessDeniedException;

class BseSalaryServiceImplTest {

    private final BseSalaryRepository repository = mock(BseSalaryRepository.class);
    private final CommonUtil commonUtil = mock(CommonUtil.class);
    private final BseSalaryValidator validator = mock(BseSalaryValidator.class);
    private final BseSalaryServiceImpl service =
            new BseSalaryServiceImpl(
                    repository,
                    mock(IndustryAssociationRegistrationRepository.class),
                    new BseSalaryMapper(),
                    validator,
                    mock(StageService.class),
                    commonUtil);

    @Test
    void agencyGetsOnlyItsOwnNotes() {
        logInAs(Role.MANPOWER_AGENCY);
        when(repository.findByVendor_User_Id(7L)).thenReturn(List.of(salary(1L)));

        assertEquals(List.of(1L), ids(service.getAll()));
        verify(repository, never()).findAll();
    }

    @ParameterizedTest
    @EnumSource(value = Role.class, names = "MANPOWER_AGENCY", mode = EnumSource.Mode.EXCLUDE)
    void otherRolesStillGetAllNotes(Role role) {
        logInAs(role);
        when(repository.findAll()).thenReturn(List.of(salary(1L), salary(2L)));

        assertEquals(List.of(1L, 2L), ids(service.getAll()));
    }

    @Test
    void unknownUserGetsNothing() {
        when(commonUtil.resolveCurrentUser()).thenReturn(Optional.empty());

        assertThrows(AccessDeniedException.class, service::getAll);
        verifyNoInteractions(repository);
    }

    /** The query is derived from the method name, so check that it matches the entities. */
    @Test
    void agencyQueryMatchesEntityFields() {
        assertDoesNotThrow(() -> new PartTree("findByVendor_User_Id", BseSalary.class));
    }

    @Test
    void doesNotSaveSecondSalaryForSameMonth() {
        when(validator.getByIdOrThrow(1L)).thenReturn(salary(1L));
        doThrow(new IllegalArgumentException("already added"))
                .when(validator)
                .validateSalaryPaidOncePerMonth(any());
        BseSalaryUpdateRequest update = new BseSalaryUpdateRequest();
        update.setSalaryMonth("June");

        assertThrows(
                IllegalArgumentException.class, () -> service.create(new BseSalaryRequest()));
        assertThrows(IllegalArgumentException.class, () -> service.update(1L, update));
        verify(repository, never()).save(any());
    }

    private void logInAs(Role role) {
        User user = new User();
        user.setId(7L);
        user.setRole(role);
        when(commonUtil.resolveCurrentUser()).thenReturn(Optional.of(user));
    }

    private static BseSalary salary(Long id) {
        BseSalary salary = new BseSalary();
        salary.setId(id);
        return salary;
    }

    private static List<Long> ids(List<BseSalaryResponse> responses) {
        return responses.stream().map(BseSalaryResponse::getId).toList();
    }
}
