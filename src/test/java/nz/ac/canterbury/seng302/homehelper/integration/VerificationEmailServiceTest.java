package nz.ac.canterbury.seng302.homehelper.integration;

import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.VerificationEmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.util.Map;


@SpringBootTest
public class VerificationEmailServiceTest {

    @MockBean
    private EmailService emailService;

    @Autowired
    private VerificationEmailService verificationEmailService;

    @Autowired
    private UserRepository userRepository;

    private User user;

    @BeforeEach
    public void setUp() {
        // User with valid token
        user = new User();
        user.setFname("jane");
        user.setLname("doe");
        user.setEmail("test@test.com");
        user.setPassword("Abc123!!");
        user = userRepository.save(user);
    }

    @Test
    public void generateVerificationCode_methodCalled_ReturnSixDigitCode() {
        String code = verificationEmailService.generateVerificationEmailCode();
        assertNotNull(code);
        assertEquals(code.length(), 6);
    }

    @Test
    public void sendVerificationEmail_validParameters_sendEmailWithVerificationCode() throws Exception {
        String emailTemplate = "verificationMail.html";
        String userEmail = user.getEmail();
        String emailSubject = "HomeHelper Verification Code";

        verificationEmailService.sendVerificationEmail(user);

        ArgumentCaptor<Map<String, Object>> mapCaptor = ArgumentCaptor.forClass(Map.class);
        verify(emailService).sendHtmlTemplateEmail(eq(emailTemplate), eq(userEmail), eq(emailSubject), mapCaptor.capture());

        Map<String, Object> emailMapping = mapCaptor.getValue();

        assertTrue(emailMapping.containsKey("verificationCode"));
        String code = (String) emailMapping.get("verificationCode");
        assertEquals(6, code.length());
        assertTrue(code.matches("\\d{6}"));

    }



}
