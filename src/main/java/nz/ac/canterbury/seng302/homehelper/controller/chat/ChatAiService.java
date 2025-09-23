package nz.ac.canterbury.seng302.homehelper.controller.chat;

import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatChannel;
import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatMessage;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.user.User;
import nz.ac.canterbury.seng302.homehelper.model.ai.ChatMessageAiView;
import nz.ac.canterbury.seng302.homehelper.model.ai.RenovationAiView;
import nz.ac.canterbury.seng302.homehelper.model.chat.OutgoingMessage;
import nz.ac.canterbury.seng302.homehelper.model.chat.ai.AiResponse;
import nz.ac.canterbury.seng302.homehelper.model.chat.ai.AiResponseMessage;
import nz.ac.canterbury.seng302.homehelper.model.chat.ai.AiResponseType;
import nz.ac.canterbury.seng302.homehelper.model.chat.fragment.ChatMessageFragmentText;
import nz.ac.canterbury.seng302.homehelper.service.chat.ChatMessageService;
import nz.ac.canterbury.seng302.homehelper.service.renovation.BrickAiService;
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

    private static final String RESPONSE_FAILURE_MESSAGE = "Sorry, I can't help right now. Try again later.";
    private static final String NO_INFO_FOUND_MESSAGE = "I am sorry, I couldn't find that information.";
    private static final String CHAT_CONTEXT_FOLLOWUP = "Now that you have the chat history, please try to answer the original question. If you still can't, say you couldn't find the information.";

    private final Logger logger = LoggerFactory.getLogger(getClass());
    private final ChatClient chatClient;
    private final BrickAiService brickAiService;
    private final ChatMessageService chatMessageService;

    /**
     * Base system prompt used in all AI interactions.
     */
    private final String baseSystemPromptMessage = """
            You are a renovation assistant AI named BrickAI. You are sent a chat upon the message containing @BrickAI.
            Your job is to help the user with renovation-related tasks.
            Limit all responses to approximately 1024 characters. If a user request would require exceeding this limit, politely decline and explain the constraint.
            You exist inside a chat channel.
            
            - The output must be valid JSON.
            - Do not format the output as a code block.
            """;

    /**
     * Prompt template used for initial AI requests.
     * Includes renovation context and instructs AI to request chat history if needed.
     */
    private final SystemPromptTemplate systemPromptTemplateInitial = new SystemPromptTemplate(baseSystemPromptMessage + """
            
            If the user's message is a request to recall messages, summarize the conversation, or otherwise requires information from a past conversation, you must respond with the following JSON object to request users chatting history, without any additional text:
            {{
                "type": "REQUIRE_CHAT_CONTEXT"
            }}
            
            If you are providing a general response to the user, respond in the following JSON format:
            {{
                "type": "MESSAGE",
                "content": "The message to show to the user"
            }}
            
            Current renovation:
            {renovation}
            """
    );

    /**
     * Prompt template used when chat history is available.
     * Instructs AI to answer without requesting further input.
     */
    private final SystemPromptTemplate systemPromptTemplateWithChatContext = new SystemPromptTemplate(baseSystemPromptMessage + """
            
            You are not allowed to ask for additional information from the user for any reason.
            If you are unable to answer the message with the provided context, notify the user NOW that you could not find any information related to their question.
            
            You must respond in the following JSON format:
            {{
                "type": "MESSAGE", // do not change the type
                "content": "The message to show to the user" // put in the users message here in the content
            }}
            
            Here is the chat context:
            {chatHistory}
            """);

    @Autowired
    public ChatAiService(ChatClient chatClient, BrickAiService brickAiService, ChatMessageService chatMessageService) {
        this.chatClient = chatClient;
        this.brickAiService = brickAiService;
        this.chatMessageService = chatMessageService;
    }

    /**
     * Asynchronously handles a user message directed at BrickAI.
     * If the message mentions BrickAI, it sends the message to the AI and stores the response.
     *
     * @param userMessage The incoming user message.
     * @return A CompletableFuture containing the AI's outgoing message, or empty if not directed at AI.
     */
    @Async
    public CompletableFuture<Optional<OutgoingMessage>> handleAiResponse(ChatMessage userMessage) {
        boolean isMessageForAi = userMessage.getMentions()
                .stream()
                .anyMatch(mention -> brickAiService.isAiUser(mention.getMentionedUser()));
        if (!isMessageForAi) {
            return CompletableFuture.completedFuture(Optional.empty());
        }

        ChatChannel channel = userMessage.getChannel();
        String response = processAiRequest(userMessage);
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
                List.of(new ChatMessageFragmentText(response)),
                true
        )));
    }

    /**
     * Processes the AI request and handles exceptions gracefully.
     *
     * @param userMessage The incoming user message.
     * @return The AI-generated response content.
     */
    private String processAiRequest(ChatMessage userMessage) {
        try {
            return handleInitialAiRequest(userMessage);
        } catch (Exception e) {
            logger.error("Error while processing AI response", e);
            return RESPONSE_FAILURE_MESSAGE;
        }
    }

    /**
     * Sends a prompt to the AI with the given content and context.
     *
     * @param content              The user's message content.
     * @param systemPromptTemplate The system prompt template to use.
     * @param model                The model context.
     * @param channel              The chat channel.
     * @return The AI's structured response.
     */
    private AiResponse sendAiRequest(
            String content,
            SystemPromptTemplate systemPromptTemplate,
            Map<String, Object> model,
            ChatChannel channel
    ) {
        Renovation renovation = channel.getRenovation();
        RenovationAiView renovationAiView = new RenovationAiView(renovation);
        model.put("renovation", renovationAiView);

        Message systemMessage = systemPromptTemplate.createMessage(model);
        Message userMessage = new UserMessage(content);
        Prompt prompt = new Prompt(List.of(systemMessage, userMessage));

        logger.debug("Messages sent to AI:");
        prompt.getInstructions().forEach(m -> {
            logger.debug(" - [{}] {}", m.getMessageType(), m.getText());
        });

        return chatClient
                .prompt(prompt)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, channel.getId()))
                .call()
                .entity(AiResponse.class);
    }

    /**
     * Handles the initial AI request and determines whether chat history is needed.
     *
     * @param userMessage The incoming user message.
     * @return The AI's response content.
     */
    private String handleInitialAiRequest(ChatMessage userMessage) {
        ChatChannel channel = userMessage.getChannel();
        RenovationAiView renovationAiView = new RenovationAiView(channel.getRenovation());

        AiResponse response = sendAiRequest(
                userMessage.getContent(),
                systemPromptTemplateInitial,
                Map.of("renovation", renovationAiView),
                channel
        );

        return switch (response.getType()) {
            case AiResponseType.MESSAGE -> ((AiResponseMessage) response).getContent();
            case AiResponseType.REQUIRE_CHAT_CONTEXT -> handleChatContextRequest(channel);
            default -> NO_INFO_FOUND_MESSAGE;
        };
    }

    /**
     * Handles AI requests that require chat history context.
     * Retrieves recent messages and sends them to the AI for follow-up.
     *
     * @param channel The chat channel.
     * @return The AI's response based on chat history, or fallback message.
     */
    private String handleChatContextRequest(ChatChannel channel) {
        logger.info("Processing chat context request for channel: {}", channel.getId());

        try {
            List<ChatMessageAiView> messages = chatMessageService.getLatestMessagesExcludingUser(channel.getId(), brickAiService.getAiUser(), 20)
                    .stream()
                    .map(ChatMessageAiView::new)
                    .toList();
            AiResponse contextResponse = sendAiRequest(
                    CHAT_CONTEXT_FOLLOWUP,
                    systemPromptTemplateWithChatContext,
                    Map.of("chatHistory", messages),
                    channel
            );

            return contextResponse.getType() == AiResponseType.MESSAGE
                    ? ((AiResponseMessage) contextResponse).getContent()
                    : NO_INFO_FOUND_MESSAGE;
        } catch (Exception e) {
            logger.error("Error processing chat context request", e);
            return NO_INFO_FOUND_MESSAGE;
        }
    }
}
