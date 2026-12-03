package com.pixelsms.app;

import java.time.LocalDate;
import java.time.MonthDay;
import java.util.Map;

final class FestivalCalendar {
    static final int DIWALI = 3, CHRISTMAS = 4, SANKRANTHI = 5, BHOGI = 6, KANUMA = 7, HALLOWEEN = 8;
    private static final Map<Integer, LocalDate> DIWALI_DATES = Map.of(
        2026, LocalDate.of(2026, 11, 8), 2027, LocalDate.of(2027, 10, 29));
    // Andhra Pradesh state calendar (2026) and High Court calendar (2027).
    private static final Map<Integer, LocalDate> SANKRANTHI_DATES = Map.of(
        2026, LocalDate.of(2026, 1, 15), 2027, LocalDate.of(2027, 1, 15));

    static int festivalOn(LocalDate date) {
        if (MonthDay.from(date).equals(MonthDay.of(12, 25))) return CHRISTMAS;
        if (date.equals(DIWALI_DATES.get(date.getYear()))) return DIWALI;
        if (MonthDay.from(date).equals(MonthDay.of(10, 31))) return HALLOWEEN;
        int newFestival = switch (date.toString()) {
            case "2026-03-04", "2027-03-22" -> NewFestival.HOLI;
            case "2026-03-19", "2027-04-07" -> NewFestival.UGADI;
            case "2026-09-14", "2027-09-04" -> NewFestival.GANESH;
            case "2026-08-26", "2027-09-12" -> NewFestival.ONAM;
            default -> -1;
        };
        if (newFestival >= 0) return newFestival;
        LocalDate navaratri = switch (date.getYear()) {
            case 2026 -> LocalDate.of(2026, 10, 11);
            case 2027 -> LocalDate.of(2027, 9, 30);
            default -> null;
        };
        if (navaratri != null) {
            long day = java.time.temporal.ChronoUnit.DAYS.between(navaratri, date);
            if (day >= 0 && day < 9) return NewFestival.NAVARATRI + (int) day;
        }
        LocalDate harvest = SANKRANTHI_DATES.get(date.getYear());
        if (harvest == null) return -1;
        if (date.equals(harvest.minusDays(1))) return BHOGI;
        if (date.equals(harvest)) return SANKRANTHI;
        return date.equals(harvest.plusDays(1)) ? KANUMA : -1;
    }

    static int resolve(LocalDate date, int manual, boolean automatic, String overrideDay) {
        int festival = festivalOn(date);
        return automatic && festival >= 0 && !date.toString().equals(overrideDay) ? festival : manual;
    }

    static LocalDate nextChange(LocalDate date) {
        int current = festivalOn(date);
        LocalDate candidate = date.plusDays(1);
        while (festivalOn(candidate) == current) candidate = candidate.plusDays(1);
        return candidate;
    }
}
