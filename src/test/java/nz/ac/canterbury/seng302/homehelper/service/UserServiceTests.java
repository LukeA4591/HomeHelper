package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.UserPasswordUpdate;
import nz.ac.canterbury.seng302.homehelper.exceptions.UserUpdatePasswordException;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.utility.PasswordUtil;
import nz.ac.canterbury.seng302.homehelper.validation.UserValidation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.security.NoSuchAlgorithmException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class UserServiceTests {

    private UserRepository userRepository;
    private UserService userService;
    private User user;

    @BeforeEach
    public void setUp() {
        userRepository = Mockito.mock(UserRepository.class);
        userService = new UserService(userRepository);
        user = new User("John", "Smith", "john@smith.nz", "password", "password");
    }

    /* Invalid update password requests */
    @Test
    void testUpdatePassword_EmptyOldPassword_UserUpdatePasswordExceptionThrown() {
        UserPasswordUpdate passwordUpdate = new UserPasswordUpdate("", "new password", "retyped new password");
        UserUpdatePasswordException exception = assertThrows(UserUpdatePasswordException.class, () -> userService.updateUserPassword(user, passwordUpdate));
        assertEquals(UserValidation.OLD_PASSWORD_INCORRECT, exception.getOldPasswordError());
    }

    @Test
    void testUpdatePassword_EmptyNewPassword_UserUpdatePasswordExceptionThrown() {
        UserPasswordUpdate passwordUpdate = new UserPasswordUpdate("password", "", "retyped new password");
        try (MockedStatic<PasswordUtil> mockedPasswordUtil = mockStatic(PasswordUtil.class)) {
            // mock verifying the users password and entered password
            mockedPasswordUtil.when(() -> PasswordUtil.verifyPassword(eq("password"), eq(user.getPassword())))
                    .thenReturn(true);

            UserUpdatePasswordException exception = assertThrows(UserUpdatePasswordException.class,
                    () -> userService.updateUserPassword(user, passwordUpdate));
            assertEquals(UserValidation.PASSWORD_LOW_STRENGTH, exception.getNewPasswordError());
        }
    }

    @Test
    void testUpdatePassword_EmptyNewRetypedPassword_UserUpdatePasswordExceptionThrown() {
        UserPasswordUpdate passwordUpdate = new UserPasswordUpdate("password", "Abc123!!", "");
        try (MockedStatic<PasswordUtil> mockedPasswordUtil = mockStatic(PasswordUtil.class)) {
            // mock verifying the users password and entered password
            mockedPasswordUtil.when(() -> PasswordUtil.verifyPassword(eq("password"), eq(user.getPassword())))
                    .thenReturn(true);

            UserUpdatePasswordException exception = assertThrows(UserUpdatePasswordException.class,
                    () -> userService.updateUserPassword(user, passwordUpdate));
            assertEquals(UserValidation.PASSWORD_RETYPE_NO_MATCH, exception.getRetypedNewPasswordError());
        }
    }

    @Test
    void testUpdatePassword_OldPasswordIncorrect_UserUpdatePasswordExceptionThrown() {
        UserPasswordUpdate passwordUpdate = new UserPasswordUpdate("wrongPassword", "Abc123!!", "Abc123!!");
        try (MockedStatic<PasswordUtil> mockedPasswordUtil = mockStatic(PasswordUtil.class)) {
            // mock verifying the users password and entered password
            mockedPasswordUtil.when(() -> PasswordUtil.verifyPassword(eq("password"), eq(user.getPassword())))
                    .thenReturn(true);

            UserUpdatePasswordException exception = assertThrows(UserUpdatePasswordException.class,
                    () -> userService.updateUserPassword(user, passwordUpdate));
            assertEquals(UserValidation.OLD_PASSWORD_INCORRECT, exception.getOldPasswordError());
        }
    }

    @Test
    void testUpdatePassword_LowStrengthNewPassword_UserUpdatePasswordExceptionThrown() {
        UserPasswordUpdate passwordUpdate = new UserPasswordUpdate("password", "password", "password");
        try (MockedStatic<PasswordUtil> mockedPasswordUtil = mockStatic(PasswordUtil.class)) {
            // mock verifying the users password and entered password
            mockedPasswordUtil.when(() -> PasswordUtil.verifyPassword(eq("password"), eq(user.getPassword())))
                    .thenReturn(true);

            UserUpdatePasswordException exception = assertThrows(UserUpdatePasswordException.class,
                    () -> userService.updateUserPassword(user, passwordUpdate));
            assertEquals(UserValidation.PASSWORD_LOW_STRENGTH, exception.getNewPasswordError());
        }
    }

    @Test
    void testUpdatePassword_MismatchNewRetypedPasswords_UserUpdatePasswordExceptionThrown() {
        UserPasswordUpdate passwordUpdate = new UserPasswordUpdate("password", "Abc123!!", "Cba123!!");
        try (MockedStatic<PasswordUtil> mockedPasswordUtil = mockStatic(PasswordUtil.class)) {
            // mock verifying the users password and entered password
            mockedPasswordUtil.when(() -> PasswordUtil.verifyPassword(eq("password"), eq(user.getPassword())))
                    .thenReturn(true);

            UserUpdatePasswordException exception = assertThrows(UserUpdatePasswordException.class,
                    () -> userService.updateUserPassword(user, passwordUpdate));
            assertEquals(UserValidation.PASSWORD_RETYPE_NO_MATCH, exception.getRetypedNewPasswordError());
        }
    }

    @Test
    void testUpdateUserPassword_HashFails_ShouldThrowInternalServerError() {
        UserPasswordUpdate passwordUpdate = new UserPasswordUpdate("password", "Abc123!!", "Abc123!!");
        try (MockedStatic<PasswordUtil> mockedPasswordUtil = mockStatic(PasswordUtil.class)) {
            // mock verifying the users password and entered password
            mockedPasswordUtil.when(() -> PasswordUtil.verifyPassword(eq("password"), eq(user.getPassword())))
                    .thenReturn(true);

            // mock hashPasswordWithSalt throwing an exception
            mockedPasswordUtil.when(() -> PasswordUtil.hashPasswordWithSalt(Mockito.anyString(), Mockito.any()))
                    .thenThrow(new NoSuchAlgorithmException("Hashing failed"));

            ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> userService.updateUserPassword(user, passwordUpdate));
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), exception.getStatusCode().value());
        }
    }

    /* Valid update password requests */
    @Test
    void testUpdatePassword_successfulUpdate1() {
        UserPasswordUpdate passwordUpdate = new UserPasswordUpdate("password", "NewPass123!!", "NewPass123!!");
        try (MockedStatic<PasswordUtil> mockedPasswordUtil = Mockito.mockStatic(PasswordUtil.class)) {
            mockedPasswordUtil.when(() -> PasswordUtil.verifyPassword(eq("password"), eq(user.getPassword())))
                    .thenReturn(true);
            mockedPasswordUtil.when(() -> PasswordUtil.hashPasswordWithSalt(eq("NewPass123!!"), any()))
                    .thenReturn("hashedNewPass123");

            userService.updateUserPassword(user, passwordUpdate);

            // Ensure password was updated
            assertEquals("hashedNewPass123", user.getPassword());

            // Verify that the user is saved
            verify(userRepository, times(1)).save(user);
        }
    }
}
