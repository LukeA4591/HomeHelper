package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.calendar.Calendar;
import nz.ac.canterbury.seng302.homehelper.entity.calendar.CalendarItem;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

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

        Month currentMonth = firstOfMonth.getMonth();
        Month previousMonth = firstOfMonth.minusMonths(1).getMonth();
        Month nextMonth = firstOfMonth.plusMonths(1).getMonth();

        return new Calendar(
                calendarCells,
                items,
                currentMonth.getDisplayName(TextStyle.FULL, Locale.ENGLISH),
                previousMonth.getDisplayName(TextStyle.FULL, Locale.ENGLISH),
                nextMonth.getDisplayName(TextStyle.FULL, Locale.ENGLISH),
                year
        );
    }
}

