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

@Service
public class ChatAiService {

    private final Logger logger = LoggerFactory.getLogger(getClass());
    private final ChatClient chatClient;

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

    public String chat(String message, Renovation renovation, ChatChannel channel) {
        Message systemMessage = systemPromptTemplate.createMessage(Map.of("renovationContext", renovation.toString()));
        Message userMessage = new UserMessage(message);
        Prompt prompt = new Prompt(List.of(systemMessage, userMessage));
        long advisorId = channel.getId();

        logger.info("Messages sent to AI with advisor ID: {}", advisorId);
        prompt.getInstructions().forEach(m -> {
            logger.info(" - [{}] {}", m.getMessageType(), m.getText());
        });


        String response = chatClient
                .prompt(prompt)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, advisorId))
                .call()
                .content();
        logger.info("Response from AI: {}", response);
        return response;
    }
}
