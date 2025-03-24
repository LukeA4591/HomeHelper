package nz.ac.canterbury.seng302.homehelper.validation;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;

/**
 * Unit tests for the UserValidation class
 */
public class UserValidationTests {

    /*Tests for validateName, specifically for first name*/
    @Test
    public void validateName_ValidFirstName_ReturnsEmptyString() {
        String firstName = "Dominic";
        Assertions.assertEquals("", UserValidation.validateName(firstName, "First"));
    }

    @Test
    void validateName_ValidNonEnglishFirstName_ReturnsEmptyString() {
        String firstName = "José";
        Assertions.assertEquals("", UserValidation.validateName(firstName, "First"));
    }

    @Test
    void validateName_FirstNameWithHyphen_ReturnsEmptyString() {
        String firstName = "Mary-Sophia";
        Assertions.assertEquals("", UserValidation.validateName(firstName, "First"));
    }

    @Test
    void validateName_FirstNameWithApostrophe_ReturnsEmptyString() {
        String firstName = "O'Malley";
        Assertions.assertEquals("", UserValidation.validateName(firstName, "First"));
    }

    @Test
    void validateName_FirstNameWithSpace_ReturnsEmptyString() {
        String firstName = "Mary Sophia";
        Assertions.assertEquals("", UserValidation.validateName(firstName, "First"));
    }

    @Test
    void validateName_EmptyFirstName_ReturnsErrorMessage() {
        String firstName = "";
        Assertions.assertEquals("First" + UserValidation.NAME_EMPTY, UserValidation.validateName(firstName, "First"));
    }

    @Test
    void validateName_FirstNameContainsSpecialCharacters_ReturnsErrorMessage() {
        String firstName = "%Hugo**";
        Assertions.assertEquals("First" + UserValidation.NAME_INVALID_CHARACTERS, UserValidation.validateName(firstName, "First"));
    }

    @Test
    void validateName_FirstNameOver64Characters_ReturnsErrorMessage() {
        String firstName = "Jean-Baptiste-Christophe-Alexandre-Francois-Nicolas-Sebastien-Pierre-Guillaume";
        Assertions.assertEquals("First" + UserValidation.NAME_TOO_LONG, UserValidation.validateName(firstName, "First"));

    }

    @Test
    void validateName_FirstNameWithUnderscore_ReturnsErrorMessage() {
        String lastName = "Mary_Sophia";
        Assertions.assertEquals("First" + UserValidation.NAME_INVALID_CHARACTERS, UserValidation.validateName(lastName, "First"));
    }

    @Test
    void validateName_FirstNameWithNumber_ReturnsErrorMessage() {
        String lastName = "Hugo15";
        Assertions.assertEquals("First" + UserValidation.NAME_INVALID_CHARACTERS, UserValidation.validateName(lastName, "First"));
    }

    /* Tests for validateName, specifically for last names  */
    @Test
    public void validateName_ValidLastName_ReturnsEmptyString() {
        String lastName = "Smith";
        Assertions.assertEquals("", UserValidation.validateName(lastName, "Last"));
    }

    @Test
    void validateName_ValidNonEnglishLastName_ReturnsEmptyString() {
        String lastName = "François";
        Assertions.assertEquals("", UserValidation.validateName(lastName, "Last"));
    }

    @Test
    void validateName_LastNameWithHyphen_ReturnsEmptyString() {
        String lastName = "Grimshaw-Jones";
        Assertions.assertEquals("", UserValidation.validateName(lastName, "Last"));
    }

    @Test
    void validateName_LastNameWithApostrophe_ReturnsEmptyString() {
        String lastName = "O'Brien";
        Assertions.assertEquals("", UserValidation.validateName(lastName, "Last"));
    }

    @Test
    void validateName_LastNameWithSpace_ReturnsEmptyString() {
        String lastName = "Gilliam Cairns";
        Assertions.assertEquals("", UserValidation.validateName(lastName, "Last"));
    }

    @Test
    void validateName_EmptyLastName_ReturnsEmptyString() {
        String lastName = "";
        Assertions.assertEquals("", UserValidation.validateName(lastName, "Last"));
    }

