package nz.ac.canterbury.seng302.homehelper.controller.chat;

import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatChannel;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.Renovation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Service class responsible for handling AI-driven renovation chats using a ChatClient.
 */
@Service
public class ChatAiService {

    private final Logger logger = LoggerFactory.getLogger(getClass());
    private final ChatClient chatClient;

    /**
     * The system prompt template to be sent upon every message to the AI.
     */
    private final SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate("""
            You are a renovation assistant AI named RenoAI. You are sent a chat upon the message containing @RenoAI.
            Your job is to help the user with renovation-related tasks.
            
            Current renovation context:
            {renovationContext}
            """
    );

    @Autowired
    public ChatAiService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    /**
     * Handles a chat interaction with the AI. This method constructs the prompt containing the system context and the
     * user message, then sends it to the AI model. Chat history is tracked using the ChatChannel's ID.
     *
     * @param message the user's input message.
     * @param renovation the renovation to be included in the system prompt.
     * @param channel the chat channel representing the chat channel.
     * @return the AI's response text.
     */
    public String chat(String message, Renovation renovation, ChatChannel channel) {
        Message systemMessage = systemPromptTemplate.createMessage(Map.of("renovationContext", renovation.toString()));
        Message userMessage = new UserMessage(message);
        Prompt prompt = new Prompt(List.of(systemMessage, userMessage));
        long advisorId = channel.getId();

        logger.debug("Messages sent to AI with advisor ID: {}", advisorId);
        prompt.getInstructions().forEach(m -> {
            logger.debug(" - [{}] {}", m.getMessageType(), m.getText());
        });


        String response = chatClient
                .prompt(prompt)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, advisorId))
                .call()
                .content();
        logger.debug("Response from AI: {}", response);
        return response;
    }
}
