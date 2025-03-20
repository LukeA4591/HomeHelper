package nz.ac.canterbury.seng302.homehelper.service;

import jakarta.mail.MessagingException;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.VerificationToken;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.repository.VerificationTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

/**
 * Service class for user verification emails, defined by the @link{Service} annotation.
 * This class links automatically with @link{VerificationTokenRepository}, see @link{Autowired}
 * constructor below
 */
@Service
public class VerificationEmailService {

    private final EmailService emailService;
    private final VerificationTokenRepository verificationTokenRepository;

    @Autowired
    public VerificationEmailService(EmailService emailService, VerificationTokenRepository verificationTokenRepository, UserRepository userRepository) {
        this.emailService = emailService;
        this.verificationTokenRepository = verificationTokenRepository;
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

        // Sets the expiry date 10 minutes in the future
        LocalDateTime expiryDate = LocalDateTime.now().plusMinutes(10);

        // Deletes token before sending to prevent a user getting two tokens
        verificationTokenRepository.deleteByUser(user);

        VerificationToken verificationToken = new VerificationToken(verificationCode, user, expiryDate);
        verificationTokenRepository.save(verificationToken);

        // Maps verification num to verificationCode string so that it can be parsed into the template.
        Map<String, Object> verificationCodeMapping = Map.of("verificationCode", verificationCode);
        emailService.sendHtmlTemplateEmail("verificationMail.html", user.getEmail(), "HomeHelper Verification Code", verificationCodeMapping);
    }

    /**
     * Checks if the user's inputted code is the same as the one sent to the email
     * @param userEnteredCode The code the user inputs on the verification page
     * @param user The user being verified
     * @return If the code sent to the user matches the inputted code
     */
    public boolean verifyVerificationCode(String userEnteredCode, User user) {
        Optional<VerificationToken> repoToken = verificationTokenRepository.findByUser(user);

        if (repoToken.isEmpty()) {
            return false;
        }

        VerificationToken verificationToken = repoToken.get();

        if (verificationToken.isTokenExpired()) {
            verificationTokenRepository.delete(verificationToken);
            return false;
        }

        return verificationToken.getToken().equals(userEnteredCode);
    }

    /**
     * Deletes a token based on the user it related to
     * @param user the user the token relates to
     */
    public void deleteTokenByUser(User user) {
        verificationTokenRepository.deleteByUser(user);
    }


}
