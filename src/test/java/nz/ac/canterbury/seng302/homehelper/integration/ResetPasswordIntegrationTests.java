package nz.ac.canterbury.seng302.homehelper.integration;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.LostPasswordToken;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.LostPasswordTokenRepository;
import nz.ac.canterbury.seng302.homehelper.service.LostPasswordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.validation.UserValidation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class ResetPasswordIntegrationTests {

    private static final String VALID_EMAIL = "test@gmail.com";
    private static final String VALID_PASSWORD = "Abc123!!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private LostPasswordService lostPasswordService;

    @Autowired
    private LostPasswordTokenRepository lostPasswordTokenRepository;

    /* lost-password */
    @Test
    public void testLostPassword_WhenRequested_ThenShowsLostPasswordView() throws Exception {
        mockMvc.perform(get("/lost-password"))
                .andExpect(status().isOk())
                .andExpect(view().name("lostPassword"))
                .andExpect(model().attribute("email", ""));
    }

    @ParameterizedTest
    @EmptySource
    @ValueSource(strings = {
            "invalid-email",
            "invalid@email",
            "invalid@email.",
            "@invalid.com",
            "invalid@.com",
            "invalid@email..com"
    })
    public void testLostPassword_WhenSubmitInvalidEmail_ThenShowsLostPasswordViewWithEmailErrorMessage(String input) throws Exception {
        mockMvc.perform(post("/lost-password")
                        .with(csrf())
                        .param("email", input))
                .andExpect(status().isOk())
                .andExpect(view().name("lostPassword"))
                .andExpect(model().attribute("emailErrorMessage", UserValidation.EMAIL_INVALID_FORMAT));
    }

    @Test
    public void testLostPassword_WhenSubmitValidEmailAssociatedWithUser_ThenShowsLostPasswordViewWithEmailSuccessMessage() throws Exception {
        // setup user
        userService.addUser(new User("John", "Smith", VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD));
        mockMvc.perform(post("/lost-password").with(csrf()).param("email", VALID_EMAIL))
                .andExpect(view().name("lostPassword"))
                .andExpect(model().attribute("emailSentMessage", "An email was sent to the address if it was recognised"));
    }

    @Test
    public void testLostPassword_WhenSubmitValidEmailNotAssociatedWithUser_ThenShowsLostPasswordViewWithEmailSuccessMessage() throws Exception {
        // assert a user with this email does not exist
        assertNull(userService.findUserByEmail(VALID_EMAIL));
        mockMvc.perform(post("/lost-password").with(csrf()).param("email", VALID_EMAIL))
                .andExpect(view().name("lostPassword"))
                .andExpect(model().attribute("emailSentMessage", "An email was sent to the address if it was recognised"));
    }

    /* reset-password */
    @Test
    public void testResetPassword_WhenNoToken_ThenRedirectsToLoginWithErrorMessage() throws Exception {
        mockMvc.perform(get("/reset-password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attribute("errorMessage", "Reset password link is invalid"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "invalid-token",
            "12345",
            "abc-def-ghi",
            "urn:uuid:"
    })
    public void testResetPassword_WhenNonUUIDToken_ThenRedirectsToLoginWithResetPasswordLinkInvalidErrorMessage(String input) throws Exception {
        mockMvc.perform(get("/reset-password")
                        .param("token", input))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attribute("errorMessage", "Reset password link is invalid"));
    }

    @Test
    public void testResetPassword_WheValidExpiredToken_ThenRedirectsToLoginWithResetPasswordLinkExpiredErrorMessage() throws Exception {
        // setup user and valid reset password token
        User user = userService.addUser(new User("John", "Smith", VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD));
        LostPasswordToken lostPasswordToken = lostPasswordService.createLostPasswordToken(user).orElseThrow();
        lostPasswordToken.setExpiryDate(lostPasswordToken.getExpiryDate().minusHours(1));

        mockMvc.perform(get("/reset-password")
                        .param("token", lostPasswordToken.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attribute("errorMessage", "Reset password link has expired"));
    }

    @Test
    public void testResetPassword_WhenValidToken_ThenShowsResetPasswordView() throws Exception {
        // setup user and valid reset password token
        User user = userService.addUser(new User("John", "Smith", VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD));
        LostPasswordToken lostPasswordToken = lostPasswordService.createLostPasswordToken(user).orElseThrow();
        lostPasswordTokenRepository.save(lostPasswordToken);

        mockMvc.perform(get("/reset-password")
                        .param("token", lostPasswordToken.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(model().attribute("token", lostPasswordToken.getId().toString()))
                .andExpect(model().attributeDoesNotExist("newPassword"))
                .andExpect(model().attributeDoesNotExist("confirmedNewPassword"));
    }

    @ParameterizedTest
    @EmptySource
    @ValueSource(strings = {
            "Short1!",
            "lowercase123!",
            "UPPERCASE123!",
            "NoNumberPass!",
            "NoSpecialChar123",
    })
    public void testResetPassword_WhenSubmitValidTokenAndInvalidNewPassword_ThenShowsResetPasswordViewWithNewPasswordError(String input) throws Exception {
        // setup user and valid reset password token
        User user = userService.addUser(new User("John", "Smith", VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD));
        LostPasswordToken lostPasswordToken = lostPasswordService.createLostPasswordToken(user).orElseThrow();
        lostPasswordTokenRepository.save(lostPasswordToken);

        mockMvc.perform(post("/reset-password")
                        .with(csrf())
                        .param("token", lostPasswordToken.getId().toString())
                        .param("newPassword", input)
                        .param("confirmedNewPassword", input))
                .andExpect(status().isOk())
                .andExpect(view().name("resetPassword"))
                .andExpect(model().attribute("token", lostPasswordToken.getId().toString()))
                .andExpect(model().attribute("newPasswordError", UserValidation.PASSWORD_LOW_STRENGTH));
    }

    @Test
    public void testResetPassword_WhenSubmitValidTokenAndMismatchingNewPasswords_ThenShowsResetPasswordViewWithConfirmedNewPasswordError() throws Exception {
        // setup user and valid reset password token
        User user = userService.addUser(new User("John", "Smith", VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD));
        LostPasswordToken lostPasswordToken = lostPasswordService.createLostPasswordToken(user).orElseThrow();
        lostPasswordTokenRepository.save(lostPasswordToken);

        mockMvc.perform(post("/reset-password")
                        .with(csrf())
                        .param("token", lostPasswordToken.getId().toString())
                        .param("newPassword", "NewPassword123!!")
                        .param("confirmedNewPassword", "NotTheSamePassword123!!"))
                .andExpect(status().isOk())
                .andExpect(view().name("resetPassword"))
                .andExpect(model().attribute("token", lostPasswordToken.getId().toString()))
                .andExpect(model().attribute("confirmedNewPasswordError", UserValidation.PASSWORD_RETYPE_NO_MATCH));
    }

    @Test
    public void testResetPassword_WhenSubmitValidTokenAndValidNewPasswords_ThenUpdatePasswordAndShowLoginViewWithPasswordResetMessageAndTokenIsExpired() throws Exception {
        // setup user and valid reset password token
        String newPassword = "NewPassword123!!";
        User user = userService.addUser(new User("John", "Smith", VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD));
        LostPasswordToken lostPasswordToken = lostPasswordService.createLostPasswordToken(user).orElseThrow();
        lostPasswordTokenRepository.save(lostPasswordToken);

        mockMvc.perform(post("/reset-password")
                        .with(csrf())
                        .param("token", lostPasswordToken.getId().toString())
                        .param("newPassword", newPassword)
                        .param("confirmedNewPassword", newPassword))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attribute("successMessage", "Your password has been reset."));

        // check the password was actually updated
        User updatedUser = userService.findUserById(user.getId());
        assertTrue(userService.verifyPassword(newPassword, updatedUser.getPassword()));

        // check the lost password token has expired
        assertTrue(lostPasswordService.findLostPasswordToken(lostPasswordToken.getId()).isEmpty());
    }
}
