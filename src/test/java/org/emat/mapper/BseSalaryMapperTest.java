package org.emat.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.emat.dto.BseSalaryRequest;
import org.emat.dto.BseSalaryResponse;
import org.emat.dto.BseSalaryUpdateRequest;
import org.emat.dto.MonthlySalaryDetailsUpdateRequest;
import org.emat.entity.BseSalary;
import org.emat.entity.MonthlySalaryDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BseSalaryMapperTest {

    private final BseSalaryMapper mapper = new BseSalaryMapper();
    private BseSalary salary;
    private MonthlySalaryDetails first;

    @BeforeEach
    void setUp() {
        salary = new BseSalary();
        first = addSavedRow(1L);
        addSavedRow(2L);
    }

    @Test
    void updatesMatchedRowAddsNewRowAndRemovesMissingRow() {
        update(row(1L, 25), row(null, 10));

        List<MonthlySalaryDetails> rows = salary.getMonthlySalaryDetails();
        assertEquals(2, rows.size());
        assertSame(first, rows.get(0));
        assertEquals(25, first.getWorkingDays());
        assertEquals("June", first.getSalaryMonth());
        assertNull(rows.get(1).getId());
        assertEquals(10, rows.get(1).getWorkingDays());
        assertSame(salary, rows.get(1).getBseSalary());
    }

    @Test
    void emptyListRemovesAllRows() {
        update();
        assertEquals(0, salary.getMonthlySalaryDetails().size());
    }

    @Test
    void rejectsUnknownAndRepeatedIds() {
        assertThrows(IllegalArgumentException.class, () -> update(row(99L, 1)));
        assertThrows(IllegalArgumentException.class, () -> update(row(1L, 1), row(1L, 2)));
    }

    @Test
    void savesAndReturnsTdsAndGstinReasons() {
        BseSalaryRequest request = new BseSalaryRequest();
        request.setTdsApplicable(false);
        request.setTdsNotApplicableReason("Below threshold");
        request.setGstinNotApplicableReason("Not registered");
        mapper.applyCreateFields(salary, request);
        assertTaxFields(false, "Below threshold", "Not registered");

        // Fields left out of an update keep their value
        BseSalaryUpdateRequest update = new BseSalaryUpdateRequest();
        mapper.applyUpdateFields(salary, update);
        assertTaxFields(false, "Below threshold", "Not registered");

        update.setTdsApplicable(true);
        update.setTdsNotApplicableReason("");
        update.setGstinNotApplicableReason("Exempt");
        mapper.applyUpdateFields(salary, update);
        assertTaxFields(true, "", "Exempt");
    }

    private void assertTaxFields(Boolean tds, String tdsReason, String gstinReason) {
        BseSalaryResponse response = mapper.toResponse(salary);
        assertEquals(tds, response.getTdsApplicable());
        assertEquals(tdsReason, response.getTdsNotApplicableReason());
        assertEquals(gstinReason, response.getGstinNotApplicableReason());
    }

    private void update(MonthlySalaryDetailsUpdateRequest... rows) {
        mapper.applyUpdateDetails(salary, List.of(rows), id -> null);
    }

    private MonthlySalaryDetails addSavedRow(Long id) {
        MonthlySalaryDetails detail = new MonthlySalaryDetails();
        detail.setId(id);
        detail.setBseSalary(salary);
        detail.setSalaryMonth("June");
        detail.setWorkingDays(20);
        salary.getMonthlySalaryDetails().add(detail);
        return detail;
    }

    private MonthlySalaryDetailsUpdateRequest row(Long id, int workingDays) {
        MonthlySalaryDetailsUpdateRequest request = new MonthlySalaryDetailsUpdateRequest();
        request.setId(id);
        request.setWorkingDays(workingDays);
        return request;
    }
}
