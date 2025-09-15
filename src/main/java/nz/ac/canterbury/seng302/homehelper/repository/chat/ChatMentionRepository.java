package nz.ac.canterbury.seng302.homehelper.repository.chat;

import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatMention;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMentionRepository extends JpaRepository<ChatMention, Long> {

    /**
     * Find all unseen mentions for a specific user
     * @param userId the ID of the mentioned user
     * @return list of unseen ChatMention entities
     */
    List<ChatMention> findByMentionedUserIdAndSeenFalse(Long userId);
}
