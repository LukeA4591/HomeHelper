package nz.ac.canterbury.seng302.homehelper.unit;

import nz.ac.canterbury.seng302.homehelper.entity.calendar.Calendar;
import nz.ac.canterbury.seng302.homehelper.entity.calendar.CalendarItem;
import nz.ac.canterbury.seng302.homehelper.service.CalendarService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

public class CalendarServiceTests {
    private CalendarService calendarService;

    @BeforeEach
    void setUp() {
        calendarService = new CalendarService();
    }

    @ParameterizedTest
    @CsvSource({
            "1, January, December, February",
            "2, February, January, March",
            "3, March, February, April",
            "4, April, March, May",
            "5, May, April, June",
            "6, June, May, July",
            "7, July, June, August",
            "8, August, July, September",
            "9, September, August, October",
            "10, October, September, November",
            "11, November, October, December",
            "12, December, November, January"
    })
    void generateCalendar_GivenMonth_ReturnsCorrectMonthNames(int month, String expectedCurrent, String expectedPrev, String expectedNext) {
        Calendar calendar = calendarService.generateCalendar(2025, month, List.of());
        assertEquals(expectedPrev, calendar.getPreviousMonthName());
        assertEquals(expectedCurrent, calendar.getCurrentMonthName());
        assertEquals(expectedNext, calendar.getNextMonthName());
    }

    @Test
    void generateCalendar_GivenLeapYearFebruary2024_ReturnsCorrectNumberOfDays() {
        Calendar calendar = calendarService.generateCalendar(2024, 2, List.of());
        long numberOfDays = calendar.getCalendarCells().stream()
                .filter(Objects::nonNull) // filter out empty days for start of calendar
                .count();
        assertEquals(29, numberOfDays);
    }

    @Test
    void generateCalendar_GivenNonLeapYearFebruary2025_ReturnsCorrectNumberOfDays() {
        Calendar calendar = calendarService.generateCalendar(2025, 2, List.of());
        long numberOfDays = calendar.getCalendarCells().stream()
                .filter(Objects::nonNull) // filter out empty days for start of calendar
                .count();
        assertEquals(28, numberOfDays);
    }

    @ParameterizedTest
    @CsvSource({
            "2025, 6",
            "2024, 2",
            "2025, 1",
            "2025, 12"
    })
    void generateCalendar_HasCompleteWeeks(int year, int month) {
        Calendar calendar = calendarService.generateCalendar(year, month, List.of());
        assertEquals(0, calendar.getCalendarCells().size() % 7);
    }

    @Test
    void generateCalendar_GivenEmptyItemsList_ReturnsCalendarWithNoItems() {
        Calendar calendar = calendarService.generateCalendar(2025, 6, List.of());
        assertTrue(calendar.getItems().isEmpty());
    }

    @ParameterizedTest
    @CsvSource({
            "2025, 6, 2025-06-01, 0",  // June 2025 starts on Sunday
            "2024, 2, 2024-02-01, 4",  // February 2024 starts on Thursday
            "2025, 1, 2025-01-01, 3",  // January 2025 starts on Wednesday
            "2025, 12, 2025-12-01, 1"  // December 2025 starts on Monday
    })
    void generateCalendar_GivenYearAndMonth_StartsOnCorrectDate(int year, int month, String expectedFirstDateStr, int expectedIndex) {
        LocalDate expectedFirstDate = LocalDate.parse(expectedFirstDateStr);
        Calendar calendar = calendarService.generateCalendar(year, month, List.of());
        LocalDate dayOne = calendar.getCalendarCells().get(expectedIndex);
        assertEquals(expectedFirstDate, dayOne);
    }

