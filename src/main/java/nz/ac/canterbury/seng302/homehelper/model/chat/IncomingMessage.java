package nz.ac.canterbury.seng302.homehelper.model.chat;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a message that is received from a client in a chat channel.
 */
public class IncomingMessage {

    private final String content;

    /**
     * Constructs an IncomingMessage with the specified content.
     *
     * @param content The content of the incoming message.
     */
    @JsonCreator
    public IncomingMessage(@JsonProperty("content") String content) {
        this.content = content;
    }

    /**
     * Returns the content of the incoming message.
     *
     * @return The message content.
     */
    public String getContent() {
        return content;
    }
}
