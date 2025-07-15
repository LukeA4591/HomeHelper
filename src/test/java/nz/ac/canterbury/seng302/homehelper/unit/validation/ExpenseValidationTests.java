package nz.ac.canterbury.seng302.homehelper.unit.validation;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.stream.Stream;

public class ExpenseValidationTests {

    /**
     * Empty values for testing
     * @return a stream of empty values
     */
    static Stream<String> emptyInputs() {
        return Stream.of(
                "",
                null,
                "          "
        );
    }

    /**
     * A long input of exactly 65 characters
     * @return a stream of long inputs
     */
    static Stream<String> longInput() {
        return Stream.of(
                "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
        );
    }

    /**
     * Short inputs, including one with exactly 64 characters
     * @return a stream of short inputs
     */
    static Stream<String> shortInput() {
        return Stream.of(
                "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
                "a"
        );
    }

    /**
     * Names that are valid for an expense
     * @return a stream of valid expense names
     */
    static Stream<String> validNameInputs() {
        return Stream.of(
                "Expense",
                "Expense1",
                "Expense ",
                "Expense.",
                "Expense-",
                "Expense'",
                "Éxpense"
        );
    }

    /**
     * Names that are invalid for an expense
     * @return  a stream of invalid expense names
     */
    static Stream<String> invalidNameInputs() {
        return Stream.of(
                "$$$",
                "%",
                "\uD83D\uDE0A"
        );
    }

    /**
     * Prices that are invalid for an expense
     * @return a stream of invalid prices for an expense
     */
    static Stream<String> invalidPriceInputs() {
        return Stream.of(
                "-1",
                "3.222",
                "-1.555"
        );
    }

    /**
     * Prices that are valid for an expense
     * @return a stream of valid prices
     */
    static Stream<String> validPriceInputs() {
        return Stream.of(
                "0",
                "0.1",
                "0.11",
                "1000000000000000000000000",
                "100000000000000000000.11"
        );
    }

    /**
     * Dates that are invalid for an expense
     * @return a stream of invalid dates
     */
    static Stream<String> invalidDateInputs() {
        return Stream.of(
                "date",
                "2320/2335/234545",
                "3245/35",
                "12/9",
                "eberg/seven/eight"
        );
    }

    /**
     * Dates that are valid for an expense
     * @return a stream of valid dates
     */
    static Stream<String> validDateInputs() {
        return Stream.of(
                "2024/09/12",
                LocalDateTime.now().toString()
        );
    }
}
