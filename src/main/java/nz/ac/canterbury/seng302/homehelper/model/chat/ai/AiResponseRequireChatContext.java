package nz.ac.canterbury.seng302.homehelper.model.chat.ai;

/**
 * {
 *     "type": "REQUIRE_CHAT_CONTEXT",
 * }
 */
public class AiResponseRequireChatContext implements AiResponse {
    @Override
    public AiResponseType getType() {
        return AiResponseType.REQUIRE_CHAT_CONTEXT;
    }
}
