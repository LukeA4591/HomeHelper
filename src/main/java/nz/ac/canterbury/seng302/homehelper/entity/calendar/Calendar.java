package nz.ac.canterbury.seng302.homehelper.entity.calendar;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class Calendar {
    private final List<LocalDate> calendarCells;
    private final Map<LocalDate, List<CalendarItem>> items;
    private final String currentMonthName;
    private final String previousMonthName;
    private final String nextMonthName;
    private final int currentYear;

    public Calendar(List<LocalDate> calendarCells, Map<LocalDate, List<CalendarItem>> items, String currentMonthName, String previousMonthName, String nextMonthName, int currentYear) {
        this.calendarCells = calendarCells;
        this.items = items;
        this.currentMonthName = currentMonthName;
        this.previousMonthName = previousMonthName;
        this.nextMonthName = nextMonthName;
        this.currentYear = currentYear;
    }


    public List<LocalDate> getCalendarCells() {
        return calendarCells;
    }

    public Map<LocalDate, List<CalendarItem>> getItems() {
        return items;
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
