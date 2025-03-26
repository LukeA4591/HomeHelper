package nz.ac.canterbury.seng302.homehelper.integration;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.VerificationToken;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.repository.VerificationTokenRepository;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;


@SpringBootTest
@Transactional
public class VerificationEmailServiceTest {
//
//    @MockBean
//    private EmailService emailService;
//
//    @Autowired
//    private VerificationEmailService verificationEmailService;
//
//    @Autowired
//    private UserRepository userRepository;
//
//    private User user;
//    @Autowired
//    private VerificationTokenRepository verificationTokenRepository;
//
//    @BeforeEach
//    public void setUp() {
//        // User with valid token
//        user = new User();
//        user.setFname("jane");
//        user.setLname("doe");
//        user.setEmail("test@test.com");
//        user.setPassword("Abc123!!");
//        user = userRepository.save(user);
//    }
//
//    @Test
//    public void generateVerificationCode_methodCalled_returnSixDigitCode() {
//        String code = verificationEmailService.generateVerificationEmailCode();
//        assertNotNull(code);
//        assertEquals(code.length(), 6);
//    }
//
//    @Test
//    public void sendVerificationEmail_validParameters_sendEmailWithVerificationCode() throws Exception {
//        String emailTemplate = "email/registerVerificationMailTemplate.html";
//        String userEmail = user.getEmail();
//        String emailSubject = "HomeHelper Verification Code";
//
//        verificationEmailService.sendVerificationEmail(user);
//
//        // Unchecked method warning isn't a problem and trying to fix it as IntelliJ suggests makes more problems
//        ArgumentCaptor<Map<String, Object>> mapCaptor = ArgumentCaptor.forClass(Map.class);
//        verify(emailService).sendHtmlTemplateEmail(eq(emailTemplate), eq(userEmail), eq(emailSubject), mapCaptor.capture());
//
//        Map<String, Object> emailMapping = mapCaptor.getValue();
//
//        // Check if the email has the correct code
//        assertTrue(emailMapping.containsKey("verificationCode"));
//        String code = (String) emailMapping.get("verificationCode");
//        assertEquals(6, code.length());
//        assertTrue(code.matches("\\d{6}"));
//
//    }
//
//    @Test
//    public void verifyVerificationCode_validToken_returnTrue() {
//        String validCode = "012345";
//        LocalDateTime validTime = LocalDateTime.now().plusMinutes(10);
//        VerificationToken validToken = new VerificationToken(validCode, user, validTime);
//        verificationTokenRepository.save(validToken);
//
//        assertTrue(verificationEmailService.verifyVerificationCode(validCode, user));
//    }
//
//    @Test
//    public void verifyVerificationCode_invalidInputtedCode_returnFalse() {
//        // The validCode is what the user would receive in the email
//        String validCode = "012345";
//        LocalDateTime validTime = LocalDateTime.now().plusMinutes(10);
//        VerificationToken validToken = new VerificationToken(validCode, user, validTime);
//        verificationTokenRepository.save(validToken);
//
//        // The "000000" is an incorrect code that is entered by the user and doesn't match the validCode
//        assertFalse(verificationEmailService.verifyVerificationCode("000000", user));
//    }
//
//    @Test
//    public void verifyVerificationCode_expiredToken_returnFalseAndTokenRemovedFromRepository() {
//        String expiredCode = "012345";
//        LocalDateTime expiredTime = LocalDateTime.now().minusMinutes(10);
//        VerificationToken expiredToken = new VerificationToken(expiredCode, user, expiredTime);
//        verificationTokenRepository.save(expiredToken);
//
//        assertFalse(verificationEmailService.verifyVerificationCode(expiredCode, user));
//
//        // Checks if the token is removed from the repository
//        Optional<VerificationToken> foundExpiredToken = verificationTokenRepository.findByUser(user);
//        assertTrue(foundExpiredToken.isEmpty());
//    }
//
//    @Test
//    public void verifyVerificationCode_noTokenExists_returnFalse() {
//        assertFalse(verificationEmailService.verifyVerificationCode("012345", user));
//    }
}
