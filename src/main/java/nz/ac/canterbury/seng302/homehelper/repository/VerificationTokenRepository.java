package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.VerificationToken;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.CrudRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * VerificationToken repository accessor using Spring's @link{CrudRepository}
 */
public interface VerificationTokenRepository extends CrudRepository<VerificationToken, Long> {
    /**
     * Gets all expired tokens
     * @param time the current time
     * @return a list of expired verification tokens
     */
    List<VerificationToken> findByExpiryDateBefore(LocalDateTime time);
    Optional<VerificationToken> findByUser(User user);

    /**
     * Deletes a token given a user
     * @param user the user linked to the token
     */
    @Transactional
    @Modifying
    void deleteByUser(User user);

}
