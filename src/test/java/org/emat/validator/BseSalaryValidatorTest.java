package org.emat.validator;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import org.emat.entity.BseSalary;
import org.emat.entity.IndustryAssociationBseRecommendation;
import org.emat.entity.MonthlySalaryDetails;
import org.emat.repository.BseSalaryRepository;
import org.emat.repository.IndustryAssociationBseRecommendationRepository;
import org.emat.repository.VendorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;

class BseSalaryValidatorTest {

    private final BseSalaryRepository salaries = mock(BseSalaryRepository.class);
    private final IndustryAssociationBseRecommendationRepository bses =
            mock(IndustryAssociationBseRecommendationRepository.class);
    private final BseSalaryValidator validator =
            new BseSalaryValidator(salaries, mock(VendorRepository.class), bses);

    @BeforeEach
    void setUp() {
        when(bses.lockAllByIds(any())).thenReturn(List.of(bse(5L)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"June", "JUNE", " jun ", "6", "06", "2026-06", "June 2026"})
    void rejectsSecondSalaryInSameMonthHoweverMonthIsWritten(String month) {
        saved(withRow(note(1L, null, null), 5L, "June", 2026));

        IllegalArgumentException error =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> validate(withRow(note(null, null, null), 5L, month, 2026)));
        assertEquals(
                "Salary for BSE Asha has already been added for June 2026."
                        + " A BSE can be paid only once in a month",
                error.getMessage());
    }

    @Test
    void allowsOtherMonthOtherYearAndOtherBse() {
        saved(withRow(note(1L, null, null), 5L, "June", 2026));

        assertAllowed(withRow(note(null, null, null), 5L, "July", 2026));
        assertAllowed(withRow(note(null, null, null), 5L, "June", 2025));
        assertAllowed(withRow(note(null, null, null), 6L, "June", 2026));
    }

    @Test
    void rejectsSameBseTwiceInOneNote() {
        BseSalary note = withRow(note(null, null, null), 5L, "June", 2026);
        assertRejected(withRow(note, 5L, "Jun", 2026));
    }

    @Test
    void savedNoteDoesNotConflictWithItself() {
        BseSalary note = withRow(note(1L, null, null), 5L, "June", 2026);
        saved(note);
        assertAllowed(note);
    }

    @Test
    void selectedBseCountsForNoteMonthUnlessItHasItsOwnRow() {
        BseSalary selectedOnly = note(1L, "June", "2026");
        selectedOnly.getSelectedBseIds().add(5L);
        saved(selectedOnly);
        assertRejected(withRow(note(null, "June", "2026"), 5L, null, null));

        BseSalary selectedWithMayRow = withRow(note(null, "June", "2026"), 5L, "May", 2026);
        selectedWithMayRow.getSelectedBseIds().add(5L);
        assertAllowed(selectedWithMayRow);
    }

    @Test
    void requiresReadableMonthAndYear() {
        assertRejected(withRow(note(null, null, null), 5L, null, 2026));
        assertRejected(withRow(note(null, null, null), 5L, "June", null));
        assertRejected(withRow(note(null, null, null), 5L, "Juneish", 2026));
    }

    @Test
    void locksBseBeforeLookingForOtherNotes() {
        validate(withRow(note(null, null, null), 5L, "June", 2026));

        InOrder order = inOrder(bses, salaries);
        order.verify(bses).lockAllByIds(any());
        order.verify(salaries).findActiveByBseIds(any());
    }

    private void saved(BseSalary... notes) {
        when(salaries.findActiveByBseIds(any())).thenReturn(List.of(notes));
    }

    private void validate(BseSalary note) {
        validator.validateSalaryPaidOncePerMonth(note);
    }

    private void assertAllowed(BseSalary note) {
        assertDoesNotThrow(() -> validate(note));
    }

    private void assertRejected(BseSalary note) {
        assertThrows(IllegalArgumentException.class, () -> validate(note));
    }

    private static BseSalary note(Long id, String month, String year) {
        BseSalary note = new BseSalary();
        note.setId(id);
        note.setSalaryMonth(month);
        note.setSalaryYear(year);
        return note;
    }

    private static BseSalary withRow(BseSalary note, Long bseId, String month, Integer year) {
        MonthlySalaryDetails row = new MonthlySalaryDetails();
        row.setBseSalary(note);
        row.setBse(bse(bseId));
        row.setSalaryMonth(month);
        row.setSalaryYear(year);
        note.getMonthlySalaryDetails().add(row);
        return note;
    }

    private static IndustryAssociationBseRecommendation bse(Long id) {
        IndustryAssociationBseRecommendation bse = new IndustryAssociationBseRecommendation();
        bse.setId(id);
        bse.setBseName("Asha");
        return bse;
    }
}
