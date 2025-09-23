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

import java.util.HashMap;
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

    private final String systemPromptMessage = """
            You are a renovation assistant AI named BrickAI. You are sent a chat upon the message containing @BrickAI.
            Your job is to help the user with renovation-related tasks.
            Limit all responses to approximately 1024 characters. If a user request would require exceeding this limit, politely decline and explain the constraint.
            You exist inside a chat channel.
            
            - The output must be valid JSON.
            - Do not format the output as a code block.
            """;

    private final SystemPromptTemplate systemPromptTemplateWithChatContext = new SystemPromptTemplate(systemPromptMessage + """
            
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

    /**
     * The system prompt template to be sent upon every message to the AI.
     */
    private final SystemPromptTemplate systemPromptTemplateInitial = new SystemPromptTemplate(systemPromptMessage + """
            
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

    @Autowired
    public ChatAiService(ChatClient chatClient, BrickAiService brickAiService, ChatMessageService chatMessageService) {
        this.chatClient = chatClient;
        this.brickAiService = brickAiService;
        this.chatMessageService = chatMessageService;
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
        boolean containsAiMention = userMessage.getMentions()
                .stream()
                .anyMatch(mention -> brickAiService.isAiUser(mention.getMentionedUser()));
        if (!containsAiMention) {
            logger.debug("Received message does not mention @BrickAI");
            return CompletableFuture.completedFuture(Optional.empty());
        }
        logger.debug("Received message mentions @BrickAI, handling AI request");

        ChatChannel channel = userMessage.getChannel();
        String responseContent = RESPONSE_FAILURE_MESSAGE;
        try {
            AiResponse response = sendAiRequestAndParse(
                    userMessage.getContent(),
                    systemPromptTemplateInitial,
                    new HashMap<>(),
                    channel
            );

            switch (response.getType()) {
                case AiResponseType.MESSAGE: {
                    responseContent = ((AiResponseMessage) response).getContent();
                    break;
                }
                case AiResponseType.REQUIRE_CHAT_CONTEXT: {
                    logger.info(String.valueOf(systemPromptTemplateWithChatContext));
                    response = sendAiRequestAndParse(
                            "Now that you have the chat history, please try to answer the original question. If you still can't, say you couldn't find the information.",
                            systemPromptTemplateWithChatContext,
                            new HashMap<>(Map.of("chatHistory", getLatestChannelMessages(channel))),
                            channel
                    );

                    if (response.getType() == AiResponseType.MESSAGE) {
                        responseContent = ((AiResponseMessage) response).getContent();
                    } else {
                        responseContent = "I am sorry, I couldn't find that information.";
                    }
                    break;
                }
            }
        } catch (Exception e) {
            logger.error("Error while processing AI response", e);
        }

        User aiUser = brickAiService.getAiUser();
        ChatMessage savedAiMessage = chatMessageService.saveMessage(
                channel.getId(),
                aiUser.getId(),
                responseContent,
                List.of()
        );

        // AI response will never contain mentions, so just return the whole response as a single text fragment
        return CompletableFuture.completedFuture(Optional.of(new OutgoingMessage(
                savedAiMessage,
                List.of(new ChatMessageFragmentText(responseContent)),
                true
        )));
    }

    private AiResponse sendAiRequestAndParse(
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

    public List<ChatMessageAiView> getLatestChannelMessages(ChatChannel channel) {
        return chatMessageService.getLatestMessagesExcludingUser(channel.getId(), brickAiService.getAiUser(), 20)
                .stream()
                .map(ChatMessageAiView::new)
                .toList();
    }
}
