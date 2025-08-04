package nz.ac.canterbury.seng302.homehelper.unit.service.chat;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatChannel;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.repository.chat.ChatChannelRepository;
import nz.ac.canterbury.seng302.homehelper.service.chat.ChatChannelService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ChatChannelServiceTests {

    private @Mock ChatChannelRepository chatChannelRepository;
    private @Mock UserRepository userRepository;
    private @Mock Renovation renovation;
    private @Mock User user;

    private @InjectMocks ChatChannelService channelService;

    @Test
    void testCreateChannel_GivenValidName_ShouldCreateAndSaveAndReturnNewChannel() {
        when(renovation.getOwner()).thenReturn(user);
        when(chatChannelRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ChatChannel channel = channelService.createChannel(renovation, "off-topic");
        assertEquals("off-topic", channel.getName());
        assertEquals(channel.getRenovation(), renovation);
        verify(chatChannelRepository).save(same(channel));
    }

    @Test
    void testCreateChannel_GivenValidName_ShouldAddRenovationOwnerAsMemberOfCreatedChannel() {
        when(renovation.getOwner()).thenReturn(user);
        when(chatChannelRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ChatChannel channel = channelService.createChannel(renovation, "off-topic");
        List<User> members = channel.getMembers();
        assertEquals(1, members.size());
        assertEquals(user, members.getFirst());
        verify(chatChannelRepository).save(same(channel));
    }

    @Test
    void testAddMemberToChatChannel_GivenValidChannelAndUser_ShouldAddAndSaveUserAndReturnNewChannel() {
        User user2 = mock(User.class);
        ChatChannel channel = mock(ChatChannel.class);
        when(userRepository.findById("20")).thenReturn(Optional.of(user2));
        when(chatChannelRepository.findById(10L)).thenReturn(Optional.of(channel));
        when(chatChannelRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

//        channel = channelService.addMemberToChatChannel(10L, 20L);
        verify(chatChannelRepository).save(same(channel));
    }
}
