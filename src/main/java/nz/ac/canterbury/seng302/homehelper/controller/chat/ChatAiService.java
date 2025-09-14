package nz.ac.canterbury.seng302.homehelper.controller.chat;

import nz.ac.canterbury.seng302.homehelper.entity.renovation.Renovation;
import org.springframework.ai.chat.client.ChatClient;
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

    public String chat(String message, Renovation renovation) {
        Message systemMessage = systemPromptTemplate.createMessage(Map.of("renovationContext", renovation.toString()));
        Message userMessage = new UserMessage(message);
        Prompt prompt = new Prompt(List.of(systemMessage, userMessage));
        String response = chatClient.prompt(prompt).call().content();
        System.out.println("Response: " + response);
        return response;
    }
}
