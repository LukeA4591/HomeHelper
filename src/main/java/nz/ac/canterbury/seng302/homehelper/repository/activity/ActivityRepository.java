package nz.ac.canterbury.seng302.homehelper.repository.activity;

import nz.ac.canterbury.seng302.homehelper.entity.activity.LiveUpdate;
import nz.ac.canterbury.seng302.homehelper.entity.user.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;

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

}
