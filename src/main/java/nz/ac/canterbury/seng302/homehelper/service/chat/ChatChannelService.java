package nz.ac.canterbury.seng302.homehelper.service.chat;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatChannel;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.repository.chat.ChatChannelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service responsible for managing renovation chat channels.
 */
@Service
public class ChatChannelService {

    private final ChatChannelRepository channelRepository;
    private final UserRepository userRepository;

    /**
     * Constructs the ChatChannelService with the required repositories for managing channels.
     *
     * @param channelRepository Repository for chat channels
     * @param userRepository    Repository for users
     */
    @Autowired
    public ChatChannelService(ChatChannelRepository channelRepository, UserRepository userRepository) {
        this.channelRepository = channelRepository;
        this.userRepository = userRepository;
    }

    /**
     * Creates a new chat channel associated with a renovation and a name. Adds the renovation owner as a member to
     * the chat channel.
     *
     * @param renovation the renovation to associate with the channel
     * @param name       the name of the chat channel
     * @return the saved ChatChannel instance
     */
    public ChatChannel createChannel(Renovation renovation, String name) {
        // todo validation for channel name
        ChatChannel chatChannel = channelRepository.save(new ChatChannel(name, renovation));
        return addMemberToChatChannel(chatChannel, renovation.getOwner());
    }

    /**
     * Retrieves the list of members in a chat channel.
     *
     * @param channelId the ID of the chat channel
     * @return a list of User objects who are members of the channel
     * @throws IllegalArgumentException if the channel does not exist
     */
    public List<User> getChannelMembers(long channelId) {
        ChatChannel channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new IllegalArgumentException("Channel with ID " + channelId + " does not exist"));
        return channel.getMembers();
    }

    /**
     * Adds a user to a chat channel's member list.
     *
     * @param channelId the ID of the chat channel
     * @param userId    the ID of the user to add
     * @return the updated ChatChannel instance
     * @throws IllegalArgumentException if the channel or user does not exist, or user is already a member
     */
    @Transactional
    public ChatChannel addMemberToChatChannel(long channelId, long userId) {
        ChatChannel channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new IllegalArgumentException("Channel with ID " + channelId + " does not exist"));
        User user = userRepository.findById(String.valueOf(userId)) // todo - why is user id a string
                .orElseThrow(() -> new IllegalArgumentException("User with ID " + userId + " does not exist"));
        return addMemberToChatChannel(channel, user);
    }

    /**
     * Adds a user to a chat channel's member list.
     *
     * @param channel the chat channel
     * @param user    the user to add
     * @return the updated ChatChannel instance
     * @throws IllegalArgumentException if the channel or user does not exist, or user is already a member
     */
    public ChatChannel addMemberToChatChannel(ChatChannel channel, User user) {
        // todo - validation to check if the given user is apart of the renovation
        if (channel.getMembers().contains(user)) {
            throw new IllegalArgumentException("User with ID " + user.getId() + " is already a member of channel " + channel.getId());
        }
        channel.getMembers().add(user);
        return channelRepository.save(channel);
    }
}
