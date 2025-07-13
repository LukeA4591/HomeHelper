package nz.ac.canterbury.seng302.homehelper.exceptions;

/**
 * Exception thrown when there is an issue with generating a calendar.
 */
public class CalendarException extends RuntimeException {
    private final boolean yearInvalid;
    private final boolean monthInvalid;

    public CalendarException(boolean yearInvalid, boolean monthInvalid) {
        this.yearInvalid = yearInvalid;
        this.monthInvalid = monthInvalid;
    }

    public boolean isYearInvalid() {
        return yearInvalid;
    }

    public boolean isMonthInvalid() {
        return monthInvalid;
    }
}
