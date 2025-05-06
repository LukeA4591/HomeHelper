package nz.ac.canterbury.seng302.homehelper.entity.calendar;

import java.time.LocalDate;

public interface CalendarItem {
    LocalDate getDate();

    String getName();
}
