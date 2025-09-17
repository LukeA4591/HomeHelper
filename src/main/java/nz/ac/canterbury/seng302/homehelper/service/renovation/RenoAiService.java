package nz.ac.canterbury.seng302.homehelper.service.renovation;

import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatChannel;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.user.User;
import nz.ac.canterbury.seng302.homehelper.exceptions.chat.ChatChannelDetailsException;
import nz.ac.canterbury.seng302.homehelper.exceptions.chat.ChatUserAlreadyMemberException;
import nz.ac.canterbury.seng302.homehelper.repository.chat.ChatChannelRepository;
import nz.ac.canterbury.seng302.homehelper.repository.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RenoAiService {

    public static final String RENO_AI_USER_EMAIL = "renoai@renoaimail.com";
    private final UserRepository userRepository;
    private final ChatChannelRepository chatChannelRepository;

    @Autowired
    public RenoAiService(UserRepository userRepository, ChatChannelRepository chatChannelRepository) {
        this.userRepository = userRepository;
        this.chatChannelRepository = chatChannelRepository;
    }

    /**
     * Creates the AI user account. For use with DataInitializer and test scenarios only.
     */
    public void createAiUser() {
        User renoAi = new User("RenoAI", "", RENO_AI_USER_EMAIL, "", "");
        renoAi.setImage("images/RenoAI.png");
        userRepository.save(renoAi);
    }

    /**
     * Gets the AI user account.
     * @return      AI User object
     */
    public User getAiUser() {
        return userRepository.findByEmail(RENO_AI_USER_EMAIL)
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Ai user not found"));
    }

    /**
     * Checks if the given User is the AI User.
     * @param user      User object
     * @return          Boolean result
     */
    public boolean isAiUser(User user) {
        return user.getEmail().equals(RENO_AI_USER_EMAIL);
    }

    /**
     * Create a new private chat channel on the given renovation between the given user and BrickAI.
     * Does not perform channel name validation, so we can have multiple AI channels with the same name.
     * @param renovation        Renovation object
     * @param user              User object
     * @return                  New ChatChannel
     */
    public ChatChannel createAiChannel(Renovation renovation, User user) throws ChatChannelDetailsException {
        if (renovation.getMembers().stream().noneMatch(member -> member.getUser().equals(user))) {
            throw new ChatChannelDetailsException("User with ID " + user.getId() + " is not a member of renovation ID " + renovation.getId());
        }
        if (getAiChannel(renovation, user).isPresent()) {
            throw new ChatChannelDetailsException("User with ID " + user.getId() + " already has an AI chat channel for renovation ID " + renovation.getId());
        }
        ChatChannel chatChannel = new ChatChannel("brickAI", renovation);
        try {
            User renoAi = getAiUser();
            chatChannel.getMembers().add(renoAi);
        } catch (IllegalStateException ignored) {}
        chatChannel.getMembers().add(user);
        return chatChannelRepository.save(chatChannel);
    }

    /**
     * Finds the AI chat channel for the given user on the given renovation, if it exists.
     *
     * @param renovation    Renovation object
     * @param user          User object
     * @return              Optional<ChatChannel>
     */
    public Optional<ChatChannel> getAiChannel(Renovation renovation, User user) {
        return chatChannelRepository.findAiChannel(renovation, user);
    }
}

