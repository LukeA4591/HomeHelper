package nz.ac.canterbury.seng302.homehelper.controller.chat;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatChannel;
import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatMessage;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.user.User;
import nz.ac.canterbury.seng302.homehelper.model.ai.RenovationAiView;
import nz.ac.canterbury.seng302.homehelper.model.chat.OutgoingMessage;
import nz.ac.canterbury.seng302.homehelper.model.chat.fragment.ChatMessageFragmentText;
import nz.ac.canterbury.seng302.homehelper.service.chat.ChatMessageService;
import nz.ac.canterbury.seng302.homehelper.service.renovation.BrickAiService;
import nz.ac.canterbury.seng302.homehelper.service.renovation.RenovationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Service class responsible for handling AI-driven renovation chats using a ChatClient.
 */
@Service
public class ChatAiService {

    public static final String RESPONSE_FAILURE_MESSAGE = "Sorry, I can't help right now. Try again later.";

    private final Logger logger = LoggerFactory.getLogger(getClass());
    private final ChatClient chatClient;
    private final BrickAiService brickAiService;
    private final ChatMessageService chatMessageService;
    private final RenovationService renovationService;

    /**
     * The system prompt template to be sent upon every message to the AI.
     */
    private final SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate("""
            You are a renovation assistant AI named BrickAI. You are sent a chat upon the message containing @BrickAI.
            Your job is to help the user with renovation-related tasks.
            Limit all responses to approximately 1024 characters. If a user request would require
            exceeding this limit, politely decline and explain the constraint.
            
            Current renovation:
            {renovation}
            """
    );

    @Autowired
    public ChatAiService(ChatClient chatClient, BrickAiService brickAiService, ChatMessageService chatMessageService, RenovationService renovationService) {
        this.chatClient = chatClient;
        this.brickAiService = brickAiService;
        this.chatMessageService = chatMessageService;
        this.renovationService = renovationService;
    }

    /**
     * Asynchronously handles a user message directed at BrickAI.
     * The method returns a CompletableFuture which does not block the thread that is currently processing the request.
     * If the message contains "@BrickAI", it sends the message to the AI, then saves the response.
     *
     * @param userMessage the incoming user message.
     * @return a CompletableFuture containing the AI's outgoing message, or empty if not directed at AI.
     */
    @Async
    public CompletableFuture<Optional<OutgoingMessage>> handleAiResponse(ChatMessage userMessage) {
        // todo - check if the reno ai was mentioned using userMessage.getMentions() when this is implemented
        String content = userMessage.getContent();
        if (!content.toLowerCase().contains("@brickai")) {
            logger.debug("Received message does not contain @BrickAI");
            return CompletableFuture.completedFuture(Optional.empty());
        }

        logger.debug("Received message contains @BrickAI, handling AI request");
        ChatChannel channel = userMessage.getChannel();
        String response = chat(content, channel);
        User aiUser = brickAiService.getAiUser();
        ChatMessage savedAiMessage = chatMessageService.saveMessage(
                channel.getId(),
                aiUser.getId(),
                response,
                List.of()
        );

        // AI response will never contain mentions, so just return the whole response as a single text fragment
        return CompletableFuture.completedFuture(Optional.of(new OutgoingMessage(
                savedAiMessage,
                List.of(new ChatMessageFragmentText(response))
        )));
    }

    /**
     * Handles a chat interaction with the AI. This method constructs the prompt containing the system context and the
     * user message, then sends it to the AI model. Chat history is tracked using the ChatChannel's ID.
     *
     * @param message the user's input message.
     * @param channel the chat channel representing the chat channel.
     * @return the AI's response text.
     */
    public String chat(String message, ChatChannel channel) {
        Renovation renovation = channel.getRenovation();
        RenovationAiView renovationAiView = new RenovationAiView(renovation);
        Message systemMessage = systemPromptTemplate.createMessage(Map.of("renovation", renovationAiView));
        Message userMessage = new UserMessage(message);
        Prompt prompt = new Prompt(List.of(systemMessage, userMessage));
        long advisorId = channel.getId();

        logger.debug("Messages sent to AI with advisor ID: {}", advisorId);
        prompt.getInstructions().forEach(m -> {
            logger.debug(" - [{}] {}", m.getMessageType(), m.getText());
        });

        try {
            String response = chatClient
                    .prompt(prompt)
                    .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, advisorId))
                    .call()
                    .content();
            logger.debug("Response from AI: {}", response);
            return response;
        } catch (Exception e) {
            logger.error("Failed to get response from AI", e);
            return RESPONSE_FAILURE_MESSAGE;
        }
    }
}
