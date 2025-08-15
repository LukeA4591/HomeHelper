package nz.ac.canterbury.seng302.homehelper.repository.chat;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatChannel;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for accessing and querying ChatChannel entities from the database.
 */
@Repository
public interface ChatChannelRepository extends CrudRepository<ChatChannel, Long> {

    /**
     * Retrieves a list of chat channels associated with a renovation.
     *
     * @param renovation the renovation to retrieve channels from.
     * @return a list of chat channels associated with a renovation.
     */
    List<ChatChannel> findByRenovation(Renovation renovation);

    /**
     * Checks if a user is a member of a chat channel by querying the join table.
     *
     * @param channelId the ID of the chat channel
     * @param userId    the ID of the user
     * @return true if the user is a member of the channel, false otherwise
     */
    @Query("SELECT COUNT(*) > 0 FROM ChatChannel c JOIN c.members m WHERE c.id = :channelId AND m.id = :userId")
    boolean isUserMemberOfChannel(
            @Param("channelId") long channelId,
            @Param("userId") long userId
    );

    @Query("""
        SELECT c
        FROM ChatChannel c
        WHERE c.renovation = :renovation
          AND (:user MEMBER OF c.members)
    """)
    List<ChatChannel> findByUserAndRenovation(
            @Param("user") User user,
            @Param("renovation") Renovation renovation
    );
}