    @ParameterizedTest
    @CsvSource({
            "2025, 6, 2025-06-30, 29", // June 2025 ends on Monday - starts on sunday, index = (0 + 30 - 1)
            "2024, 2, 2024-02-29, 32", // February 2024 ends on Thursday - starts on thursday, index = (4 + 29 - 1)
            "2025, 1, 2025-01-31, 33", // January 2025 ends on Friday - starts on wednesday, index = (3 + 31 - 1)
            "2025, 12, 2025-12-31, 31" // December 2025 ends on Wednesday - starts on monday, index = (1 + 31 - 1)
    })
    void generateCalendar_GivenYearAndMonth_EndsOnCorrectDate(int year, int month, String expectedLastDateStr, int expectedIndex) {
        LocalDate expectedLastDate = LocalDate.parse(expectedLastDateStr);
        Calendar calendar = calendarService.generateCalendar(year, month, List.of());
        LocalDate lastDay = calendar.getCalendarCells().get(expectedIndex);
        assertEquals(expectedLastDate, lastDay);
    }

    @Test
    void generateCalendar_GivenMultipleItemsOnSameDate_ReturnsCalendarWithAllItems() {
        LocalDate date = LocalDate.of(2025, 6, 5);
        List<CalendarItem> items = List.of(
                new CalendarTaskImpl(date, "Task 1"),
                new CalendarTaskImpl(date, "Task 2"),
                new CalendarTaskImpl(date, "Task 3"));
        Calendar calendar = calendarService.generateCalendar(2025, 6, items);
        assertEquals(1, calendar.getItems().size());

        List<CalendarItem> itemsAtDate = calendar.getItems().get(date);
        assertEquals(3, itemsAtDate.size());
        assertEquals(List.of("Task 1", "Task 2", "Task 3"), itemsAtDate.stream()
                .map(CalendarItem::getName)
                .collect(Collectors.toList()));
    }

    @Test
    void generateCalendar_GivenMultipleItemsOnDifferentDates_ReturnsCalendarWithAllItems() {
        LocalDate date1 = LocalDate.of(2025, 6, 5);
        LocalDate date2 = LocalDate.of(2025, 6, 10);
        List<CalendarItem> items = List.of(
                new CalendarTaskImpl(date1, "Task 1"),
                new CalendarTaskImpl(date1, "Task 2"),
                new CalendarTaskImpl(date1, "Task 3"),
                new CalendarTaskImpl(date2, "Task 4"),
                new CalendarTaskImpl(date2, "Task 5"),
                new CalendarTaskImpl(date2, "Task 6"));
        Calendar calendar = calendarService.generateCalendar(2025, 6, items);
        assertEquals(2, calendar.getItems().size());

        List<CalendarItem> itemsAtDate1 = calendar.getItems().get(date1);
        assertEquals(3, itemsAtDate1.size());
        assertEquals(List.of("Task 1", "Task 2", "Task 3"), itemsAtDate1.stream()
                .map(CalendarItem::getName)
                .collect(Collectors.toList()));

        List<CalendarItem> itemsAtDate2 = calendar.getItems().get(date2);
        assertEquals(3, itemsAtDate2.size());
        assertEquals(List.of("Task 4", "Task 5", "Task 6"), itemsAtDate2.stream()
                .map(CalendarItem::getName)
                .collect(Collectors.toList()));
    }

    @Test
    void generateCalendar_GivenItemWithNoDate_ReturnsCalendarWithNoItems() {
        List<CalendarItem> items = List.of(new CalendarTaskImpl(null, "Task 1"));
        Calendar calendar = calendarService.generateCalendar(2025, 6, items);
        assertTrue(calendar.getItems().isEmpty());
    }

    @Test
    void generateCalendar_GivenItemWithMonthDifferentThanCalendarCurrentMonth_ReturnsCalendarWithNoItems() {
        List<CalendarItem> items = List.of(
                new CalendarTaskImpl(LocalDate.of(2025, 4, 1), "Task 1"));
        Calendar calendar = calendarService.generateCalendar(2025, 6, items);
        assertTrue(calendar.getItems().isEmpty());
    }

    // test implementation of a CalendarTask
    private record CalendarTaskImpl(LocalDate date, String name) implements CalendarItem {
        @Override
        public LocalDate getDate() {
            return date;
        }

        @Override
        public String getName() {
            return name;
        }
    }
}
