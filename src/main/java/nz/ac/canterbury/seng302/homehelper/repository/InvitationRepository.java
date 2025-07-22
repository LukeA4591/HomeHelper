package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Invitation;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InvitationRepository extends CrudRepository<Invitation, UUID> {


    /**
     * Finds an invitation by its id
     *
     * @param id the id of the invitation
     * @return An optional containing the invitation if found, otherwise empty.
     */
    @Query("SELECT i from Invitation i WHERE i.id = :id")
    Optional<Invitation> findByInvitationId(UUID id);


    /**
     * Finds an invitation by its renovation and user
     *
     * @param renovation the associated renovation
     * @param user       the associated user
     * @return An optional containing the invitation if found, otherwise empty. Invitations between a user and
     * renovation are unique so no need for a list
     */
    @Query("Select i FROM Invitation i WHERE i.renovation = :renovation and i.user = :user")
    Optional<Invitation> findByRenovationAndUser(Renovation renovation, User user);

    @Query("SELECT i FROM Invitation i WHERE i.renovation = :reno")
    List<Invitation> findByRenovation(Renovation reno);

    /**
     * Retrieves a list of invitations for a given renovation owner where the email associated
     * with the invitation matches the provided query string (case-insensitive).
     * If the invitation is linked to a registered user, the user's email is used for matching.
     * Otherwise, the fallback email field on the invitation entity is used.
     *
     * @param owner the owner of the renovation for which invitations are being searched
     * @param query the email query string to match against the user or invitation email
     * @return a list of invitations matching the email query under the specified renovation owner
     */
    @Query("""
                SELECT i FROM Invitation i
                LEFT JOIN i.user u
                WHERE i.renovation.owner = :owner
                  AND LOWER(COALESCE(u.email, i.email)) LIKE LOWER(CONCAT('%', :query, '%'))
            """)
    List<Invitation> findByRenovationOwner(User owner, String query);
}
