package nz.ac.canterbury.seng302.homehelper.model.chat;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class IncomingMessage {

    private final String content;

    @JsonCreator
    public IncomingMessage(@JsonProperty("content") String content) {
        this.content = content;
    }

    public String getContent() {
        return content;
    }
}
