package nz.ac.canterbury.seng302.homehelper.model.chat;

/**
 * Represents a message that is being sent from the server to a client in a chat channel.
 */
public record OutgoingMessage(String content) {

    /**
     * Constructs an OutgoingMessage with the given content.
     *
     * @param content The content of the message to be sent.
     */
    public OutgoingMessage {
    }

    /**
     * Returns the content of the outgoing message.
     *
     * @return The message content.
     */
    @Override
    public String content() {
        return content;
    }
}