    @Test
    void validateName_LastNameContainsSpecialCharacters_ReturnsErrorMessage() {
        String lastName = "#Smith$$";
        Assertions.assertEquals("Last" + UserValidation.NAME_INVALID_CHARACTERS, UserValidation.validateName(lastName, "Last"));
    }

    @Test
    void validateName_LastNameOver64Characters_ReturnsErrorMessage() {
        String lastName = "Hubertson-Vanderberg-Steinmeier-Fitzgerald-McLaughlington-Devereaux-Sinclair";
        Assertions.assertEquals("Last" + UserValidation.NAME_TOO_LONG, UserValidation.validateName(lastName, "Last"));

    }

    @Test
    void validateName_LastNameWithUnderscore_ReturnsErrorMessage() {
        String lastName = "Gilliam_Cairns";
        Assertions.assertEquals("Last" + UserValidation.NAME_INVALID_CHARACTERS, UserValidation.validateName(lastName, "Last"));
    }

    @Test
    void validateName_LastNameWithNumber_ReturnsErrorMessage() {
        String lastName = "Sm1th";
        Assertions.assertEquals("Last" + UserValidation.NAME_INVALID_CHARACTERS, UserValidation.validateName(lastName, "Last"));
    }

    /* Tests for validateEmailFormat */

    @Test
    void validateEmailFormat_validEmailOneDot_ReturnsEmptyString() {
        String email = "email@email.com";
        Assertions.assertEquals("", UserValidation.validateEmailFormat(email));
    }

    @Test
    void validateEmailFormat_validEmailTwoDots_ReturnsEmptyString() {
        String email = "email@email.email.com";
        Assertions.assertEquals("", UserValidation.validateEmailFormat(email));
    }

    @Test
    void validateEmailFormat_emailWithoutAtSymbol_ReturnsErrorMessage() {
        String email = "email.com";
        Assertions.assertEquals(UserValidation.EMAIL_INVALID_FORMAT, UserValidation.validateEmailFormat(email));
    }

    @Test
    void validateEmailFormat_emailWithNoSymbols_ReturnsErrorMessage() {
        String email = "email";
        Assertions.assertEquals(UserValidation.EMAIL_INVALID_FORMAT, UserValidation.validateEmailFormat(email));
    }

    @Test
    void validateEmailFormat_emailWithSpaces_ReturnsErrorMessage() {
        String email = "email @email.com";
        Assertions.assertEquals(UserValidation.EMAIL_INVALID_FORMAT, UserValidation.validateEmailFormat(email));
    }

    @Test
    void validateEmailFormat_emailWithUnderscore_ReturnsEmptyString() {
        String email = "email_email@email.com";
        Assertions.assertEquals("", UserValidation.validateEmailFormat(email));
    }

    @Test
    void validateEmailFormat_emailWithNumber_ReturnsEmptyString() {
        String email = "email123@email.com";
        Assertions.assertEquals("", UserValidation.validateEmailFormat(email));
    }

    @Test
    void validateEmailFormat_emptyEmail_ReturnsErrorMessage() {
        String email = "";
        Assertions.assertEquals(UserValidation.EMAIL_INVALID_FORMAT, UserValidation.validateEmailFormat(email));
    }

    @Test
    void validateEmailFormat_whiteSpaceEmail_ReturnsEmptyString() {
        String email = "    \n";
        Assertions.assertEquals(UserValidation.EMAIL_INVALID_FORMAT, UserValidation.validateEmailFormat(email));
    }


    @Test
    void validateEmailFormat_nothingAfterAtSymbol_ReturnsErrorMessage() {
        String email = "email@";
        Assertions.assertEquals(UserValidation.EMAIL_INVALID_FORMAT, UserValidation.validateEmailFormat(email));
    }

    @Test
    void validateEmailFormat_NoDot_ReturnsErrorMessage() {
        String email = "email@email";
        Assertions.assertEquals(UserValidation.EMAIL_INVALID_FORMAT, UserValidation.validateEmailFormat(email));
    }

    @Test
    void validateEmailFormat_NothingAfterDot_ReturnsErrorMessage() {
        String email = "email@email.";
        Assertions.assertEquals(UserValidation.EMAIL_INVALID_FORMAT, UserValidation.validateEmailFormat(email));
    }

    /* Tests for checkLoginEmail */

