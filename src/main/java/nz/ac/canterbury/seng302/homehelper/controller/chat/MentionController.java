package nz.ac.canterbury.seng302.homehelper.controller.chat;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatMention;
import nz.ac.canterbury.seng302.homehelper.entity.user.User;
import nz.ac.canterbury.seng302.homehelper.exceptions.auth.UnauthenticatedException;
import nz.ac.canterbury.seng302.homehelper.service.chat.ChatMentionService;
import nz.ac.canterbury.seng302.homehelper.service.user.UserService;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

@RestController
public class MentionController {

    private final ChatMentionService chatMentionService;
    private final UserService userService;

    public MentionController(ChatMentionService chatMentionService,  UserService userService) {
        this.chatMentionService = chatMentionService;
        this.userService = userService;
    }

    @GetMapping("/getMentions")
    public String getMentions( HttpServletRequest request ) {
        Optional<User> optionalUser = UserUtil.getOptionalUserFromHttpServletRequest(userService, request);
        if (optionalUser.isEmpty()) {
            throw new UnauthenticatedException();
        }
        User user = optionalUser.get();
        List<ChatMention> mentions = chatMentionService.getUnseenMentions(user.getId());
        System.out.println(mentions);
        return mentions.toString();
    }
}
