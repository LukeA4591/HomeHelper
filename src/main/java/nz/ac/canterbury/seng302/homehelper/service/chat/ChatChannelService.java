package nz.ac.canterbury.seng302.homehelper.service.chat;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatChannel;
import nz.ac.canterbury.seng302.homehelper.exceptions.chat.ChatUserAlreadyMemberException;
import nz.ac.canterbury.seng302.homehelper.repository.chat.ChatChannelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Service responsible for managing renovation chat channels.
 */
@Service
public class ChatChannelService {

    private final ChatChannelRepository channelRepository;

    /**
     * Constructs the ChatChannelService with the required repositories for managing channels.
     *
     * @param channelRepository Repository for chat channels
     */
    @Autowired
    public ChatChannelService(ChatChannelRepository channelRepository) {
        this.channelRepository = channelRepository;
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
        // no need to call save as the chat channel is saved upon adding the owner as a member
        ChatChannel chatChannel = new ChatChannel(name, renovation);
        return addMemberToChatChannel(chatChannel, renovation.getOwner());
    }

    /**
     * Adds a user to a chat channel's member list.
     *
     * @param channel the chat channel
     * @param user    the user to add
     * @return the updated ChatChannel instance
     * @throws ChatUserAlreadyMemberException if the user is already a member
     */
    public ChatChannel addMemberToChatChannel(ChatChannel channel, User user) {
        // todo - validation to check if the given user is apart of the renovation
        if (channel.getMembers().contains(user)) {
            throw new ChatUserAlreadyMemberException("User with ID " + user.getId() + " is already member of channel with ID " + channel.getId());
        }
        channel.getMembers().add(user);
        return channelRepository.save(channel);
    }
}
