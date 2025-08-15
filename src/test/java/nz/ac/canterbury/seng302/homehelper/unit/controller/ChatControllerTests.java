package nz.ac.canterbury.seng302.homehelper.unit.controller;



import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.component.AppConfig;
import nz.ac.canterbury.seng302.homehelper.controller.renovation.ChatController;
import nz.ac.canterbury.seng302.homehelper.controller.renovation.NewIndividualRenovationController;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatChannel;
import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatMessage;
import nz.ac.canterbury.seng302.homehelper.exceptions.chat.ChatChannelNotFoundException;
import nz.ac.canterbury.seng302.homehelper.exceptions.chat.ChatChannelUnauthorisedException;
import nz.ac.canterbury.seng302.homehelper.exceptions.chat.ChatMessageException;
import nz.ac.canterbury.seng302.homehelper.model.chat.IncomingMessage;
import nz.ac.canterbury.seng302.homehelper.model.chat.OutgoingMessage;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.chat.ChatChannelService;
import nz.ac.canterbury.seng302.homehelper.service.chat.ChatMessageService;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpMethod;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.ui.Model;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ChatControllerTests {

    @Mock
    private SimpMessagingTemplate simpMessagingTemplate;

    @Mock
    private UserService userService;

    @Mock
    private ChatMessageService chatMessageService;

    @Mock
    private ChatChannelService chatChannelService;

    @Mock
    private RenovationService renovationService;

    @Mock
    private AppConfig appConfig;

    @InjectMocks
    private NewIndividualRenovationController getChatController;

    @InjectMocks
    private ChatController chatController;

    @Test
    void getChat_GivenUserIsMemberOfChannelAndChannelBelongsToRenovation_ThenReturnsChatPageView() throws NoResourceFoundException {
        Model model = mock();
        HttpServletRequest request = mock();
        User user = mock();
        ChatChannel chatChannel = mock();
        Renovation renovation = mock(Renovation.class);
        long renovationId = 10L;
        long userId = 20L;
        long channelId = 30L;
        when(appConfig.getWebSocketUrl()).thenReturn("websocketurl");
        when(appConfig.getFullBaseUrl()).thenReturn("fullbaseurl");
        when(user.getId()).thenReturn(userId);
        when(chatChannelService.findById(channelId)).thenReturn(Optional.of(chatChannel));
        when(renovationService.findRenovation(renovationId)).thenReturn(Optional.of(renovation));
        when(chatChannel.getRenovation()).thenReturn(renovation);
        when(chatChannel.getMembers()).thenReturn(List.of(user));

        try (MockedStatic<UserUtil> userUtil = mockStatic(UserUtil.class)) {
            userUtil.when(() -> UserUtil.getUserFromHttpServletRequest(any(), eq(request))).thenReturn(user);

            String result = getChatController.getChat(channelId, user, renovation, model);
            verify(model).addAttribute("webSocketUrl", "websocketurl");
            verify(model).addAttribute("baseUrl", "fullbaseurl");
            verify(model).addAttribute("userId", userId);
            verify(model).addAttribute("renovationId", renovationId);
            verify(model).addAttribute("channel", chatChannel);
            assertEquals("pages/renovation/chatPage", result);
        }
    }

    @Test
    void getChat_GivenChatChannelDoesNotExist_ThenThrowsNoResourceFoundException() {
        Model model = mock();
        HttpServletRequest request = mock();
        User user = mock();
        Renovation renovation = mock(Renovation.class);
        long channelId = 30L;
        when(chatChannelService.findById(channelId)).thenReturn(Optional.empty());

        try (MockedStatic<UserUtil> userUtil = mockStatic(UserUtil.class)) {
            userUtil.when(() -> UserUtil.getUserFromHttpServletRequest(any(), eq(request))).thenReturn(user);

            assertThrows(NoResourceFoundException.class, () -> getChatController.getChat(channelId, user, renovation, model));
        }
    }

    @Test
    void getChat_GivenRenovationDoesNotExist_ThenThrowsNoResourceFoundException() {
        Model model = mock();
        HttpServletRequest request = mock();
        User user = mock();
        ChatChannel chatChannel = mock();
        Renovation renovation = mock(Renovation.class);
        long renovationId = 10L;
        long channelId = 30L;
        when(chatChannelService.findById(channelId)).thenReturn(Optional.of(chatChannel));
        when(renovationService.findRenovation(renovationId)).thenReturn(Optional.empty());

        try (MockedStatic<UserUtil> userUtil = mockStatic(UserUtil.class)) {
            userUtil.when(() -> UserUtil.getUserFromHttpServletRequest(any(), eq(request))).thenReturn(user);

            assertThrows(NoResourceFoundException.class, () -> getChatController.getChat(channelId, user, renovation, model));
        }
    }

    @Test
    void getChat_GivenChannelDoesNotBelongToRenovation_ThenThrowsNoResourceFoundException() {
        Model model = mock();
        HttpServletRequest request = mock();
        User user = mock();
        ChatChannel chatChannel = mock();
        Renovation chatChannelRenovation = mock(Renovation.class);
        Renovation otherRenovation = mock(Renovation.class);
        long renovationId = 10L;
        long channelId = 30L;
        when(chatChannelService.findById(channelId)).thenReturn(Optional.of(chatChannel));
        when(renovationService.findRenovation(renovationId)).thenReturn(Optional.of(otherRenovation));
        when(chatChannel.getRenovation()).thenReturn(chatChannelRenovation);

        try (MockedStatic<UserUtil> userUtil = mockStatic(UserUtil.class)) {
            userUtil.when(() -> UserUtil.getUserFromHttpServletRequest(any(), eq(request))).thenReturn(user);

            assertThrows(NoResourceFoundException.class, () -> getChatController.getChat(channelId, user, otherRenovation, model));
        }
    }

    @Test
    void getChat_GivenUserIsNotMemberOfChannel_ThenThrowsNoResourceFoundException() {
        Model model = mock();
        HttpServletRequest request = mock();
        User user = mock();
        ChatChannel chatChannel = mock();
        Renovation renovation = mock(Renovation.class);
        long renovationId = 10L;
        long channelId = 30L;
        when(chatChannelService.findById(channelId)).thenReturn(Optional.of(chatChannel));
        when(renovationService.findRenovation(renovationId)).thenReturn(Optional.of(renovation));
        when(chatChannel.getRenovation()).thenReturn(renovation);
        when(chatChannel.getMembers()).thenReturn(List.of());

        try (MockedStatic<UserUtil> userUtil = mockStatic(UserUtil.class)) {
            userUtil.when(() -> UserUtil.getUserFromHttpServletRequest(any(), eq(request))).thenReturn(user);
            assertThrows(NoResourceFoundException.class, () -> getChatController.getChat(channelId, user, renovation, model));
        }
    }

    @Test
    void sendMessage_GivenValidUserAndSessionAttributes_ThenSavesAndSendsOutgoingMessage() {
        SimpMessageHeaderAccessor headerAccessor = mock();
        User user = mock();
        ChatMessage savedMessage = mock();
        when(headerAccessor.getSessionAttributes()).thenReturn(Map.of("userId", 1L));
        when(user.getId()).thenReturn(1L);
        when(user.getFname()).thenReturn("Caleb");
        when(user.getLname()).thenReturn("Bradshaw");
        when(user.getImage()).thenReturn("little-caleb-cooper.png");
        when(userService.findUserById(1L)).thenReturn(user);
        when(chatMessageService.saveMessage(2L, 1L, "Hello World")).thenReturn(savedMessage);
        when(savedMessage.getTimestamp()).thenReturn(Instant.parse("2023-01-01T12:00:00Z"));

        IncomingMessage incomingMessage = new IncomingMessage("Hello World", 2L, 1L);
        chatController.sendMessage(incomingMessage, headerAccessor);

        ArgumentCaptor<OutgoingMessage> captor = ArgumentCaptor.forClass(OutgoingMessage.class);
        verify(simpMessagingTemplate).convertAndSend(
                eq("/topic/renovation/1/channel/2"),
                captor.capture()
        );
        verify(chatMessageService).saveMessage(2L, 1L, "Hello World");

        OutgoingMessage outgoingMessage = captor.getValue();
        assertEquals("Hello World", outgoingMessage.content());
        assertEquals("Caleb", outgoingMessage.user().firstName());
        assertEquals("Bradshaw", outgoingMessage.user().lastName());
        assertEquals("little-caleb-cooper.png", outgoingMessage.user().image());
        assertEquals(Instant.parse("2023-01-01T12:00:00Z"), outgoingMessage.date());
    }

    @Test
    void sendMessage_GivenNullSessionAttributes_ThenDoesNotSendMessage() {
        SimpMessageHeaderAccessor headerAccessor = mock();
        when(headerAccessor.getSessionAttributes()).thenReturn(null);

        IncomingMessage incomingMessage = new IncomingMessage("Hello World", 1L, 1L);
        chatController.sendMessage(incomingMessage, headerAccessor);

        verifyNoInteractions(simpMessagingTemplate);
        verifyNoInteractions(chatMessageService);
    }

    @Test
    void sendMessage_GivenMissingUserIdInSession_ThenDoesNotSendMessage() {
        SimpMessageHeaderAccessor headerAccessor = mock();
        when(headerAccessor.getSessionAttributes()).thenReturn(Map.of());

        IncomingMessage incomingMessage = new IncomingMessage("Hello World", 1L, 1L);
        chatController.sendMessage(incomingMessage, headerAccessor);

        verifyNoInteractions(simpMessagingTemplate);
        verifyNoInteractions(chatMessageService);
    }

    @Test
    void sendMessage_GivenUserNotFound_ThenDoesNotSendMessage() {
        SimpMessageHeaderAccessor headerAccessor = mock();
        when(headerAccessor.getSessionAttributes()).thenReturn(Map.of("userId", 1L));
        when(userService.findUserById(1L)).thenReturn(null);

        IncomingMessage incomingMessage = new IncomingMessage("Hello World", 1L, 1L);
        chatController.sendMessage(incomingMessage, headerAccessor);

        verifyNoInteractions(simpMessagingTemplate);
        verifyNoInteractions(chatMessageService);
    }

    @Test
    void sendMessage_GivenChatChannelUnauthorisedExceptionThrown_ThenDoesNotSendMessage() {
        SimpMessageHeaderAccessor headerAccessor = mock();
        User user = mock();
        when(user.getId()).thenReturn(1L);
        when(headerAccessor.getSessionAttributes()).thenReturn(Map.of("userId", 1L));
        when(userService.findUserById(1L)).thenReturn(user);
        when(chatMessageService.saveMessage(anyLong(), anyLong(), anyString()))
                .thenThrow(new ChatChannelUnauthorisedException("User not apart of channel"));

        IncomingMessage incomingMessage = new IncomingMessage("Test", 2L, 1L);
        chatController.sendMessage(incomingMessage, headerAccessor);

        verify(chatMessageService).saveMessage(2L, 1L, "Test");
        verifyNoInteractions(simpMessagingTemplate);
    }

    @Test
    void sendMessage_GivenChatChannelNotFoundExceptionThrown_ThenDoesNotSendMessage() {
        SimpMessageHeaderAccessor headerAccessor = mock();
        User user = mock();
        when(user.getId()).thenReturn(1L);
        when(headerAccessor.getSessionAttributes()).thenReturn(Map.of("userId", 1L));
        when(userService.findUserById(1L)).thenReturn(user);
        when(chatMessageService.saveMessage(anyLong(), anyLong(), anyString()))
                .thenThrow(new ChatChannelNotFoundException("Channel not found"));

        IncomingMessage incomingMessage = new IncomingMessage("Test", 2L, 1L);
        chatController.sendMessage(incomingMessage, headerAccessor);

        verify(chatMessageService).saveMessage(2L, 1L, "Test");
        verifyNoInteractions(simpMessagingTemplate);
    }

    @Test
    void sendMessage_GivenChatMessageExceptionThrown_ThenDoesNotSendMessage() {
        SimpMessageHeaderAccessor headerAccessor = mock();
        User user = mock();
        when(user.getId()).thenReturn(1L);
        when(headerAccessor.getSessionAttributes()).thenReturn(Map.of("userId", 1L));
        when(userService.findUserById(1L)).thenReturn(user);
        when(chatMessageService.saveMessage(anyLong(), anyLong(), anyString()))
                .thenThrow(new ChatMessageException("Message invalid"));

        IncomingMessage incomingMessage = new IncomingMessage("Test", 2L, 1L);
        chatController.sendMessage(incomingMessage, headerAccessor);

        verify(chatMessageService).saveMessage(2L, 1L, "Test");
        verifyNoInteractions(simpMessagingTemplate);
    }
}
