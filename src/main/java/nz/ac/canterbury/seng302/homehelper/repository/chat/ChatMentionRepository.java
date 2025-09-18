package nz.ac.canterbury.seng302.homehelper.repository.chat;

import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatMention;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMentionRepository extends JpaRepository<ChatMention, Long> {

    @Query("""
        select cm
        from ChatMention cm
        join fetch cm.message m
        join fetch m.channel ch
        where cm.mentionedUser.id = :userId
          and cm.seen = false
        order by m.timestamp desc
    """)
    List<ChatMention> findUnseenMentionsWithMessageAndChannel(Long userId);
}
