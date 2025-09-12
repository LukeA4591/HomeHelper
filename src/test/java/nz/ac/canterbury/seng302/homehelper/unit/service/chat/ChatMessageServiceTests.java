package nz.ac.canterbury.seng302.homehelper.unit.service.chat;

import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatChannel;
import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatMessage;
import nz.ac.canterbury.seng302.homehelper.entity.user.User;
import nz.ac.canterbury.seng302.homehelper.exceptions.user.UserNotFoundException;
import nz.ac.canterbury.seng302.homehelper.exceptions.chat.ChatChannelNotFoundException;
import nz.ac.canterbury.seng302.homehelper.exceptions.chat.ChatChannelUnauthorisedException;
import nz.ac.canterbury.seng302.homehelper.exceptions.chat.ChatMessageException;
import nz.ac.canterbury.seng302.homehelper.repository.chat.ChatChannelRepository;
import nz.ac.canterbury.seng302.homehelper.repository.chat.ChatMessageRepository;
import nz.ac.canterbury.seng302.homehelper.repository.user.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.chat.ChatMessageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ChatMessageServiceTests {

    private @Mock ChatChannelRepository chatChannelRepository;
    private @Mock ChatMessageRepository chatMessageRepository;
    private @Mock UserRepository userRepository;

    private @InjectMocks ChatMessageService chatMessageService;

    // saveMessage

    @Test
    void testSaveMessage_GivenValidData_ShouldSaveMessage() {
        long channelId = 1L;
        long senderId = 2L;
        String content = "Hello there!";
        User sender = mock(User.class);
        ChatChannel channel = mock(ChatChannel.class);
        when(chatChannelRepository.isUserMemberOfChannel(channelId, senderId)).thenReturn(true);
        when(chatChannelRepository.findById(channelId)).thenReturn(Optional.of(channel));
        when(userRepository.findUserById(senderId)).thenReturn(List.of(sender));
        when(chatMessageRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ChatMessage result = chatMessageService.saveMessage(channelId, senderId, content, List.of());
        assertEquals(content, result.getContent());
        assertEquals(channel, result.getChannel());
        assertEquals(sender, result.getSender());
        assertNotNull(result.getTimestamp());
        verify(chatMessageRepository).save(any(ChatMessage.class));
    }

    @Test
    void testSaveMessage_GivenUserNotInChannel_ShouldThrowUnauthorisedException() {
        when(chatChannelRepository.isUserMemberOfChannel(1L, 2L)).thenReturn(false);

        assertThrows(ChatChannelUnauthorisedException.class,
                () -> chatMessageService.saveMessage(1L, 2L, "test", List.of()));
        verify(chatChannelRepository, never()).findById(anyLong());
        verify(chatChannelRepository, never()).save(any());
    }

    @Test
    void testSaveMessage_GivenMissingChannel_ShouldThrowChannelNotFoundException() {
        when(chatChannelRepository.isUserMemberOfChannel(1L, 2L)).thenReturn(true);
        when(chatChannelRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ChatChannelNotFoundException.class,
                () -> chatMessageService.saveMessage(1L, 2L, "test", List.of()));
    }

    @Test
    void testSaveMessage_GivenMissingUser_ShouldThrowUserNotFoundException() {
        ChatChannel channel = mock(ChatChannel.class);
        when(chatChannelRepository.isUserMemberOfChannel(1L, 2L)).thenReturn(true);
        when(chatChannelRepository.findById(1L)).thenReturn(Optional.of(channel));
        when(userRepository.findUserById(2L)).thenReturn(List.of());

        assertThrows(UserNotFoundException.class,
                () -> chatMessageService.saveMessage(1L, 2L, "test", List.of()));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "   ",
            "\t",
            "\n",
    })
    void testSaveMessage_GivenBlankMessage_ShouldThrowChatMessageException(String content) {
        long channelId = 1L;
        long senderId = 2L;
        assertThrows(ChatMessageException.class,
                () -> chatMessageService.saveMessage(channelId, senderId, content, List.of()));
    }

    @Test
    void testSaveMessage_GivenTooLongMessage_ShouldThrowChatMessageException() {
        long channelId = 1L;
        long senderId = 2L;
        String content = "a".repeat(2049);
        assertThrows(ChatMessageException.class,
                () -> chatMessageService.saveMessage(channelId, senderId, content, List.of()));
    }

    // getPreviousMessages

    @Test
    void testGetLatestMessage_WithDefaultLimit_ShouldDelegateToRepoWithDefaultLimit() {
        long channelId = 5;
        List<ChatMessage> expected = List.of(mock(ChatMessage.class));
        when(chatMessageRepository.findLatestMessages(channelId, 25)).thenReturn(expected);

        List<ChatMessage> result = chatMessageService.getLatestMessage(channelId);
        assertEquals(expected, result);
    }

    @Test
    void testGetLatestMessage_WithCustomLimit_ShouldDelegateToRepo() {
        long channelId = 5;
        int limit = 10;
        List<ChatMessage> expected = List.of(mock(ChatMessage.class), mock(ChatMessage.class));
        when(chatMessageRepository.findLatestMessages(channelId, limit)).thenReturn(expected);

        List<ChatMessage> result = chatMessageService.getLatestMessage(channelId, limit);
        assertEquals(expected, result);
    }

    // getPreviousMessages

    @Test
    void testGetPreviousMessages_WithDefaultLimit_ShouldCallWithDefaultSize() {
        long channelId = 3;
        Instant time = Instant.parse("2025-08-04T23:07:12.099561800Z");
        long lastId = 100;
        List<ChatMessage> expected = List.of(mock(ChatMessage.class));
        when(chatMessageRepository.findPreviousMessages(eq(channelId), any(Instant.class), eq(lastId), any(PageRequest.class)))
                .thenReturn(expected);

        List<ChatMessage> result = chatMessageService.getPreviousMessages(channelId, time, lastId);
        assertEquals(expected, result);
    }

    @Test
    void testGetPreviousMessages_WithCustomLimit_ShouldUseCorrectPageRequest() {
        long channelId = 3;
        Instant time = Instant.now();
        long lastId = 200;
        int limit = 7;
        List<ChatMessage> expected = List.of(mock(ChatMessage.class), mock(ChatMessage.class));
        ArgumentCaptor<PageRequest> pageRequestCaptor = ArgumentCaptor.forClass(PageRequest.class);
        when(chatMessageRepository.findPreviousMessages(eq(channelId), eq(time), eq(lastId), pageRequestCaptor.capture()))
                .thenReturn(expected);

        List<ChatMessage> result = chatMessageService.getPreviousMessages(channelId, time, lastId, limit);
        assertEquals(expected, result);
        assertEquals(limit, pageRequestCaptor.getValue().getPageSize());
        assertEquals(0, pageRequestCaptor.getValue().getPageNumber()); // should always be page 0
    }
}
