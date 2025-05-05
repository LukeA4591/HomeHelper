package nz.ac.canterbury.seng302.homehelper.utility;

import org.springframework.ui.Model;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CalendarUtil {

    public static void handleTaskCalendar(Model model, int year, int month) {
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

        String prevMonth = firstOfMonth.minusMonths(1).getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        String nextMonth = firstOfMonth.plusMonths(1).getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        String currentMonth = firstOfMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);

        model.addAttribute("calendarCells", calendarCells);
        model.addAttribute("prevMonth", prevMonth);
        model.addAttribute("nextMonth", nextMonth);
        model.addAttribute("currentMonth", currentMonth);
        model.addAttribute("currentYear", year);
    }
}
