package nz.ac.canterbury.seng302.homehelper.model.chat;

public class IncomingMessage {

    private final String content;

    public IncomingMessage(String content) {
        this.content = content;
    }

    public String getContent() {
        return content;
    }
}
