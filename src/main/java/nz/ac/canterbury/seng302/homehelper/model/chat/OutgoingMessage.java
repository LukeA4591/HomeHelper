package nz.ac.canterbury.seng302.homehelper.model.chat;

import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatMessage;
import nz.ac.canterbury.seng302.homehelper.model.user.ChatUserDetails;

import java.time.Instant;

/**
 * Represents a message that is being sent from the server to a client in a chat channel.
 */
public record OutgoingMessage(long id, String content, Instant date, ChatUserDetails user) {

    /**
     * Constructs an OutgoingMessage with the given content.
     *
     * @param content The content of the message to be sent.
     */
    public OutgoingMessage {
    }

    public OutgoingMessage(ChatMessage chatMessage) {
        this(chatMessage.getId(),
                chatMessage.getContent(),
                chatMessage.getTimestamp(),
                new ChatUserDetails(chatMessage.getSender()));
    }
}
