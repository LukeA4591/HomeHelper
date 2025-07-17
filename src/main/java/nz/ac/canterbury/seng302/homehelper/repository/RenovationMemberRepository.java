package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationMember;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.key.RenovationMemberKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Renovation member repository accessor using Spring's @link{CrudRepository}
 */
@Repository
public interface RenovationMemberRepository extends JpaRepository<RenovationMember, RenovationMemberKey> {

    /**
     * Finds all RenovationMember entities associated with a given Renovation.
     *
     * @param renovation the renovation to find members for
     * @return a list of RenovationMember entities belonging to the given renovation
     */
    List<RenovationMember> findByRenovation(Renovation renovation);

    /**
     * Finds all RenovationMember entities associated with a given User.
     *
     * @param user the user to find renovation memberships for
     * @return a list of RenovationMember entities where the user is a member
     */
    List<RenovationMember> findByUser(User user);

    @Query("""
            SELECT DISTINCT r2
            FROM RenovationMember r1
            JOIN RenovationMember r2 ON r1.renovation = r2.renovation
            WHERE r1.user = :user
              AND r2.user != :user
              AND (
                  :query = '' OR
                  LOWER(r2.user.email) LIKE LOWER(CONCAT('%', :query, '%')) OR
                  LOWER(CONCAT(r2.user.fname, ' ', r2.user.lname)) LIKE LOWER(CONCAT('%', :query, '%'))
              )
            """)
    List<RenovationMember> findMatchingKnownUsers(User user, String query);
}
