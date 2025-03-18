package nz.ac.canterbury.seng302.homehelper.service;

import jakarta.mail.MessagingException;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;

/**
 * Service class for user verification emails, defined by the @link{Service} annotation.
 */
@Service
public class VerificationEmailService {

    private final EmailService emailService;
    private final UserService userService;

    @Autowired
    public VerificationEmailService(EmailService emailService, UserService userService) {
        this.emailService = emailService;
        this.userService = userService;
    }

    /**
     * Makes a random 6-digit number to be sent to a user
     * @return a 6-digit code (e.g. 012345)
     */
    public String generateVerificationEmailCode() {
        int verificationCode = new Random().nextInt(999999);
        return String.format("%06d", verificationCode);
    }

    /**
     * Sends a generated 6-digit code to a user's email
     * @param user The user that the code is sent to
     */
    public void sendVerificationEmail(User user) throws MessagingException {
        String verificationCode = generateVerificationEmailCode();
        userService.updateVerificationToken(user, verificationCode);
        // Maps verification num to verificationCode string so that it can be parsed into the template.
        Map<String, Object> verificationCodeMapping = Map.of("verificationCode", verificationCode);
        emailService.sendHtmlTemplateEmail("verificationMail.html", user.getEmail(), "HomeHelper Verification Code", verificationCodeMapping);
    }

    /**
     * Checks if the user's inputted code is the same as the one sent to the email
     * @param userEnteredCode The code the user inputs on the verification page
     * @param sentCode The code sent to the email
     * @return If the code sent to the user matches the inputted code
     */
    public boolean verifyVerificationCode(String userEnteredCode, String sentCode) {
        return sentCode.equals(userEnteredCode);
    }
}
