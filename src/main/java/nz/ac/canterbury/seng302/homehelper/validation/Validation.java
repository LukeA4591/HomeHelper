package nz.ac.canterbury.seng302.homehelper.validation;

import java.util.regex.Pattern;

/**
 * A utility class for validating names. This class provides a method to validate names based on the following
 * criteria: Must contain only Unicode letters, Unicode numbers, spaces, dots, commas, hyphens, and apostrophes.
 */
public class Validation {
    /*
     * \p{L} - matches any Unicode letter - supports all languages.
     * \p{N} - matches any Unicode number
     */
    private static final Pattern NAME_VALIDATION_PATTERN = Pattern.compile("^(?=.*[\\p{L}\\p{N}])[\\p{L}\\p{N} .,'-]+$\n", Pattern.UNICODE_CHARACTER_CLASS);

    /**
     * Validates a given name.
     *
     * @param name The name to validate.
     * @return true if the name is valid, false otherwise.
     */
    public static boolean isNameValid(String name) {
        return NAME_VALIDATION_PATTERN.matcher(name).matches();
    }
}
