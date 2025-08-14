package nz.ac.canterbury.seng302.homehelper.unit.controller;



import nz.ac.canterbury.seng302.homehelper.controller.renovation.ChatController;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.model.chat.IncomingMessage;
import nz.ac.canterbury.seng302.homehelper.model.chat.OutgoingMessage;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
public class ChatControllerTests {

    @InjectMocks
    private ChatController chatController;

    @Mock
    private SimpMessagingTemplate simpMessagingTemplate;

    @Mock
    private UserService userService;

    //ChatGPT helped write this test
    @Test
    void sendMessage_withUser() {

        IncomingMessage incomingMessage = new IncomingMessage("Hello World", 1L, 1L);
        SimpMessageHeaderAccessor headerAccessor = SimpMessageHeaderAccessor.create();
        Map<String, Object> sessionAttributes = new HashMap<>();
        sessionAttributes.put("userId", 1L);
        headerAccessor.setSessionAttributes(sessionAttributes);

        User mockUser = new User();
        mockUser.setFname("Caleb");
        mockUser.setLname("Bradshaw");
        mockUser.setImage("little-caleb-cooper.png");

        Mockito.when(userService.findUserById(1L)).thenReturn(mockUser);

        chatController.sendMessage(incomingMessage, headerAccessor);

        ArgumentCaptor<OutgoingMessage> captor = ArgumentCaptor.forClass(OutgoingMessage.class);
        Mockito.verify(simpMessagingTemplate).convertAndSend(
                eq("/topic/renovation/1/channel/1"),
                captor.capture()
        );

        OutgoingMessage outgoingMessage = captor.getValue();
        assertEquals("Hello World", outgoingMessage.content());
        assertEquals("Caleb", outgoingMessage.user().getFirstName());
        assertEquals("Bradshaw", outgoingMessage.user().getLastName());
        assertEquals("little-caleb-cooper.png", outgoingMessage.user().getImage());
    }

    @Test
    void sendMessage_withUser_sessionAttributesNull() {

        IncomingMessage incomingMessage = new IncomingMessage("Hello World", 1L, 1L);
        SimpMessageHeaderAccessor headerAccessor = SimpMessageHeaderAccessor.create();

        chatController.sendMessage(incomingMessage, headerAccessor);

        Mockito.verifyNoInteractions(simpMessagingTemplate);
    }

    @Test
    void sendMessage_withUser_userNull() {
        IncomingMessage incomingMessage = new IncomingMessage("Hello World", 1L, 1L);
        SimpMessageHeaderAccessor headerAccessor = SimpMessageHeaderAccessor.create();
        Map<String, Object> sessionAttributes = new HashMap<>();
        headerAccessor.setSessionAttributes(sessionAttributes);

        chatController.sendMessage(incomingMessage, headerAccessor);

        Mockito.verifyNoInteractions(simpMessagingTemplate);
    }

    @Test
    void sendMessage_withUser_userIdIsNull() {
        IncomingMessage incomingMessage = new IncomingMessage("Hello World", 1L, 1L);
        SimpMessageHeaderAccessor headerAccessor = SimpMessageHeaderAccessor.create();
        Map<String, Object> sessionAttributes = new HashMap<>();
        sessionAttributes.put("userId", null);
        headerAccessor.setSessionAttributes(sessionAttributes);

        chatController.sendMessage(incomingMessage, headerAccessor);

        Mockito.verifyNoInteractions(simpMessagingTemplate);
    }

    @Test
    void sendMessage_withUser_serviceReturnsNull() {
        IncomingMessage incomingMessage = new IncomingMessage("Hello World", 1L, 1L);
        SimpMessageHeaderAccessor headerAccessor = SimpMessageHeaderAccessor.create();
        Map<String, Object> sessionAttributes = new HashMap<>();
        sessionAttributes.put("userId", 1L);
        headerAccessor.setSessionAttributes(sessionAttributes);

        Mockito.when(userService.findUserById(1L)).thenReturn(null);

        chatController.sendMessage(incomingMessage, headerAccessor);

        Mockito.verifyNoInteractions(simpMessagingTemplate);
    }

}
