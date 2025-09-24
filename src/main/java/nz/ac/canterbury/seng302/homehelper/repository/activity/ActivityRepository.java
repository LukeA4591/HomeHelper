package nz.ac.canterbury.seng302.homehelper.repository.activity;

import nz.ac.canterbury.seng302.homehelper.entity.activity.LiveUpdate;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for interacting with stored LiveActivity data.
 */
@Repository
public interface ActivityRepository extends CrudRepository<LiveUpdate, Long> {

    /**
     * Gets the 10 most recent live updates for a specific user, ordered by timestamp descending
     * @param userId The ID of the user to get updates for
     * @return List of the 10 most recent LiveUpdate entities for the user
     */
    @Query("SELECT lu FROM LiveUpdate lu WHERE lu.user.id = :userId ORDER BY lu.timestamp DESC LIMIT 10")
    List<LiveUpdate> findTop10ByUserIdOrderByTimestampDesc(Long userId);
}
