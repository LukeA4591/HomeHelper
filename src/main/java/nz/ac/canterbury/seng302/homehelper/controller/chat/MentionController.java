package nz.ac.canterbury.seng302.homehelper.controller.chat;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatChannel;
import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatMention;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.user.User;
import nz.ac.canterbury.seng302.homehelper.exceptions.auth.UnauthenticatedException;
import nz.ac.canterbury.seng302.homehelper.model.chat.OutgoingMention;
import nz.ac.canterbury.seng302.homehelper.service.chat.ChatMentionService;
import nz.ac.canterbury.seng302.homehelper.service.renovation.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.user.UserService;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
public class MentionController {

    private final Logger logger = LoggerFactory.getLogger(getClass());
    private final RenovationService renovationService;
    private final ChatMentionService chatMentionService;
    private final UserService userService;

    public MentionController(ChatMentionService chatMentionService,  UserService userService, RenovationService renovationService) {
        this.chatMentionService = chatMentionService;
        this.userService = userService;
        this.renovationService = renovationService;
    }

    @GetMapping("/getMentions")
    public ResponseEntity<List<OutgoingMention>> getMentions(HttpServletRequest request ) {
        Optional<User> optionalUser = UserUtil.getOptionalUserFromHttpServletRequest(userService, request);
        if (optionalUser.isEmpty()) {
            throw new UnauthenticatedException();
        }
        User user = optionalUser.get();
        List<ChatMention> mentions = chatMentionService.getUnseenMentions(user.getId());
        List<OutgoingMention> outgoingMentions = mentions.stream().map(mention -> {
            Renovation renovation = mention.getChatMessage().getChannel().getRenovation();
            ChatChannel channel = mention.getChatMessage().getChannel();
            User sender = mention.getChatMessage().getSender();
            return chatMentionService.createOutgoingMention(renovation.getId(), channel.getId(), sender, mention.getMessage().getContent(), mention.getMessage().getTimestamp());
            }).toList();
        return new ResponseEntity<>(outgoingMentions, HttpStatus.OK);
    }

    @PostMapping("/mark-seen/{channelId}")
    public ResponseEntity<HttpStatus> markSeen(@PathVariable Long channelId,
                                      HttpServletRequest request) {
        Optional<User> optionalUser = UserUtil.getOptionalUserFromHttpServletRequest(userService, request);
        if (optionalUser.isEmpty()) {
            throw new UnauthenticatedException();
        }
        User user = optionalUser.get();
        logger.info("Marking seen mentions for {}, user {}", channelId, user.getId());

        try {
            chatMentionService.markMentionsAsSeen(user.getId(), channelId);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error while marking seen mentions for {}", channelId, e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
