package nz.ac.canterbury.seng302.homehelper.model.chat.ai;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = AiResponseMessage.class, name = "MESSAGE"),
        @JsonSubTypes.Type(value = AiResponseRequireChatContext.class, name = "REQUIRE_CHAT_CONTEXT")
})
public interface AiResponse {

    @JsonIgnore
    AiResponseType getType();
}



