package nz.ac.canterbury.seng302.homehelper.controller.chat;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.config.AppConfig;
import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatChannel;
import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatMessage;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.user.User;
import nz.ac.canterbury.seng302.homehelper.exceptions.chat.*;
import nz.ac.canterbury.seng302.homehelper.model.chat.ChatMentionDto;
import nz.ac.canterbury.seng302.homehelper.model.chat.IncomingMessage;
import nz.ac.canterbury.seng302.homehelper.model.chat.OutgoingMessage;
import nz.ac.canterbury.seng302.homehelper.model.chat.fragment.ChatMessageFragment;
import nz.ac.canterbury.seng302.homehelper.model.chat.fragment.ChatMessageFragmentText;
import nz.ac.canterbury.seng302.homehelper.service.chat.ChatChannelService;
import nz.ac.canterbury.seng302.homehelper.service.chat.ChatMentionService;
import nz.ac.canterbury.seng302.homehelper.service.chat.ChatMessageService;
import nz.ac.canterbury.seng302.homehelper.service.renovation.RenoAiService;
import nz.ac.canterbury.seng302.homehelper.service.renovation.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.user.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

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
    private final ChatMentionService chatMentionService;
    private final ChatAiService chatAiService;
    private final RenovationService renovationService;
    private final RenoAiService renoAiService;

    /**
     * Constructs a new ChatController.
     *
     * @param appConfig          The application config.
     * @param messagingTemplate  The messaging template.
     * @param userService        The user service.
     * @param chatMessageService The chat message service.
     * @param chatChannelService The chat channel service.
     * @param chatMentionService The chat mention service.
     * @param renovationService  The renovation service.
     */
    @Autowired
    public ChatController(AppConfig appConfig, SimpMessagingTemplate messagingTemplate, UserService userService, ChatMessageService chatMessageService, ChatChannelService chatChannelService, ChatMentionService chatMentionService, ChatAiService chatAiService, RenovationService renovationService, RenoAiService renoAiService) {
        this.appConfig = appConfig;
        this.messagingTemplate = messagingTemplate;
        this.userService = userService;
        this.chatMessageService = chatMessageService;
        this.chatChannelService = chatChannelService;
        this.chatMentionService = chatMentionService;
        this.chatAiService = chatAiService;
        this.renovationService = renovationService;
        this.renoAiService = renoAiService;
    }


    /**
     * Handles incoming chat messages sent over WebSocket.
     * Messages are expected to be sent to the /app/chat STOMP endpoint.
     * They are then forwarded to the topic /topic/renovation/{renovationId}/channel/{channelId}, where clients can subscribe.
     *
     * @param message        The incoming chat message sent by a client.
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
            List<ChatMentionDto> mentions = message.mentions();
            ChatMessage savedMessage = chatMessageService.saveMessage(message.channelId(), user.getId(), message.content(), mentions);
            List<ChatMessageFragment> fragments = chatMentionService.extractFragmentsFromMessage(savedMessage);
            OutgoingMessage outgoingMessage = new OutgoingMessage(savedMessage, fragments);
            String destination = "/topic/renovation/" + message.renovationId() + "/channel/" + message.channelId();
            messagingTemplate.convertAndSend(destination, outgoingMessage);

            // todo - check if the reno ai user was mentioned using proper mentions
            if (message.content().toLowerCase().contains("@renoai")) {
                ChatChannel channel = savedMessage.getChannel();
                Renovation renovation = channel.getRenovation();
                String response = chatAiService.chat(message.content(), renovation, channel);

                User aiUser = renoAiService.getAiUser();
                ChatMessage savedAiMessage = chatMessageService.saveMessage(message.channelId(), aiUser.getId(), response, List.of());
                OutgoingMessage aiOutgoingMessage = new OutgoingMessage(
                        savedAiMessage,
                        List.of(new ChatMessageFragmentText(response))
                );
                messagingTemplate.convertAndSend(destination, aiOutgoingMessage);
            }
        } catch (ChatMessageException | ChatChannelUnauthorisedException | ChatChannelNotFoundException e) {
            logger.warn("Failed to send chat message", e);
        }
    }

    /**
     * POST endpoint to create a new chat channel.
     *
     * @param id          Renovation ID
     * @param channelName New channel name
     * @param request     HttpServletRequest
     * @return New channel page
     */
    @PostMapping("renovation/{id}/chat/new")
    public String createChannel(@PathVariable(name = "id") long id,
                                @RequestParam(required = false) String channelName,
                                HttpServletRequest request) {
        Renovation renovation = renovationService.getRenovation(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatusCode.valueOf(404),
                        "Renovation with the provided ID was not found"));
        try {
            ChatChannel newChannel = chatChannelService.createChannel(renovation, channelName);
            return "redirect:/renovation/" + id + "/chat/" + newChannel.getId();
        } catch (ChatChannelDetailsException e) {
            logger.info(e.getMessage());
            return "redirect:" + request.getHeader("Referer");
        }
    }


    /**
     * POST endpoint to create a new chat channel.
     *
     * @param renovationId Renovation ID
     * @param channelId    Channel Id
     * @param userIds      Ids' of users to be invited
     * @return Chat page
     */
    @PostMapping("renovation/{renovationId}/chat/{channelId}/add")
    public String addMembersToChannel(@PathVariable(name = "renovationId") long renovationId,
                                      @PathVariable(name = "channelId") long channelId,
                                      @RequestParam(required = false) List<Long> userIds) {
        logger.info(userIds.toString());
        Renovation renovation = renovationService.getRenovation(renovationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatusCode.valueOf(404),
                        "Renovation with the provided ID was not found"));
        try {
            for (Long userId : userIds) {
                if (!renovation.isMember(userService.findUserById(userId))) {
                    // User is not a member of renovation so don't add them to channels
                    // But a normal user should never be able to do this anyway
                    return "redirect:/notFound";
                } else {
                    // Add user to channel
                    chatChannelService.addMemberToChatChannel(channelId, userId);
                }
            }
        } catch (ChatUserAlreadyMemberException e) {
            // User is already a member of this channel
            // A normal user should never be able to reach this
            logger.info(e.getMessage());
        }

        return "redirect:/renovation/" + renovationId + "/chat/" + channelId;
    }

}
