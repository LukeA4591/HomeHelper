package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.LostPasswordToken;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.exceptions.token.TokenExpiredException;
import nz.ac.canterbury.seng302.homehelper.exceptions.UserUpdatePasswordException;
import nz.ac.canterbury.seng302.homehelper.exceptions.token.TokenInvalidException;
import nz.ac.canterbury.seng302.homehelper.repository.LostPasswordTokenRepository;
import nz.ac.canterbury.seng302.homehelper.validation.UserValidation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAmount;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Service class for handling lost password tokens. This service provides methods to create, find, and validate
 * lost password tokens.
 */
@Service
public class LostPasswordService {

    private final Logger logger = LoggerFactory.getLogger(LostPasswordService.class);

    /**
     * The duration for which a token remains valid before expiration.
     */
    private static final TemporalAmount TOKEN_EXPIRATION = Duration.ofMinutes(10);

    private final EmailService emailService;

    private final UserService userService;

    private final LostPasswordTokenRepository lostPasswordTokenRepository;

    /**
     * Constructs a new LostPasswordService.
     *
     * @param emailService The service responsible for sending emails.
     * @param userService The service for user-related operations.
     * @param lostPasswordTokenRepository The repository for managing lost password tokens.
     */
    @Autowired
    public LostPasswordService(EmailService emailService, UserService userService, LostPasswordTokenRepository lostPasswordTokenRepository) {
        this.emailService = emailService;
        this.userService = userService;
        this.lostPasswordTokenRepository = lostPasswordTokenRepository;
    }

    /**
     * Sends a password reset email to the specified email address.
     *
     * @param email the email of the user requesting the password reset.
     * @throws IllegalArgumentException If the email format is invalid.
     */
    public void sendResetPasswordEmail(String email) {
        String emailValidationError = UserValidation.validateEmailFormat(email);
        if (!emailValidationError.isEmpty()) {
            throw new IllegalArgumentException(emailValidationError);
        }

        User user = userService.findUserByEmail(email);
        if (user == null) {
            return;
        }

        createLostPasswordToken(user).ifPresent(lostPasswordToken -> {
            // this will need to be changed when we deploy
            String resetLink = "http://localhost:8080/reset-password?token=" + lostPasswordToken.getId().toString();
            Map<String, Object> model = Map.of("resetLink", resetLink);
            emailService.sendHtmlTemplateEmail("email/lostPasswordMailTemplate.html", user.getEmail(),
                    "HomeHelper Lost Password", model);
        });
    }

    /**
     * Resets the user's password if the provided token is valid.
     *
     * @param token The password reset token.
     * @param newPassword The new password.
     * @param confirmedNewPassword The confirmed new password.
     * @throws TokenInvalidException If the token is invalid.
     * @throws TokenExpiredException If the token has expired.
     * @throws UserUpdatePasswordException if the old password is incorrect, the new password does not meet strength
     *  requirements or the new passwords do not match.
     */
    public void resetPassword(String token, String newPassword, String confirmedNewPassword) {
        LostPasswordToken lostPasswordToken = findLostPasswordToken(token);
        User user = lostPasswordToken.getUser();
        userService.updateUserPassword(user, newPassword, confirmedNewPassword);
        lostPasswordTokenRepository.delete(lostPasswordToken);
    }

    /**
     * Finds a lost password token by its unique identifier and validates its expiration.
     *
     * @param token the lost password token as a string
     * @return the lost password token
     * @throws TokenInvalidException If the token is invalid.
     * @throws TokenExpiredException If the token has expired.
     */
    public LostPasswordToken findLostPasswordToken(String token) {
        if (token == null || token.isEmpty()) {
            throw new TokenInvalidException("Reset password link is invalid");
        }

        UUID uuid;
        try {
            uuid = UUID.fromString(token);
        } catch (IllegalArgumentException e) {
            throw new TokenInvalidException("Reset password link is invalid");
        }

        return findLostPasswordToken(uuid)
                .orElseThrow(() -> new TokenExpiredException("Reset password link has expired"));
    }

    /**
     * Finds a lost password token by its unique identifier and validates its expiration.
     *
     * @param token the UUID of the lost password token
     * @return an Optional containing the token if valid, or empty if expired or not found
     */
    public Optional<LostPasswordToken> findLostPasswordToken(UUID token) {
        return lostPasswordTokenRepository.findById(token)
                .flatMap(this::validateTokenOrDeleteFilter);
    }

    /**
     * Finds a lost password token associated with a given user and validates its expiration.
     *
     * @param user the user whose token is to be found
     * @return an Optional containing the token if valid, or empty if expired or not found
     */
    public Optional<LostPasswordToken> findLostPasswordToken(User user) {
        return lostPasswordTokenRepository.findByUser(user)
                .flatMap(this::validateTokenOrDeleteFilter);
    }

    /**
     * Creates a new lost password token for the specified user if none exists.
     *
     * @param user the user for whom the token is to be created
     * @return an Optional containing the newly created token, or empty if a valid token already exists
     */
    public Optional<LostPasswordToken> createLostPasswordToken(User user) {
        // check if there is already a lost password token for the given user that is not expired
        if (findLostPasswordToken(user).isPresent()) {
            return Optional.empty();
        }

        LocalDateTime expiryDate = LocalDateTime.now().plus(TOKEN_EXPIRATION);
        LostPasswordToken token = new LostPasswordToken(user, expiryDate);
        return Optional.of(lostPasswordTokenRepository.save(token));
    }

    /**
     * Validates whether a token has expired. If expired, deletes it from the repository.
     *
     * @param token the lost password token to validate.
     * @return an Optional containing the valid token, or empty if expired.
     */
    private Optional<LostPasswordToken> validateTokenOrDeleteFilter(LostPasswordToken token) {
        if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
            lostPasswordTokenRepository.delete(token);
            return Optional.empty();
        }
        return Optional.of(token);
    }
}