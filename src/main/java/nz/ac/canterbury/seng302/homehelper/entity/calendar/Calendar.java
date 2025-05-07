package nz.ac.canterbury.seng302.homehelper.entity.calendar;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * Represents a calendar structure for a given month and year. It includes a list of date cells to display in the UI,
 * a list of items associated with dates, and the names of the current, previous and next months.
 *
 * @param cells         A cells to show in the calendar grid.
 * @param currentMonth  The current month.
 * @param previousMonth The previous month.
 * @param nextMonth     The next month.
 * @param currentYear   The current year.
 */
public record Calendar(
        List<CalendarCell> cells,
        Month currentMonth,
        Month previousMonth,
        Month nextMonth,
        int currentYear,
        Supplier<UriComponentsBuilder> uriComponentsBuilderSupplier) {

    /**
     * Returns the name of the previous month.
     *
     * @return the name of the previous month in full.
     */
    public String previousMonthName() {
        return getMonthName(previousMonth);
    }

    public int previousMonthId() {
        return previousMonth.getValue();
    }

    public int previousMonthYear() {
        return currentMonth == Month.JANUARY ? currentYear - 1 : currentYear;
    }

    /**
     * Returns the name of the next month.
     *
     * @return the name of the next month in full.
     */
    public String nextMonthName() {
        return getMonthName(nextMonth);
    }

    public int nextMonthId() {
        return previousMonth.getValue();
    }

    public int nextMonthYear() {
        return currentMonth == Month.DECEMBER ? currentYear + 1 : currentYear;
    }


    /**
     * Returns the name of the current month.
     *
     * @return the name of the current month in full.
     */
    public String currentMonthName() {
        return getMonthName(currentMonth);
    }

    /**
     * Generates a link to navigate to the next month in the calendar.
     *
     * @return a URL for navigating to the next month.
     */
    public String nextMonthLink() {
        return buildMonthLink(nextMonth);
    }

    /**
     * Generates a link to navigate to the previous month in the calendar.
     *
     * @return a URL for navigating to the previous month.
     */
    public String previousMonthLink() {
        return buildMonthLink(previousMonth);
    }

    /**
     * Returns the full name of a given month.
     *
     * @param month the month whose name is to be returned.
     * @return the full name of the given month.
     */
    private String getMonthName(Month month) {
        return month.getDisplayName(TextStyle.FULL, Locale.ENGLISH);
    }

    /**
     * Builds a URL for navigating to a specific month in the calendar. It does this by building a URI from the current
     * request which prevents other params (such as page number) being removed.
     *
     * @param month the month to generate a navigation link for.
     * @return a URL for navigating to the specified month.
     */
    public String buildMonthLink(Month month) {
        UriComponentsBuilder uriComponentsBuilder = uriComponentsBuilderSupplier.get()
                .replaceQueryParam("month", month.getValue())
                .replaceQueryParam("tab", "calendar");

        if (currentMonth == Month.DECEMBER && month == Month.JANUARY) {
            // moving forward from dec to jan so increment the year
            uriComponentsBuilder.replaceQueryParam("year", currentYear + 1);
        } else if (currentMonth == Month.JANUARY && month == Month.DECEMBER) {
            // moving back from jan to dec so decrement the year
            uriComponentsBuilder.replaceQueryParam("year", currentYear - 1);
        }
        return uriComponentsBuilder.build().toUriString();
    }
}
