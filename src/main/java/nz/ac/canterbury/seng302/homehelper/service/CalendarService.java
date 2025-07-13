package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.entity.calendar.Calendar;
import nz.ac.canterbury.seng302.homehelper.entity.calendar.CalendarCell;
import nz.ac.canterbury.seng302.homehelper.entity.calendar.CalendarItem;
import nz.ac.canterbury.seng302.homehelper.exceptions.CalendarException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service responsible for generating a Calendar object for a specific month and year.
 */
@Service
public class CalendarService {

    private static final int MAXIMUM_YEAR = 2100;
    private static final int MINIMUM_YEAR = 1970;

    private final RenovationService renovationService;

    @Autowired
    public CalendarService(RenovationService renovationService) {
        this.renovationService = renovationService;
    }

    public Calendar generateTasksCalendar(Renovation renovation, int year, int month) {
        LocalDate firstOfMonth = LocalDate.of(year, month, 1);
        int daysOfMonth = firstOfMonth.lengthOfMonth();
        LocalDate lastOfMonth = LocalDate.of(year, month, daysOfMonth);
        List<Task> tasks = renovationService.getTasksByDateRange(firstOfMonth, lastOfMonth, renovation.getId());
        List<CalendarItem> calendarItems = tasks.stream().map(task -> (CalendarItem) task).toList();
        return generateCalendar(year, month, calendarItems);
    }

    /**
     * Generates a Calendar object for the given year, month, and items. The calendar is structured as a list of
     * LocalDate cells, padding with nulls at the beginning and end to ensure each row has 7 items. Only items which
     * occur in the specified year and month will be added.
     *
     * @param year  the year for which to generate the calendar.
     * @param month the month for which to generate the calendar.
     * @param items a list of CalendarItem to include in the calendar.
     * @return a Calendar object containing the calendar grid, month names, year, and items.
     * @throws CalendarException if the given year and month are out of bounds.
     */
    public Calendar generateCalendar(Integer year, Integer month, List<CalendarItem> items) throws CalendarException {
        // set defaults if given year and month are null
        if (month == null)
            month = LocalDate.now().getMonthValue();
        if (year == null)
            year = LocalDate.now().getYear();

        LocalDate firstOfMonth = parseFirstOfMonth(year, month);
        LocalDate today = LocalDate.now();
        int daysOfMonth = firstOfMonth.lengthOfMonth();
        int firstDayOfWeek = firstOfMonth.getDayOfWeek().getValue() % 7;

        List<CalendarCell> cells = new ArrayList<>();
        Map<LocalDate, List<CalendarItem>> itemsByDate = items.stream()
                .filter(item -> item.getDueDate() != null)
                .collect(Collectors.groupingBy(CalendarItem::getDueDate));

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
                year
        );
    }

    public void validateCalendarDate(Integer year, Integer month) throws CalendarException {
        LocalDate now = LocalDate.now();
        if (year == null) {
            year = now.getYear();
        }
        if (month == null) {
            month = now.getMonthValue();
        }
        parseFirstOfMonth(year, month);
    }

    private LocalDate parseFirstOfMonth(int year, int month) throws CalendarException {
        boolean yearInvalid = year < MINIMUM_YEAR || year > MAXIMUM_YEAR;
        boolean monthInvalid = month < 1 || month > 12;
        if (yearInvalid || monthInvalid) {
            throw new CalendarException(yearInvalid, monthInvalid);
        }

        return LocalDate.of(year, month, 1);
    }
}

