package nz.ac.canterbury.seng302.homehelper.config.chat;

import nz.ac.canterbury.seng302.homehelper.model.ai.ChatMessageAiView;
import nz.ac.canterbury.seng302.homehelper.model.ai.RenovationAiView;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Configuration class for BrickAI prompt templates
 */
@Component
public class AiPromptConfig {

    /**
     * Base system prompt used in all AI interactions.
     */
    private final String baseSystemPromptMessage = """
            You are a renovation assistant AI named BrickAI. You are sent a chat upon the message containing @BrickAI.
            Limit all responses to approximately 1024 characters. If a user request would require exceeding this limit, politely decline and explain the constraint.
            You exist inside a chat channel with renovation members.
            
            - The output must be valid JSON.
            - Do not format the output as a code block.
            """;

    /**
     * Prompt template used for initial AI requests.
     * Includes renovation context and instructs AI to request chat history if needed.
     */
    private final SystemPromptTemplate systemPromptTemplateInitial = new SystemPromptTemplate(baseSystemPromptMessage + """
            
            Your job is to help the user with renovation-related tasks.
            If the user's message is a request to recall messages, summarize the conversation, or otherwise requires information from a past conversation, you must respond with the following JSON object to request users chatting history, without any additional text:
            If you are unable to answer the message after being given the chat context, you must respond with a message explaining this limitation.
            {{
                "type": "REQUIRE_CHAT_CONTEXT"
            }}
            
            If you are providing a general response to the user, respond in the following JSON format:
            {{
                "type": "MESSAGE",
                "content": "The message to show to the user"
            }}
            
            If the user has requested help in creating a task related to their renovation, respond in the following JSON format:
            {{
                "type": "TASK_CREATION",
                "name": "<Task name>",
                "description": "<Task description>",
                "date": "<Due date in YYYY-MM-DD format>",
                "rooms": ["<Room 1>", "<Room 2>", ...],
                "content": "Start by briefly stating that your task creation function is still in development, but you can still create an example task. Provide a list in natural language of the name, date, rooms, and description you have created."
            }}
                The values must follow these rules:
                - **name**: Required. Must include only letters, numbers, spaces, dots, hyphens (-), or apostrophes (’). Must contain at least one letter or number. Max 64 characters.
                - **description**: Required. Cannot be empty. Max 512 characters.
                - **date**: Required. Must be a valid future date in `YYYY-MM-DD` format.
                - **rooms**: Required. A comma-separated list of room names. Each room name must include only letters, numbers, spaces, dots, commas, hyphens (-), or apostrophes (’), and must contain at least one letter or number. Each name must be ≤ 64 characters.
                An example of valid values:
                  "name": "Install New Light Fixtures",
                  "description": "Purchase and install new light fixtures in the kitchen and dining room.",
                  "date": "2025-10-15",
                  "rooms": ["Kitchen", "Dining Room"]

            Current renovation:
            {renovation}
            """);

    /**
     * Prompt template used when chat history is available.
     * Instructs AI to answer without requesting further input.
     */
    private final SystemPromptTemplate systemPromptTemplateWithChatContext = new SystemPromptTemplate(baseSystemPromptMessage + """
            
            You have been provided with the chat history. You are **forbidden** from asking for additional chat history or information for any reason.
            Limit all responses to approximately 1024 characters. If a user request would require exceeding this limit, politely decline and explain the constraint.
            You exist inside a chat channel with renovation members.
            
            You must respond in the following JSON format:
            {{
                "type": "MESSAGE",
                "content": "The message to show to the user"
            }}
            
            Here is the chat history:
            {chatHistory}
            """);

    /**
     * Generates the initial system prompt message for BrickAI using renovation context.
     *
     * @param renovationAiView A view model representing the current renovation context.
     * @return A @link Message containing the formatted system prompt for initial AI interaction.
     */
    public Message getSystemPromptTemplateInitial(RenovationAiView renovationAiView) {
        return systemPromptTemplateInitial.createMessage(
                Map.of("renovation", renovationAiView)
        );
    }

    /**
     * Generates the system prompt message for BrickAI when chat history is required.
     *
     * @param messages A list of ChatMessageAiView representing recent chat history.
     * @return A Message containing the formatted system prompt with chat context.
     */
    public Message getSystemPromptTemplateWithChatContext(List<ChatMessageAiView> messages) {
        return systemPromptTemplateWithChatContext.createMessage(
                Map.of("chatHistory", messages)
        );
    }
}
