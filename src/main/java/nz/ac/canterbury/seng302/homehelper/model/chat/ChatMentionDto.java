package nz.ac.canterbury.seng302.homehelper.model.chat;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public record ChatMentionDto(
        @JsonProperty("userId") long userId,
        @JsonProperty("startPosition") int startPosition,
        @JsonProperty("endPosition") int endPosition
) {

    @JsonCreator
    public ChatMentionDto {
    }
}
