package nz.ac.canterbury.seng302.homehelper.validation;

import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.utility.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UserValidation {
    Logger logger = LoggerFactory.getLogger(UserValidation.class);

    /* Maximum allowed length for a first or last name. */
    public static final int NAME_MAX_LENGTH = 64;

    /* Name error messages as per the acceptance criteria */
    public static final String NAME_TOO_LONG = " name must be 64 characters long or less";
    public static final String NAME_EMPTY = " name cannot be empty";
    public static final String NAME_INVALID_CHARACTERS =  " name must only include letters, spaces, hyphens, or apostrophes";

    /* Email and password error messages as per the acceptance criteria */
    public static final String EMAIL_INVALID_FORMAT = "Email address must be of the form 'jane@doe.nz'.";
    public static final String EMAIL_IN_USE = "This email address is already in use.";
    public static final String EMAIL_UNKNOWN_OR_PASSWORD_INVALID = "The email address is unknown, or the password is invalid.";
    public static final String PASSWORD_LOW_STRENGTH ="Your password must be at least 8 characters long and include at " +
            "least one uppercase letter, one lowercase letter, one number, and one special character.";
    public static final String PASSWORD_RETYPE_NO_MATCH = "Passwords do not match.";
    public static final String OLD_PASSWORD_INCORRECT = "Your old password is incorrect";

    /**
     * Check validity of submitted name
     * @param name          String to check
     * @param position      Should read "First" or "Last" depending on what is being checked
     * @return              Appropriate error string if checks fail, otherwise returns an empty string
     */
    public static String validateName(String name, String position) {
        // Check name length
        name = name.trim();
        if (name.length() > NAME_MAX_LENGTH) {
            return position + NAME_TOO_LONG;
        }
        if (name.isEmpty()) {
            return position + NAME_EMPTY;
        }
        // Check for invalid characters (anything not an alphabet character or whitespace)
        for (int i=0; i < name.length(); i++) {
            if (!Character.isLetter(name.charAt(i)) && !Character.isWhitespace(name.charAt(i))
                    && name.charAt(i) != '-' && name.charAt(i) != '\'') {
                return position + NAME_INVALID_CHARACTERS;
            }
        }
        // return empty error message if all checks pass
        return "";
    }

    /**
     * Validate email format (must be of form "name@domain.tld"); must not be an empty string
     * @param email     Email string to validate
     * @return          Boolean result of evaluation
     */
    public static String validateEmailFormat(String email) {
        // Regex modified from one found at https://stackoverflow.com/questions/8204680/java-regex-email/8204716#8204716
        Pattern regex = Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{1,}$", Pattern.CASE_INSENSITIVE);
        Matcher matcher = regex.matcher(email);
        if (!matcher.matches()) {
            return EMAIL_INVALID_FORMAT;
        }
        return "";
    }


    /**
     * Checks that a user with a given email is part of the database
     * @param email email of user
     * @return bool stating if a user has been found or not
     */
    private static boolean checkUserExists(UserRepository userRepository, String email) {
        List<User> users =  userRepository.findByEmail(email);
        return !users.isEmpty();
    }

    /**
     * Checks if account with given email exists in the database and if not returns the required error message
     * @param userRepository UserRepository to access database
     * @param email email address to check
     * @return an error message if the user doesn't exist, else returns and empty string
     */
    public static String checkLoginEmail(UserRepository userRepository, String email) {
        if (!checkUserExists(userRepository, email)) {
            return EMAIL_UNKNOWN_OR_PASSWORD_INVALID;
        }
        return "";
    }

    /**
     * Returns an error message if the email is already being used
     * @param userRepository UserRepository to access database
     * @param email email address to check
     * @return an error message if the email is already in use, else returns and empty string
     */
    public static String checkRegisterEmail(UserRepository userRepository, String email) {
        if (checkUserExists(userRepository, email)) {
            return EMAIL_IN_USE;
        } else {
            return "";
        }
    }

    /**
     * Check strength of user's password; must be 8+ characters, have at least one upper and one lowercase letter,
     * have at least one number, and at least one special character
     * @param password      Password to check
     * @return              Boolean result of check
     */
    public static String validatePasswordStrength(String password) {
        // Check overall length
        int lowercase = 0;
        int uppercase = 0;
        int numbers = 0;
        int specials = 0;
        for (int i = 0; i < password.length(); i++) {
            // For each character, check:
            if (Character.isLowerCase(password.charAt(i))) {
                // If character is lowercase
                lowercase += 1;
            }
            if (Character.isUpperCase(password.charAt(i))) {
                // If character is uppercase
                uppercase += 1;
            }
            if (Character.isDigit(password.charAt(i))) {
                // If character is a number
                numbers += 1;
            }
            if (!Character.isLetterOrDigit(password.charAt(i))) {
                // If character is 'special' (NOT a letter or number)
                specials += 1;
            }
        }
        // Return true if ALL values are nonzero
        if (password.length() < 8 || lowercase == 0 || uppercase == 0 || numbers == 0 || specials == 0) {
            return PASSWORD_LOW_STRENGTH;
        }
        return "";
    }

    /**
     * Check user retyped their password correctly
     * @param passwordA     User's password
     * @param passwordB     User's retyped password
     * @return              Boolean result of check
     */
    public static String validatePasswordMatch(String passwordA, String passwordB) {
        if (!passwordA.equals(passwordB)) {
            return PASSWORD_RETYPE_NO_MATCH;
        }
        return "";
    }

    /**
     * Checks if the user's input password is the same as the user's
     * @param user user from database to check password against
     * @param inputPassword input password from login
     * @return string with an error message if password is incorrect, returns an empty string otherwise
     * @throws InvalidKeySpecException thrown due to a hashing issue
     * @throws NoSuchAlgorithmException thrown due to a hashing issue
     */
    public static String validatePasswordCorrect(User user, String inputPassword) throws InvalidKeySpecException, NoSuchAlgorithmException {
        if (!inputPassword.isEmpty()) {
            String hash = user.getPassword();
            byte[] salt = PasswordUtil.getSalt(hash);
            String newHash = PasswordUtil.hashPasswordWithSalt(inputPassword, salt);
            if (Objects.equals(hash, newHash)) {
                return "";
            }
        }
        return EMAIL_UNKNOWN_OR_PASSWORD_INVALID;
    }

    /**
     * Checks if the user's input password is the same as the user's
     * @param user user from database to check password against
     * @param inputPassword input password from login
     * @return string with an error message if password is incorrect, returns an empty string otherwise
     * @throws InvalidKeySpecException thrown due to a hashing issue
     * @throws NoSuchAlgorithmException thrown due to a hashing issue
     */
    public static String validateOldPasswordCorrect(User user, String inputPassword) throws InvalidKeySpecException, NoSuchAlgorithmException {
        if (!inputPassword.isEmpty()) {
            String hash = user.getPassword();
            byte[] salt = PasswordUtil.getSalt(hash);
            String newHash = PasswordUtil.hashPasswordWithSalt(inputPassword, salt);
            if (Objects.equals(hash, newHash)) {
                return "";
            }
        }
        return OLD_PASSWORD_INCORRECT;
    }
}
