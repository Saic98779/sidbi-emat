package org.emat.validator;

import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.emat.entity.BseSalary;
import org.emat.entity.IndustryAssociationBseRecommendation;
import org.emat.entity.MonthlySalaryDetails;
import org.emat.entity.Vendor;
import org.emat.exception.EntityNotFoundException;
import org.emat.repository.BseSalaryRepository;
import org.emat.repository.IndustryAssociationBseRecommendationRepository;
import org.emat.repository.VendorRepository;
import org.emat.util.SalaryMonthParser;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BseSalaryValidator {

    private static final String BSE_SALARY_NOT_FOUND_MESSAGE = "BseSalary not found with id: ";
    private static final String VENDOR_NOT_FOUND_MESSAGE = "Vendor not found with id: ";
    private static final String BSE_NOT_FOUND_MESSAGE = "BSE not found with id: ";

    private final BseSalaryRepository bseSalaryRepository;
    private final VendorRepository vendorRepository;
    private final IndustryAssociationBseRecommendationRepository bseRecommendationRepository;

    public BseSalary getByIdOrThrow(Long id) {
        return bseSalaryRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException(BSE_SALARY_NOT_FOUND_MESSAGE + id));
    }

    public Vendor getVendorOrThrow(Long id) {
        return vendorRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException(VENDOR_NOT_FOUND_MESSAGE + id));
    }

    public IndustryAssociationBseRecommendation getBseOrThrow(Long id) {
        return bseRecommendationRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException(BSE_NOT_FOUND_MESSAGE + id));
    }

    /**
     * Rejects a salary note that would pay a BSE more than once for the same calendar month, either
     * within the note itself or together with another active note. Must run in the transaction that
     * saves the note: the BSEs stay locked until it ends, so parallel requests cannot both pass.
     */
    public void validateSalaryPaidOncePerMonth(BseSalary note) {
        List<SalaryEntry> entries = salaryEntries(note);
        if (entries.isEmpty()) {
            return;
        }
        Set<Long> bseIds = new HashSet<>();
        entries.forEach(entry -> bseIds.add(entry.bseId()));

        Map<Long, String> bseNames = new HashMap<>();
        bseRecommendationRepository
                .lockAllByIds(bseIds)
                .forEach(bse -> bseNames.put(bse.getId(), bse.getBseName()));

        Set<SalaryEntry> paid = new HashSet<>();
        bseSalaryRepository.findActiveByBseIds(bseIds).stream()
                .filter(other -> !other.getId().equals(note.getId()))
                .forEach(other -> paid.addAll(salaryEntries(other)));

        for (SalaryEntry entry : entries) {
            String name = bseNames.get(entry.bseId());
            String bse = name == null || name.isBlank() ? "BSE" : "BSE " + name;
            YearMonth month =
                    entry.month()
                            .orElseThrow(
                                    () ->
                                            new IllegalArgumentException(
                                                    "A valid salary month and year are required for "
                                                            + bse));
            if (!paid.add(entry)) {
                throw new IllegalArgumentException(
                        "Salary for "
                                + bse
                                + " has already been added for "
                                + month.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH)
                                + " "
                                + month.getYear()
                                + ". A BSE can be paid only once in a month");
            }
        }
    }

    /**
     * One entry per detail row, using the note's month or year where the row has none. A BSE that is
     * only selected, without a detail row, counts for the note's month.
     */
    private static List<SalaryEntry> salaryEntries(BseSalary note) {
        List<SalaryEntry> entries = new ArrayList<>();
        Set<Long> bseIdsWithRow = new HashSet<>();
        if (note.getMonthlySalaryDetails() != null) {
            for (MonthlySalaryDetails row : note.getMonthlySalaryDetails()) {
                if (row.getBse() == null || Boolean.FALSE.equals(row.getIsActive())) {
                    continue;
                }
                String month = row.getSalaryMonth();
                Object year = row.getSalaryYear();
                bseIdsWithRow.add(row.getBse().getId());
                entries.add(
                        new SalaryEntry(
                                row.getBse().getId(),
                                SalaryMonthParser.parse(
                                        month == null || month.isBlank()
                                                ? note.getSalaryMonth()
                                                : month,
                                        year == null ? note.getSalaryYear() : year)));
            }
        }
        if (note.getSelectedBseIds() != null) {
            Optional<YearMonth> noteMonth =
                    SalaryMonthParser.parse(note.getSalaryMonth(), note.getSalaryYear());
            note.getSelectedBseIds().stream()
                    .filter(id -> id != null && !bseIdsWithRow.contains(id))
                    .distinct()
                    .forEach(id -> entries.add(new SalaryEntry(id, noteMonth)));
        }
        return entries;
    }

    private record SalaryEntry(Long bseId, Optional<YearMonth> month) {}
}
