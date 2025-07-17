package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationMember;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.key.RenovationMemberKey;
import org.springframework.data.jpa.repository.JpaRepository;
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
}
