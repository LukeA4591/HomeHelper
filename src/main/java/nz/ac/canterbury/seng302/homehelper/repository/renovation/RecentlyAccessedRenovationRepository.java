package nz.ac.canterbury.seng302.homehelper.repository.renovation;

import nz.ac.canterbury.seng302.homehelper.entity.renovation.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.RecentlyAccessedRenovation;
import nz.ac.canterbury.seng302.homehelper.entity.user.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RecentlyAccessedRenovationRepository extends CrudRepository<RecentlyAccessedRenovation, Long> {

    /**
     * Check if a user has accessed a given renovation before
     *
     * @param renovation The renovation to check
     * @param user       The user to check
     * @return           An optional containing a RecentlyAccessedRenovation if a user has accessed the given renovation
     *                   before, otherwise empty.
     */
    @Query("SELECT r FROM RecentlyAccessedRenovation r WHERE r.renovation = :renovation AND r.user = :user")
    Optional<RecentlyAccessedRenovation>findByRenovationAndUser(Renovation renovation, User user);
}
