package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.calendar.Calendar;
import nz.ac.canterbury.seng302.homehelper.entity.calendar.CalendarCell;
import nz.ac.canterbury.seng302.homehelper.entity.calendar.CalendarItem;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.Month;
import java.util.*;
import java.util.stream.Collectors;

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
     * @param year  the year for which to generate the calendar.
     * @param month the month for which to generate the calendar.
     * @param items a list of CalendarItem to include in the calendar.
     * @return a Calendar object containing the calendar grid, month names, year, and items.
     * @throws DateTimeException if the given year and month are out of bounds.
     */
    public Calendar generateCalendar(int year, int month, List<CalendarItem> items) throws DateTimeException {
        LocalDate today = LocalDate.now();
        LocalDate firstOfMonth = LocalDate.of(year, month, 1);
        int daysOfMonth = firstOfMonth.lengthOfMonth();
        int firstDayOfWeek = firstOfMonth.getDayOfWeek().getValue() % 7;

        List<CalendarCell> cells = new ArrayList<>();
        Map<LocalDate, List<CalendarItem>> itemsByDate = items.stream()
                .filter(item -> item.getDate() != null)
                .collect(Collectors.groupingBy(CalendarItem::getDate));

        // padding before the first day
        for (int i = 0; i < firstDayOfWeek; i++) {
            cells.add(null);
        }

        // days of the month
        for (int i = 1; i <= daysOfMonth; i++) {
            LocalDate date = LocalDate.of(year, month, i);
            cells.add(new CalendarCell(
                    date,
                    itemsByDate.getOrDefault(date, List.of()),
                    date.getMonth() == today.getMonth() && date.getYear() == today.getYear(),
                    date.equals(today)));
        }

        // padding after to complete the last week
        while (cells.size() % 7 != 0) {
            cells.add(null);
        }

        Month currentMonth = firstOfMonth.getMonth();
        Month previousMonth = firstOfMonth.minusMonths(1).getMonth();
        Month nextMonth = firstOfMonth.plusMonths(1).getMonth();

        return new Calendar(
                cells,
                currentMonth,
                previousMonth,
                nextMonth,
                year,
                ServletUriComponentsBuilder::fromCurrentRequest
        );
    }
}