    @Test
    void checkLoginEmail_EmailExists_ReturnsEmptyString() {
        UserRepository userRepository = Mockito.mock(UserRepository.class);
        when(userRepository.findByEmail(Mockito.anyString()))
                .thenReturn(List.of(new User("Jane", "Doe", "email@email.com")));
        Assertions.assertEquals("", UserValidation.checkLoginEmail(userRepository, "email@email.com"));
    }

    @Test
    void checkLoginEmail_EmailDoesNotExist_ReturnsErrorMessage() {
        UserRepository userRepository = Mockito.mock(UserRepository.class);
        when(userRepository.findByEmail(Mockito.anyString()))
                .thenReturn(new ArrayList<>());
        Assertions.assertEquals(UserValidation.EMAIL_UNKNOWN_OR_PASSWORD_INVALID, UserValidation.checkLoginEmail(userRepository, "email@email.com"));
    }

    /* Test checkRegisterEmail */

    @Test
    void checkRegisterEmail_EmailAlreadyInUse_ReturnErrorMessage() {
        UserRepository userRepository = Mockito.mock(UserRepository.class);
        when(userRepository.findByEmail(Mockito.anyString()))
                .thenReturn(List.of(new User("Jane", "Doe", "email@email.com")));
        Assertions.assertEquals(UserValidation.EMAIL_IN_USE, UserValidation.checkRegisterEmail(userRepository, "email@email.com"));
    }

    @Test
    void checkRegisterEmail_EmailAvailable_ReturnsErrorMessage() {
        UserRepository userRepository = Mockito.mock(UserRepository.class);
        when(userRepository.findByEmail(Mockito.anyString()))
                .thenReturn(new ArrayList<>());
        Assertions.assertEquals("", UserValidation.checkRegisterEmail(userRepository, "email@email.com"));
    }
    /* Tests for validatePasswordStrength */
    @Test
    void validatePasswordStrength_PasswordStrong_ReturnsEmptyString() {
        String password = "Abc123!!";
        Assertions.assertEquals("", UserValidation.validatePasswordStrength(password));
    }
    @Test
    void validatePasswordStrength_PasswordTooShort_ReturnsErrorMessage() {
        String password = "Ab13!";
        Assertions.assertEquals(UserValidation.PASSWORD_LOW_STRENGTH, UserValidation.validatePasswordStrength(password));
    }

    @Test
    void validatePasswordStrength_PasswordNoUpperCase_ReturnsErrorMessage() {
        String password = "abc123!!";
        Assertions.assertEquals(UserValidation.PASSWORD_LOW_STRENGTH, UserValidation.validatePasswordStrength(password));

    }
    @Test
    void validatePasswordStrength_PasswordNoLowerCase_ReturnsErrorMessage() {
        String password = "ABC123!!";
        Assertions.assertEquals(UserValidation.PASSWORD_LOW_STRENGTH, UserValidation.validatePasswordStrength(password));
    }

    @Test
    void validatePasswordStrength_PasswordNoSpecialCharacters_ReturnsErrorMessage() {
        String password = "Abcd1234";
        Assertions.assertEquals(UserValidation.PASSWORD_LOW_STRENGTH, UserValidation.validatePasswordStrength(password));
    }

    @Test
    void validatePasswordStrength_PasswordNoNumbers_ReturnsErrorMessage() {
        String password = "Abc@#$%^";
        Assertions.assertEquals(UserValidation.PASSWORD_LOW_STRENGTH, UserValidation.validatePasswordStrength(password));
    }

    /* Test for validatePasswordMatch */
    @Test
    void validatePasswordMatch_PasswordAndRetypedPasswordMatch_ReturnsEmptyString() {
        String password = "Abc123!!";
        String retypedPassword = "Abc123!!";
        Assertions.assertEquals("", UserValidation.validatePasswordMatch(password, retypedPassword));
    }

    @Test
    void validatePasswordMatch_PasswordAndRetypedPasswordDontMatch_ReturnsEmptyString() {
        String password = "Abc123!!";
        String retypedPassword = "abc123!!";
        Assertions.assertEquals(UserValidation.PASSWORD_RETYPE_NO_MATCH, UserValidation.validatePasswordMatch(password, retypedPassword));
    }

}