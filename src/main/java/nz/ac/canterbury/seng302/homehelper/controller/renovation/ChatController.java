package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import nz.ac.canterbury.seng302.homehelper.component.AppConfig;
import nz.ac.canterbury.seng302.homehelper.exceptions.chat.ChatMessageException;
import nz.ac.canterbury.seng302.homehelper.model.chat.IncomingMessage;
import nz.ac.canterbury.seng302.homehelper.model.chat.OutgoingMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Controller for handling chat-related interactions and incoming WebSocket messages via STOMP.
 */
@Controller
public class ChatController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final AppConfig appConfig;
    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Constructs a new ChatController.
     *
     * @param appConfig         The application configuration for retrieving environment-specific settings.
     * @param messagingTemplate The messaging template used to broadcast messages to clients.
     */
    @Autowired
    public ChatController(AppConfig appConfig, SimpMessagingTemplate messagingTemplate) {
        this.appConfig = appConfig;
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Handles HTTP GET requests for the renovation chat page.
     *
     * @param renovationId The ID of the renovation for which the chat page is requested.
     * @param model        The model used to pass attributes to the view.
     * @return The path to the Thymeleaf chat page template.
     */
    @GetMapping("/renovation/{renovationId}/chat")
    public String getChat(@PathVariable long renovationId, Model model) {
        logger.info("GET /renovation/{}/chat", renovationId);
        model.addAttribute("webSocketUrl", appConfig.getWebSocketUrl());
        return "pages/renovation/chatPage";
    }

    /**
     * Handles incoming chat messages sent over WebSocket.
     * Messages are expected to be sent to the /app/chat STOMP endpoint.
     * They are then forwarded to the topic /topic/renovation/{renovationId}/channel/{channelId}, where clients can subscribe.
     *
     * @param message The incoming chat message sent by a client.
     */
    @MessageMapping("/chat")
    public void sendMessage(IncomingMessage message) {
        try {
            logger.debug("Incoming message: {}", message);
            // todo send the chat to the correct channel ID
            OutgoingMessage outgoingMessage = new OutgoingMessage(message.content());
            messagingTemplate.convertAndSend("/topic/renovation/" + 1 + "/channel/" + 1, outgoingMessage);
        } catch (ChatMessageException e) {
            logger.error(e.getMessage());
        }

    }
}
