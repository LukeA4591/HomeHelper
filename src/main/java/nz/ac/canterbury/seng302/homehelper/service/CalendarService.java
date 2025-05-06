package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.calendar.Calendar;
import nz.ac.canterbury.seng302.homehelper.entity.calendar.CalendarItem;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;

/**
 * Service responsible for generating a Calendar object for a specific month and year.
 */
@Service
public class CalendarService {
    /**
     * Generates a Calendar object for the given year, month, and items. The calendar is structured as a list of
     * LocalDate cells, padding with nulls at the beginning and end to ensure each row has 7 items. Only items which
     * occur in the specified year and month will be added.
     *
     * @param year the year for which to generate the calendar.
     * @param month the month for which to generate the calendar.
     * @param items a list of CalendarItem to include in the calendar.
     * @return a Calendar object containing the calendar grid, month names, year, and items.
     */
    public Calendar generateCalendar(int year, int month, List<CalendarItem> items) {
        LocalDate firstOfMonth = LocalDate.of(year, month, 1);
        int daysOfMonth = firstOfMonth.lengthOfMonth();
        int firstDayOfWeek = firstOfMonth.getDayOfWeek().getValue() % 7;

        List<LocalDate> calendarCells = new ArrayList<>();
        for (int i = 0; i < firstDayOfWeek; i++) {
            calendarCells.add(null);
        }
        for (int i = 1; i <= daysOfMonth; i++) {
            calendarCells.add(LocalDate.of(year, month, i));
        }

        // ensure each row always has length 7 so the calendar does not have any blank spots
        while (calendarCells.size() % 7 != 0) {
            calendarCells.add(null);
        }

        Month currentMonth = firstOfMonth.getMonth();
        Month previousMonth = firstOfMonth.minusMonths(1).getMonth();
        Month nextMonth = firstOfMonth.plusMonths(1).getMonth();
        Map<LocalDate, List<CalendarItem>> itemsByDate = new HashMap<>();
        items.stream()
                .filter(item -> item.getDate() != null)
                .filter(item -> item.getDate().getMonth() == currentMonth)
                .forEach(item -> itemsByDate
                        .computeIfAbsent(item.getDate(), k -> new ArrayList<>())
                        .add(item));

        return new Calendar(
                calendarCells,
                itemsByDate,
                currentMonth.getDisplayName(TextStyle.FULL, Locale.ENGLISH),
                previousMonth.getDisplayName(TextStyle.FULL, Locale.ENGLISH),
                nextMonth.getDisplayName(TextStyle.FULL, Locale.ENGLISH),
                year
        );
    }
}

