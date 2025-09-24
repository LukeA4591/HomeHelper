package nz.ac.canterbury.seng302.homehelper.model.chat.ai;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Represents a structured task creation response from the AI.
 * <pre>
 * {
 *     "type": "REQUIRE_CHAT_CONTEXT",
 *     "name": "Task Name",
 *     "description": "Task Descriptions",
 *     "date": "21/06/2025",
 *     "rooms": [
 *          "Kitchen"
 *     ]
 * }
 * </pre>
 */
public class AiResponseTaskCreation implements AiResponse {

    private final String name;
    private final String description;
    private final String date;
    private final List<String> rooms;
    private final String content;

    @JsonCreator
    public AiResponseTaskCreation(
            @JsonProperty("content") String content,
            @JsonProperty("name") String name,
            @JsonProperty("description") String description,
            @JsonProperty("date") String date,
            @JsonProperty("rooms") List<String> rooms
    ) {
        this.name = name;
        this.description = description;
        this.date = date;
        this.rooms = rooms;
        this.content = content;
    }

    @Override
    public AiResponseType getType() {
        return AiResponseType.TASK_CREATION;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getDate() {
        return date;
    }

    public List<String> getRooms() {
        return rooms;
    }

    public String getContent() { return content; }
}
