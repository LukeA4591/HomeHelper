package nz.ac.canterbury.seng302.homehelper.validation;

import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UserValidation {
    Logger logger = LoggerFactory.getLogger(UserValidation.class);

    /**
     * Check validity of submitted name
     * @param name          String to check
     * @param position      Should read "First" or "Last" depending on what is being checked
     * @return              Appropriate error string if checks fail, otherwise returns an empty string
     */
    public String validateName(String name, String position) {
        // Check name length
        if (name.length() > 64) {
            return position + " name must be 64 characters long or less";
        }
        if (name.isEmpty()) {
            return position + " name cannot be empty";
        }
        // Check for invalid characters (anything not an alphabet character or whitespace)
        int whiteCount = 0;
        for (int i=0; i < name.length(); i++) {
            if (!Character.isLetter(name.charAt(i)) && !Character.isWhitespace(name.charAt(i))
                    && name.charAt(i) != '-' && name.charAt(i) != '\'') {
                return position + " name must only include letters, spaces, hyphens, or apostrophes";
            }
            if (Character.isWhitespace(name.charAt(i))) {
                whiteCount += 1;
            }
        }
        // Check name isn't all whitespace
        if (whiteCount == name.length()) {
            return position + " name cannot be empty";
        }
        // return empty error message if all checks pass
        return "";
    }

    /**
     * Validate email format (must be of form "name@domain.tld"); must not be an empty string
     * @param email     Email string to validate
     * @return          Boolean result of evaluation
     */
    public String validateEmailFormat(String email) {
        // Regex modified from one found at https://stackoverflow.com/questions/8204680/java-regex-email/8204716#8204716
        // because my own one wasn't working and idk why (yet)
        Pattern regex = Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{1,}$", Pattern.CASE_INSENSITIVE);
        Matcher matcher = regex.matcher(email);
        if (!matcher.matches()) {
            return "Email address must be of the form 'jane@doe.nz'.";
        }
        return "";
    }


    /**
     * Checks that a user with a given email is part of the database
     * @param email email of user
     * @return bool stating if a user has been found or not
     */
    private Boolean checkUserExists(UserRepository userRepository, String email) {
        List<User> users =  userRepository.findByEmail(email);
        return !users.isEmpty();
    }

    /**
     * Checks if account with given email exists in the database and if not returns the required error message
     * @param userRepository UserRepository to access database
     * @param email email address to check
     * @return an error message if the user doesn't exist, else returns and empty string
     */
    public String checkLoginEmail(UserRepository userRepository, String email) {
        if (!checkUserExists(userRepository, email)) {
            return "The email address is unknown, or the password is invalid.";
        }
        return "";
    }

    /**
     * Returns an error message if the email is already being used
     * @param userRepository UserRepository to access database
     * @param email email address to check
     * @return an error message if the email is already in use, else returns and empty string
     */
    public String checkRegisterEmail(UserRepository userRepository, String email) {
        if (checkUserExists(userRepository, email)) {
            return "This email address is already in use.";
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
    public String validatePasswordStrength(String password) {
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
        if (password.length() < 8 || (lowercase != 0 && uppercase != 0 && numbers != 0 && specials != 0)) {
            return "Your password must be at least 8 characters long and include at least one uppercase letter, one lowercase letter, one number, and one special character.";
        }
        return "";
    }

    /**
     * Check user retyped their password correctly
     * @param passwordA     User's password
     * @param passwordB     User's retyped password
     * @return              Boolean result of check
     */
    public String validatePasswordMatch(String passwordA, String passwordB) {
        if (!passwordA.equals(passwordB)) {
            return "Passwords do not match.";
        }
        return "";
    }
}
