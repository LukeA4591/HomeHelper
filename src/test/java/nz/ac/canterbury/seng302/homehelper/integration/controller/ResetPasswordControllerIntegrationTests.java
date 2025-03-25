package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.controller.ResetPasswordController;
import nz.ac.canterbury.seng302.homehelper.entity.LostPasswordToken;
import nz.ac.canterbury.seng302.homehelper.security.CustomAuthenticationProvider;
import nz.ac.canterbury.seng302.homehelper.security.SecurityConfiguration;
import nz.ac.canterbury.seng302.homehelper.service.LostPasswordService;
import nz.ac.canterbury.seng302.homehelper.service.ResetPasswordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ResetPasswordController.class)
@Import(SecurityConfiguration.class)
@Transactional
public class ResetPasswordControllerIntegrationTests {
    private static final String INVALID_EMAIL = "test@test";
    private static final String VALID_EMAIL = "test@test.com";
    private static final String INVALID_EMAIL_ERROR_MESSAGE = "Invalid email";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LostPasswordService lostPasswordService;

    // required for user advice
    @MockBean
    private UserService userService;

    // required for the security configuration
    @MockBean
    private CustomAuthenticationProvider customAuthenticationProvider;

//    @Test
//    void testGetLostPasswordTemplate_RequestSuccess_ReturnsLostPasswordView() throws Exception {
//        // check that the email is not prefilled
//        mockMvc.perform(get("/lost-password"))
//                .andExpect(status().isOk())
//                .andExpect(view().name("lostPassword"))
//                .andExpect(model().attribute("email", ""));
//    }
//
//    @Test
//    void testPostLostPassword_InvalidEmail_ThrowsUserUpdatePasswordException() throws Exception {
//        doThrow(new IllegalArgumentException(INVALID_EMAIL_ERROR_MESSAGE))
//                .when(lostPasswordService)
//                .sendResetPasswordEmail(INVALID_EMAIL);
//
//        mockMvc.perform(post("/lost-password").with(csrf()).param("email", INVALID_EMAIL))
//                .andExpect(status().isOk())
//                .andExpect(view().name("lostPassword"))
//                .andExpect(model().attributeExists("emailErrorMessage"))
//                .andExpect(model().attribute("emailErrorMessage", INVALID_EMAIL_ERROR_MESSAGE));
//    }
//
//    @Test
//    void postLostPassword_ValidEmail_SendsResetEmail() throws Exception {
//        mockMvc.perform(post("/lost-password").with(csrf()).param("email", VALID_EMAIL))
//                .andExpect(status().isOk())
//                .andExpect(view().name("lostPassword"))
//                .andExpect(model().attributeExists("emailSentMessage"));
//
//        verify(lostPasswordService).sendResetPasswordEmail(VALID_EMAIL);
//    }

//    @Test
//    void testGetResetPasswordTemplate_TokenProvided_ReturnsResetPasswordView() throws Exception {
//        // check that the password and confirmedPassword are not prefilled
//        LostPasswordToken lostPasswordToken = new LostPasswordToken();
//        when(lostPasswordService.findLostPasswordToken(anyString())).thenReturn(new)
//
//        mockMvc.perform(get("/reset-password").param("token", "token"))
//                .andExpect(status().isOk())
//                .andExpect(view().name("resetPassword"))
//                .andExpect(model().attribute("password", is(nullValue())))
//                .andExpect(model().attribute("confirmedPassword", is(nullValue())));
//    }
//
//    @Test
//    void testGetResetPasswordTemplate_TokenNotProvided_RedirectsToLogin() throws Exception {
//        mockMvc.perform(get("/reset-password"))
//                .andExpect(status().is3xxRedirection())
//                .andExpect(redirectedUrl("/login"));
//    }
}
