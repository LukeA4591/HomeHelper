package nz.ac.canterbury.seng302.homehelper.unit.entity;

import nz.ac.canterbury.seng302.homehelper.entity.calendar.Calendar;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.Month;
import java.util.List;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;

public class CalendarTests {
    private final Supplier<UriComponentsBuilder> uriComponentsBuilderSupplier = () -> UriComponentsBuilder.fromUri(URI.create("/"));

    // buildMonthLink
    @Test
    void buildMonthLink_GivenDecemberToJanuary_IncrementsYear() {
        Month previousMonth = Month.NOVEMBER;
        Month currentMonth = Month.DECEMBER;
        Month nextMonth = Month.JANUARY;
        Calendar calendar = new Calendar(List.of(), currentMonth, previousMonth, nextMonth, 2025, uriComponentsBuilderSupplier);
        String result = calendar.buildMonthLink(Month.JANUARY);
        assertThat(result).contains("year=2026");
        assertThat(result).contains("month=1");
    }

    @Test
    void buildMonthLink_GivenJanuaryToDecember_DecrementsYear() {
        Month previousMonth = Month.DECEMBER;
        Month currentMonth = Month.JANUARY;
        Month nextMonth = Month.FEBRUARY;
        Calendar calendar = new Calendar(List.of(), currentMonth, previousMonth, nextMonth, 2025, uriComponentsBuilderSupplier);
        String result = calendar.buildMonthLink(Month.DECEMBER);
        assertThat(result).contains("year=2024");
        assertThat(result).contains("month=12");
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 3, 4, 5, 6, 7, 8, 9, 10, 11})
    void buildMonthLink_GivenFebruaryToNovember_DoesNotChangeYear(int monthId) {
        Month previousMonth = Month.of(monthId - 1);
        Month currentMonth = Month.of(monthId);
        Month nextMonth = Month.of(monthId + 1);
        Calendar calendar = new Calendar(List.of(), currentMonth, previousMonth, nextMonth, 2025, uriComponentsBuilderSupplier);

        // testing next month does not update the year
        String resultNext = calendar.buildMonthLink(nextMonth);
        assertThat(resultNext).doesNotContain("year");
        assertThat(resultNext).contains("month=" + (monthId + 1));

        // testing previous month does not update the year
        String resultPrevious = calendar.buildMonthLink(previousMonth);
        assertThat(resultPrevious).doesNotContain("year");
        assertThat(resultPrevious).contains("month=" + (monthId - 1));
    }

    // nextMonthLink
    @Test
    void nextMonthLink_GivenDecemberToJanuary_IncrementsYear() {
        Month currentMonth = Month.DECEMBER;
        Month nextMonth = Month.JANUARY;
        Month previousMonth = Month.NOVEMBER;
        Calendar calendar = new Calendar(List.of(), currentMonth, previousMonth, nextMonth, 2024, uriComponentsBuilderSupplier);

        String result = calendar.nextMonthLink();
        assertThat(result).contains("year=2025");
        assertThat(result).contains("month=1");
    }

    @Test
    void nextMonthLink_GivenAprilToMay_DoesNotChangeYear() {
        Month currentMonth = Month.APRIL;
        Month nextMonth = Month.MAY;
        Month previousMonth = Month.MARCH;
        Calendar calendar = new Calendar(List.of(), currentMonth, previousMonth, nextMonth, 2024, uriComponentsBuilderSupplier);

        String result = calendar.nextMonthLink();
        assertThat(result).doesNotContain("year");
        assertThat(result).contains("month=5");
    }

    // previousMonthLink
    @Test
    void previousMonthLink_GivenJanuaryToDecember_DecrementsYear() {
        Month currentMonth = Month.JANUARY;
        Month nextMonth = Month.FEBRUARY;
        Month previousMonth = Month.DECEMBER;
        Calendar calendar = new Calendar(List.of(), currentMonth, previousMonth, nextMonth, 2024, uriComponentsBuilderSupplier);

        String result = calendar.previousMonthLink();
        assertThat(result).contains("year=2023");
        assertThat(result).contains("month=12");
    }

    @Test
    void previousMonthLink_GivenAprilToMarch_DoesNotChangeYear() {
        Month currentMonth = Month.APRIL;
        Month nextMonth = Month.MAY;
        Month previousMonth = Month.MARCH;
        Calendar calendar = new Calendar(List.of(), currentMonth, previousMonth, nextMonth, 2024, uriComponentsBuilderSupplier);

        String result = calendar.previousMonthLink();
        assertThat(result).doesNotContain("year");
        assertThat(result).contains("month=3");
    }
}
