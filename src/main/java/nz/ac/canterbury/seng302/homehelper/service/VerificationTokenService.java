package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.VerificationToken;
import nz.ac.canterbury.seng302.homehelper.repository.VerificationTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service class for VerificationToken, defined by the @link{Service} annotation.
 * This class links automatically with @link{VerificationTokenRepository}, see @link{Autowired}
 * constructor below
 */
@Service
public class VerificationTokenService {

    private final VerificationTokenRepository verificationTokenRepository;
    private final UserService userService;

    /**
     * Constructs a @code{VerificationTokenService} using verificationTokenRepository
     * @param verificationTokenRepository the repository for handling verification tokens
     * @param userService the service for handling users
     */
    @Autowired
    public VerificationTokenService(VerificationTokenRepository verificationTokenRepository, UserService userService) {
        this.verificationTokenRepository = verificationTokenRepository;
        this.userService = userService;
    }

    /**
     * Deletes any expired tokens every 10 seconds
     */
    @Scheduled(fixedRate = 10000)
    public void cleanExpiredTokens() {
        // Gets all tokens that are expired
        /* Note: The LocalDateTime is gathered from the server that is running the application, not the user
        This means that if implemented on a separate server, a user cannot break this by changing their system's time */
        List<VerificationToken> expiredVerificationTokens = verificationTokenRepository.findByExpiryDateBefore(LocalDateTime.now());

        for (VerificationToken verificationToken : expiredVerificationTokens) {
            User user = verificationToken.getUser();
            verificationTokenRepository.delete(verificationToken);

            if (!user.isActivated()) {
                userService.deleteUser(user);
            }
        }
    }
}
