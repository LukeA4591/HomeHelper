package nz.ac.canterbury.seng302.homehelper.entity.calendar;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Represents a calendar structure for a given month and year. It includes a list of date cells to display in the UI,
 * a list of items associated with dates,and the names of the current, previous and next months.
 *
 * @param cells A list of LocalDate objects representing the cells to show in the calendar grid.
 * @param items A mapping from a LocalDate to a list of CalendarItems representing items on each specific day.
 * @param currentMonthName The name of the current month
 * @param previousMonthName The name of the previous month
 * @param nextMonthName The name of the next month
 * @param currentYear The current year
 */
public record Calendar(List<LocalDate> cells, Map<LocalDate, List<CalendarItem>> items, String currentMonthName,
                       String previousMonthName, String nextMonthName, int currentYear) {
}
