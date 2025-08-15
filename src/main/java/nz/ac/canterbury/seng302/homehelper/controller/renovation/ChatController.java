package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.component.AppConfig;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatChannel;
import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatMessage;
import nz.ac.canterbury.seng302.homehelper.exceptions.chat.ChatChannelNotFoundException;
import nz.ac.canterbury.seng302.homehelper.exceptions.chat.ChatChannelUnauthorisedException;
import nz.ac.canterbury.seng302.homehelper.exceptions.chat.ChatMessageException;
import nz.ac.canterbury.seng302.homehelper.model.ChatUserDetails;
import nz.ac.canterbury.seng302.homehelper.model.chat.IncomingMessage;
import nz.ac.canterbury.seng302.homehelper.model.chat.OutgoingMessage;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.chat.ChatChannelService;
import nz.ac.canterbury.seng302.homehelper.service.chat.ChatMessageService;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;
import java.util.Map;

/**
 * Controller for handling chat-related interactions and incoming WebSocket messages via STOMP.
 */
@Controller
public class ChatController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final AppConfig appConfig;
    private final SimpMessagingTemplate messagingTemplate;
    private final UserService userService;
    private final ChatMessageService chatMessageService;
    private final ChatChannelService chatChannelService;
    private final RenovationService renovationService;

    /**
     * Constructs a new ChatController.
     *
     * @param appConfig           The application config.
     * @param messagingTemplate   The messaging template.
     * @param userService         The user service.
     * @param chatMessageService  The chat message service.
     * @param chatChannelService  The chat channel service.
     * @param renovationService   The renovation service.
     */
    @Autowired
    public ChatController(AppConfig appConfig, SimpMessagingTemplate messagingTemplate, UserService userService, ChatMessageService chatMessageService, ChatChannelService chatChannelService, RenovationService renovationService) {
        this.appConfig = appConfig;
        this.messagingTemplate = messagingTemplate;
        this.userService = userService;
        this.chatMessageService = chatMessageService;
        this.chatChannelService = chatChannelService;
        this.renovationService = renovationService;
    }

//    /**
//     * Handles HTTP GET requests for the renovation chat page.
//     *
//     * @param renovationId The ID of the renovation for which the chat page is requested.
//     * @param channelId The ID of the channel wanted to access.
//     * @param model        The model used to pass attributes to the view.
//     * @param request The Http request.
//     * @return The path to the Thymeleaf chat page template.
//     */
//    @GetMapping("/renovation/{renovationId}/chat/{channelId}")
//    public String getChat(
//            @PathVariable long renovationId,
//            @PathVariable long channelId,
//            Model model,
//            HttpServletRequest request
//    ) throws NoResourceFoundException {
//        logger.info("GET /renovation/{}/chat", renovationId);
//
//        User user = UserUtil.getUserFromHttpServletRequest(userService, request);
//        ChatChannel channel = chatChannelService.findById(channelId)
//                .orElseThrow(() -> new NoResourceFoundException(HttpMethod.GET, "Channel not found"));
//        Renovation renovation = renovationService.findRenovation(renovationId)
//                .orElseThrow(() -> new NoResourceFoundException(HttpMethod.GET, "Renovation not found"));
//        if (channel.getRenovation() != renovation || !channel.getMembers().contains(user)) {
//            throw new NoResourceFoundException(HttpMethod.GET, "Channel not found");
//        }
//
//        model.addAttribute("webSocketUrl", appConfig.getWebSocketUrl());
//        model.addAttribute("baseUrl", appConfig.getFullBaseUrl());
//        model.addAttribute("userId", user.getId());
//        model.addAttribute("renovationId",renovationId);
//        model.addAttribute("channel", channel);
//        model.addAttribute("contentType", "chat");
//        return "renovation/layout";
//    }

    /**
     * Handles incoming chat messages sent over WebSocket.
     * Messages are expected to be sent to the /app/chat STOMP endpoint.
     * They are then forwarded to the topic /topic/renovation/{renovationId}/channel/{channelId}, where clients can subscribe.
     *
     * @param message The incoming chat message sent by a client.
     * @param headerAccessor the accessor to get the headers sent with a message
     */
    @MessageMapping("/chat")
    public void sendMessage(IncomingMessage message, SimpMessageHeaderAccessor headerAccessor) {
        logger.debug("Incoming message");
        Map<String, Object> sessionAttributes = headerAccessor.getSessionAttributes();
        if (sessionAttributes == null) {
            return;
        }
        Object userId = sessionAttributes.get("userId");
        if (userId == null) {
            return;
        }
        User user = userService.findUserById((long) userId);
        if (user == null) {
            return;
        }

        try {
            ChatMessage savedMessage = chatMessageService.saveMessage(message.channelId(), user.getId(), message.content());
            ChatUserDetails chatUser = new ChatUserDetails(user.getFname(), user.getLname(), user.getImage(), user.getId());
            OutgoingMessage outgoingMessage = new OutgoingMessage(message.content(), savedMessage.getTimestamp(), chatUser);
            messagingTemplate.convertAndSend("/topic/renovation/" + message.renovationId() + "/channel/" + message.channelId(), outgoingMessage);
        } catch (ChatMessageException | ChatChannelUnauthorisedException | ChatChannelNotFoundException e) {
            logger.warn("Failed to send chat message", e);
        }
    }
}
