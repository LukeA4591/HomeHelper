package nz.ac.canterbury.seng302.homehelper.entity.calendar;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Represents a calendar structure for a given month and year. It includes a list of date cells to display in the UI,
 * a list of items associated with dates,and the names of the current, previous and next months.
 *
 * @param cells A list of LocalDate objects representing the cells to show in the calendar grid.
 * @param items A mapping from a LocalDate to a list of CalendarItems representing items on each specific day.
 * @param currentMonth The current month
 * @param previousMonth The previous month
 * @param nextMonth The next month
 * @param currentYear The current year
 */
public record Calendar(List<LocalDate> cells, Map<LocalDate, List<CalendarItem>> items, Month currentMonth,
                       Month previousMonth, Month nextMonth, int currentYear) {

    public String currentMonthName() {
        return currentMonth.getDisplayName(TextStyle.FULL, Locale.ENGLISH);
    }

    public String nextMonthName() {
        return nextMonth.getDisplayName(TextStyle.FULL, Locale.ENGLISH);
    }

    public String previousMonthName() {
        return previousMonth.getDisplayName(TextStyle.FULL, Locale.ENGLISH);
    }

    public String nextMonthLink() {
        return ServletUriComponentsBuilder.fromCurrentRequest()
                .replaceQueryParam("month", nextMonth().getValue())
                .replaceQueryParam("tab", "calendar")
                .build()
                .toUriString();
    }

    public String previousMonthLink() {
        return ServletUriComponentsBuilder.fromCurrentRequest()
                .replaceQueryParam("month", previousMonth().getValue())
                .replaceQueryParam("tab", "calendar")
                .build()
                .toUriString();
    }
}
