package nz.ac.canterbury.seng302.homehelper.model.chat;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Represents a message that is received from a client in a chat channel.
 */
public record IncomingMessage(String content, Long channelId, Long renovationId, List<Long> mentions) {

    /**
     * Constructs an IncomingMessage with the specified content.
     *
     * @param content The content of the incoming message.
     */
    @JsonCreator
    public IncomingMessage(@JsonProperty("content") String content, @JsonProperty("channelId") Long channelId, @JsonProperty("renovationId") Long renovationId, @JsonProperty("mentions") List<Long> mentions) {
        this.content = content;
        this.channelId = channelId;
        this.renovationId = renovationId;
        this.mentions = mentions;
    }

    /**
     * Returns the content of the incoming message.
     *
     * @return The message content.
     */
    @Override
    public String content() {
        return content;
    }

    @Override
    public Long channelId() {
        return channelId;
    }

    @Override
    public Long renovationId() {
        return renovationId;
    }

    @Override
    public List<Long> mentions() { return mentions; }
}
