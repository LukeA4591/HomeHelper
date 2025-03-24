package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.LostPasswordToken;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for managing lost password tokens in the database.
 * This interface provides methods for retrieving and deleting lost password tokens.
 */
@Repository
public interface LostPasswordTokenRepository extends CrudRepository<LostPasswordToken, UUID> {

    @Query("SELECT lpt FROM LostPasswordToken lpt WHERE lpt.user = :user")
    Optional<LostPasswordToken> findByUser(@Param("user") User user);

    /**
     * Deletes all lost password tokens that have expired.
     * This method removes any tokens where the expiry date is in the past.
     */
    @Modifying
    @Query("DELETE FROM LostPasswordToken pt WHERE pt.expiryDate <= CURRENT_TIMESTAMP")
    void deleteExpiredTokens();
}
