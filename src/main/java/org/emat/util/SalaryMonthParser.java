package org.emat.util;

import java.time.Month;
import java.time.YearMonth;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads the free-text salary month and year, so that "June", "JUN", "6", "06" and "2026-06" are all
 * recognised as the same calendar month.
 */
public final class SalaryMonthParser {

    private static final Pattern YEAR = Pattern.compile("\\b\\d{4}\\b");
    private static final int SHORT_NAME_LENGTH = 3;

    private SalaryMonthParser() {}

    /** Returns empty if the month or the year is missing or not recognised. */
    public static Optional<YearMonth> parse(String month, Object year) {
        if (month == null) {
            return Optional.empty();
        }
        // The month text may carry its own year, e.g. "June 2026" or "2026-06"
        Matcher yearInMonth = YEAR.matcher(month);
        String yearText = year == null ? "" : year.toString().trim();
        if (yearText.isEmpty() && yearInMonth.find()) {
            yearText = yearInMonth.group();
        }
        int monthNumber = monthNumber(YEAR.matcher(month).replaceFirst(""));
        if (monthNumber == 0 || !yearText.matches("\\d{4}")) {
            return Optional.empty();
        }
        return Optional.of(YearMonth.of(Integer.parseInt(yearText), monthNumber));
    }

    private static int monthNumber(String text) {
        String value = text.replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
        if (value.matches("0?[1-9]|1[0-2]")) {
            return Integer.parseInt(value);
        }
        if (value.equals("SEPT")) {
            return Month.SEPTEMBER.getValue();
        }
        for (Month month : Month.values()) {
            String name = month.name();
            if (value.equals(name) || value.equals(name.substring(0, SHORT_NAME_LENGTH))) {
                return month.getValue();
            }
        }
        return 0;
    }
}
