package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.LostPasswordToken;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.LostPasswordTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAmount;
import java.util.Optional;
import java.util.UUID;

/**
 * Service class for handling lost password tokens. This service provides methods to create, find, and validate
 * lost password tokens.
 */
@Service
public class LostPasswordService {

    /**
     * The duration for which a token remains valid before expiration.
     */
    private static final TemporalAmount TOKEN_EXPIRATION = Duration.ofMinutes(10);

    private final LostPasswordTokenRepository lostPasswordTokenRepository;

    /**
     * Constructs a new LostPasswordService with the specified repository.
     *
     * @param lostPasswordTokenRepository the repository for managing lost password tokens
     */
    @Autowired
    public LostPasswordService(LostPasswordTokenRepository lostPasswordTokenRepository) {
        this.lostPasswordTokenRepository = lostPasswordTokenRepository;
    }

    /**
     * Finds a lost password token by its unique identifier and validates its expiration.
     *
     * @param token the UUID of the lost password token
     * @return an Optional containing the token if valid, or empty if expired or not found
     */
    public Optional<LostPasswordToken> findLostPasswordToken(UUID token) {
        return lostPasswordTokenRepository.findById(token)
                .filter(this::validateTokenOrDeleteFilter);
    }

    /**
     * Finds a lost password token associated with a given user and validates its expiration.
     *
     * @param user the user whose token is to be found
     * @return an {@code Optional} containing the token if valid, or empty if expired or not found
     */
    public Optional<LostPasswordToken> findLostPasswordToken(User user) {
        return lostPasswordTokenRepository.findByUser(user)
                .filter(this::validateTokenOrDeleteFilter);
    }

    /**
     * Creates a new lost password token for the specified user if none exists.
     *
     * @param user the user for whom the token is to be created
     * @return an {@code Optional} containing the newly created token, or empty if a valid token already exists
     */
    public Optional<LostPasswordToken> createLostPasswordToken(User user) {
        if (findLostPasswordToken(user).isPresent()) {
            return Optional.empty();
        }

        LocalDateTime expiryDate = LocalDateTime.now().plus(TOKEN_EXPIRATION);
        LostPasswordToken token = new LostPasswordToken(user, expiryDate);
        return Optional.of(lostPasswordTokenRepository.save(token));
    }

    /**
     * Validates a token's expiration. If expired, deletes it from the repository.
     *
     * @param token the lost password token to validate
     * @return true if the token should be filtered, false otherwise.
     */
    private boolean validateTokenOrDeleteFilter(LostPasswordToken token) {
        if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
            lostPasswordTokenRepository.delete(token);
            return true;
        }
        return false;
    }
}