package nz.ac.canterbury.seng302.homehelper.entity.calendar;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Calendar {
    private final List<LocalDate> calendarCells;
    private final Map<LocalDate, List<CalendarItem>> items;
    private final String currentMonthName;
    private final String previousMonthName;
    private final String nextMonthName;
    private final int currentYear;

    public Calendar(List<LocalDate> calendarCells, List<CalendarItem> items, String currentMonthName,
                    String previousMonthName, String nextMonthName, int currentYear) {
        this.calendarCells = calendarCells;
        this.currentMonthName = currentMonthName;
        this.previousMonthName = previousMonthName;
        this.nextMonthName = nextMonthName;
        this.currentYear = currentYear;
        this.items = new HashMap<>();

        items.stream()
                .filter(item -> item.getDate() != null)
                .forEach(item -> this.items
                        .computeIfAbsent(item.getDate(), k -> new ArrayList<>())
                        .add(item));
    }

    public List<LocalDate> getCalendarCells() {
        return calendarCells;
    }

    public String getCurrentMonthName() {
        return currentMonthName;
    }

    public String getPreviousMonthName() {
        return previousMonthName;
    }

    public String getNextMonthName() {
        return nextMonthName;
    }

    public int getCurrentYear() {
        return currentYear;
    }
}
