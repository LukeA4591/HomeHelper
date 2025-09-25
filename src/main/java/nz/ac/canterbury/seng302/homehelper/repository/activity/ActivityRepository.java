package nz.ac.canterbury.seng302.homehelper.repository.activity;

import nz.ac.canterbury.seng302.homehelper.entity.activity.LiveUpdate;
import nz.ac.canterbury.seng302.homehelper.entity.user.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;

import java.util.List;

import java.util.List;

/**
 * Repository for interacting with stored LiveActivity data.
 */
@Repository
public interface ActivityRepository extends CrudRepository<LiveUpdate, Long> {

    /**
     * Finds the most recent activity updates for a given user.
     *
     * @param user the user whose updates we want
     * @param pageable the max number of activities to return
     * @return list of recent LiveUpdate entries sorted by their timestamps
     */
    @Query("SELECT a FROM LiveUpdate a WHERE a.user = :user ORDER BY a.timestamp DESC")
    List<LiveUpdate> findLiveUpdatesByUser(User user, Pageable pageable);

    /**
     * Gets the 10 most recent live updates for a specific user, ordered by timestamp descending
     * @param userId The ID of the user to get updates for
     * @return List of the 10 most recent LiveUpdate entities for the user
     */
    @Query("SELECT lu FROM LiveUpdate lu WHERE lu.user.id = :userId ORDER BY lu.timestamp DESC LIMIT 10")
    List<LiveUpdate> findTop10ByUserIdOrderByTimestampDesc(Long userId);

    @Query(value = "SELECT lu.* FROM live_update lu " +
            "INNER JOIN renovation r ON lu.renovation_id = r.id " +
            "INNER JOIN renovation_member rm ON r.id = rm.renovation_id " +
            "WHERE rm.user_id = :userId " +
            "AND (rm.role = 0 " +  // 0 = OWNER ordinal
            "     OR (rm.role != 0 " +
            "         AND lu.activity_type NOT IN ('INVITE_ACCEPTED', 'INVITE_DECLINED'))) " +
            "ORDER BY lu.timestamp DESC " +
            "LIMIT 10",
            nativeQuery = true)
    List<LiveUpdate> findLast10UpdatesForUser(@Param("userId") Long userId);
}
