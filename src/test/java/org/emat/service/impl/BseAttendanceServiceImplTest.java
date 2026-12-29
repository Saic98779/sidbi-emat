package org.emat.service.impl;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.emat.dto.BseWorkingDaysResponse;
import org.emat.entity.IndustryAssociationBseRecommendation;
import org.emat.entity.User;
import org.emat.enums.Role;
import org.emat.mapper.BseAttendanceMapper;
import org.emat.repository.BseAttendanceRepository;
import org.emat.repository.BseAttendanceRepository.BseWorkingDays;
import org.emat.repository.IndustryAssociationBseRecommendationRepository;
import org.emat.util.CommonUtil;
import org.emat.validator.BseAttendanceValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.data.repository.query.parser.PartTree;
import org.springframework.security.access.AccessDeniedException;

class BseAttendanceServiceImplTest {

    private final BseAttendanceRepository attendance = mock(BseAttendanceRepository.class);
    private final IndustryAssociationBseRecommendationRepository bses =
            mock(IndustryAssociationBseRecommendationRepository.class);
    private final CommonUtil commonUtil = mock(CommonUtil.class);
    private final BseAttendanceServiceImpl service =
            new BseAttendanceServiceImpl(
                    attendance,
                    new BseAttendanceMapper(),
                    mock(BseAttendanceValidator.class),
                    bses,
                    commonUtil);

    @Test
    void returnsEveryBseOfTheAgencyIncludingThoseWithoutAttendance() {
        logInAs(Role.MANPOWER_AGENCY);
        when(bses.findByVendor_User_IdAndIsActiveTrueOrderByBseNameAsc(7L))
                .thenReturn(List.of(bse(1L, "Asha"), bse(2L, "Ravi")));
        List<BseWorkingDays> counts = List.of(count(1L, 21L));
        // December also covers the change of year
        when(attendance.countWorkingDaysByAgencyUser(
                        7L, LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 1)))
                .thenReturn(counts);

        List<BseWorkingDaysResponse> expected =
                List.of(response(1L, "Asha", 21), response(2L, "Ravi", 0));
        assertEquals(expected, service.getWorkingDaysForCurrentAgency("December", 2026));
        assertEquals(expected, service.getWorkingDaysForCurrentAgency("2026-12", null));
    }

    @Test
    void rejectsInvalidMonth() {
        logInAs(Role.MANPOWER_AGENCY);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.getWorkingDaysForCurrentAgency("13", 2026));
        assertThrows(
                IllegalArgumentException.class,
                () -> service.getWorkingDaysForCurrentAgency("June", null));
        verifyNoInteractions(attendance, bses);
    }

    @ParameterizedTest
    @EnumSource(value = Role.class, names = "MANPOWER_AGENCY", mode = EnumSource.Mode.EXCLUDE)
    void otherRolesAreRejected(Role role) {
        logInAs(role);

        assertThrows(
                AccessDeniedException.class,
                () -> service.getWorkingDaysForCurrentAgency("June", 2026));
        verifyNoInteractions(attendance, bses);
    }

    /** The query is derived from the method name, so check that it matches the entities. */
    @Test
    void agencyBseQueryMatchesEntityFields() {
        assertDoesNotThrow(
                () ->
                        new PartTree(
                                "findByVendor_User_IdAndIsActiveTrueOrderByBseNameAsc",
                                IndustryAssociationBseRecommendation.class));
    }

    private void logInAs(Role role) {
        User user = new User();
        user.setId(7L);
        user.setRole(role);
        when(commonUtil.resolveCurrentUser()).thenReturn(Optional.of(user));
    }

    private static IndustryAssociationBseRecommendation bse(Long id, String name) {
        IndustryAssociationBseRecommendation bse = new IndustryAssociationBseRecommendation();
        bse.setId(id);
        bse.setBseName(name);
        return bse;
    }

    private static BseWorkingDays count(Long bseId, Long days) {
        BseWorkingDays count = mock(BseWorkingDays.class);
        when(count.getBseId()).thenReturn(bseId);
        when(count.getWorkingDays()).thenReturn(days);
        return count;
    }

    private static BseWorkingDaysResponse response(Long id, String name, int days) {
        return BseWorkingDaysResponse.builder()
                .bseId(id)
                .bseName(name)
                .salaryMonth("December")
                .salaryYear(2026)
                .workingDays(days)
                .build();
    }
}
