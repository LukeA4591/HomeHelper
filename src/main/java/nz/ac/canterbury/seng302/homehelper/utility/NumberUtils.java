package nz.ac.canterbury.seng302.homehelper.utility;

import java.util.Optional;
import java.util.function.Supplier;

public class NumberUtils {
    public static Integer parseIntOrThrow(String str, Supplier<? extends RuntimeException> exceptionSupplier) {
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException e) {
            throw exceptionSupplier.get();
        }
    }

    public static Optional<Integer> tryParseInt(String string) {
        if (string == null) {
            return Optional.empty();
        }

        try {
            return Optional.of(Integer.parseInt(string));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
