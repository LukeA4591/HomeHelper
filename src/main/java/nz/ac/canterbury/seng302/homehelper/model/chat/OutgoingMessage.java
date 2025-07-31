package nz.ac.canterbury.seng302.homehelper.model.chat;

public class OutgoingMessage {

    private final String content;

    public OutgoingMessage(String content) {
        this.content = content;
    }

    public String getContent() {
        return content;
    }
}
