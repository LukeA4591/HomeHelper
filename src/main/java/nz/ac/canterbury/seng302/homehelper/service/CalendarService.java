package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.calendar.Calendar;
import nz.ac.canterbury.seng302.homehelper.entity.calendar.CalendarItem;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;

@Service
public class CalendarService {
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

