package nz.ac.canterbury.seng302.homehelper.unit.service.chat;

import nz.ac.canterbury.seng302.homehelper.config.chat.AiPromptConfig;
import nz.ac.canterbury.seng302.homehelper.controller.chat.ChatAiService;
import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatChannel;
import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatMention;
import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatMessage;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.user.User;
import nz.ac.canterbury.seng302.homehelper.model.ai.RenovationAiView;
import nz.ac.canterbury.seng302.homehelper.model.chat.OutgoingMessage;
import nz.ac.canterbury.seng302.homehelper.model.chat.ai.AiResponse;
import nz.ac.canterbury.seng302.homehelper.model.chat.ai.AiResponseMessage;
import nz.ac.canterbury.seng302.homehelper.model.chat.fragment.ChatMessageFragment;
import nz.ac.canterbury.seng302.homehelper.service.chat.ChatMessageService;
import nz.ac.canterbury.seng302.homehelper.service.renovation.BrickAiService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.prompt.Prompt;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ChatAiServiceTests {

    private @Mock ChatClient chatClient;
    private @Mock BrickAiService brickAiService;
    private @Mock ChatMessageService chatMessageService;
    private @Mock AiPromptConfig aiPromptConfig;
    private @InjectMocks ChatAiService chatAiService;

    // chat client prompt builder
    private @Mock ChatClient.ChatClientRequestSpec chatClientRequestSpec;
    private @Mock ChatClient.CallResponseSpec chatClientResponseSpec;

    private User user;
    private User aiUser;
    private Renovation renovation;
    private ChatChannel channel;
    private @Mock ChatMessage userMessage;
    private @Mock ChatMessage aiMessage;
    private @Mock ChatMention aiChatMention;
    private @Mock Message message;

    @BeforeEach
    void setup() {
        this.user = new User("Jane", "Doe", "jane@doe.nz");
        this.user.setId(1L);
        this.aiUser = new User("BrickAI", "", "brickai@homehelper.nz");
        this.aiUser.setId(2L);
        this.renovation = new Renovation("Luxury Bathroom Remodel", "Make a sick asf bathroom");
        this.renovation.setId(10L);
        this.renovation.setOwner(user);
        this.channel = new ChatChannel(100L, "General", this.renovation, List.of(user, aiUser), List.of());
    }

    @Test
    void testHandleAiResponse_GivenMessageNotForAi_ThenReturnsEmptyOptional() {
        Optional<OutgoingMessage> optionalAiMessage = chatAiService.handleAiResponse(userMessage).join();
        assertTrue(optionalAiMessage.isEmpty());
    }

    @Test
    void testHandleAiResponse_GivenMessageForAi_ThenReturnsOutgoingMessage() {
        String userMessageContent = "Hello @BrickAI!";
        String aiMessageContent = "Hi I am BrickAI!";
        AiResponse aiResponse = new AiResponseMessage(aiMessageContent);
        when(userMessage.getMentions()).thenReturn(List.of(aiChatMention));
        when(userMessage.getChannel()).thenReturn(channel);
        when(userMessage.getContent()).thenReturn(userMessageContent);
        when(aiMessage.getSender()).thenReturn(user);
        when(aiChatMention.getMentionedUser()).thenReturn(aiUser);
        when(brickAiService.isAiUser(aiUser)).thenReturn(true);
        when(brickAiService.getAiUser()).thenReturn(aiUser);
        when(chatMessageService.saveMessage(channel.getId(), aiUser.getId(), aiMessageContent, List.of())).thenReturn(aiMessage);
        when(aiPromptConfig.getSystemPromptTemplateInitial(new RenovationAiView(renovation))).thenReturn(message);
        when(chatClient.prompt(any(Prompt.class))).thenReturn(chatClientRequestSpec);
        when(chatClientRequestSpec.advisors((Consumer<ChatClient.AdvisorSpec>) any())).thenReturn(chatClientRequestSpec);
        when(chatClientRequestSpec.call()).thenReturn(chatClientResponseSpec);
        when(chatClientResponseSpec.entity(AiResponse.class)).thenReturn(aiResponse);

        Optional<OutgoingMessage> optionalAiMessage = chatAiService.handleAiResponse(userMessage).join();
        assertTrue(optionalAiMessage.isPresent());
        ChatMessageFragment first = optionalAiMessage.get().fragments().getFirst();
        assertEquals(aiMessageContent, first.getText());
    }

    @Test
    void testHandleAiResponse_GivenAiThrowsException_ThenReturnsOutgoingResponseFailureMessage() {
        String userMessageContent = "Hello @BrickAI!";
        String aiMessageContent = ChatAiService.RESPONSE_FAILURE_MESSAGE;
        when(userMessage.getMentions()).thenReturn(List.of(aiChatMention));
        when(userMessage.getChannel()).thenReturn(channel);
        when(userMessage.getContent()).thenReturn(userMessageContent);
        when(aiMessage.getSender()).thenReturn(user);
        when(aiChatMention.getMentionedUser()).thenReturn(aiUser);
        when(brickAiService.isAiUser(aiUser)).thenReturn(true);
        when(brickAiService.getAiUser()).thenReturn(aiUser);
        when(chatMessageService.saveMessage(channel.getId(), aiUser.getId(), aiMessageContent, List.of())).thenReturn(aiMessage);
        when(aiPromptConfig.getSystemPromptTemplateInitial(new RenovationAiView(renovation))).thenReturn(message);
        when(chatClient.prompt(any(Prompt.class))).thenThrow(new RuntimeException("ERROR"));

        Optional<OutgoingMessage> optionalAiMessage = chatAiService.handleAiResponse(userMessage).join();
        assertTrue(optionalAiMessage.isPresent());
        ChatMessageFragment first = optionalAiMessage.get().fragments().getFirst();
        assertEquals(aiMessageContent, first.getText());
    }
//    @ParameterizedTest
//    @ValueSource(strings = {
//            "Hi",
//            "Hi BrickAI",
//            "Hi BrickAI@",
//            "@brick ai",
//            "brickai"
//    })
//    void testHandleAiResponse_GivenMessageWithoutBrickAiMention_ThenReturnsEmpty() {
//        Optional<OutgoingMessage> optionalAiMessage = chatAiService.handleAiResponse(userMessage).join();
//        assertTrue(optionalAiMessage.isEmpty());
//    }
//
//    @Test
//    void testHandleAiResponse_GivenMessageWithBrickAiMention_ThenAddsChannelIdAsAdvisor() {
//        String userMessageContent = "Hey @BrickAI, please help with my renovation";
//        String aiMessageContent = "Sure Jane Doe!";
//        ChatMessage userMessage = new ChatMessage(userMessageContent, Instant.now(), channel, user);
//        ChatMention aiMention = new ChatMention(userMessage, aiUser, 4, 11);
//        userMessage.getMentions().add(aiMention);
//
//        when(aiMessage.getId()).thenReturn(100L);
//        when(aiMessage.getSender()).thenReturn(aiUser);
//        when(brickAiService.getAiUser()).thenReturn(aiUser);
//        when(brickAiService.isAiUser(aiUser)).thenReturn(true);
//        when(chatMessageService.saveMessage(channel.getId(), aiUser.getId(), aiMessageContent, List.of())).thenReturn(aiMessage);
//        when(chatClient.prompt(any(Prompt.class))).thenReturn(chatClientRequestSpec);
//        when(chatClientRequestSpec.advisors((Consumer<ChatClient.AdvisorSpec>) any())).thenReturn(chatClientRequestSpec);
//        when(chatClientRequestSpec.call()).thenReturn(chatClientResponseSpec);
//        when(chatClientResponseSpec.content()).thenReturn(aiMessageContent);
//
//        chatAiService.handleAiResponse(userMessage).join();
//
//        ArgumentCaptor<Consumer<ChatClient.AdvisorSpec>> advisorCaptor = ArgumentCaptor.forClass(Consumer.class);
//        verify(chatClientRequestSpec, times(1)).advisors(advisorCaptor.capture());
//
//        ChatClient.AdvisorSpec mockSpec = mock(ChatClient.AdvisorSpec.class);
//        advisorCaptor.getValue().accept(mockSpec);
//        verify(mockSpec).param(ChatMemory.CONVERSATION_ID, channel.getId());
//    }
//
//    @Test
//    void testHandleAiResponse_GivenMessageWithBrickAiMention_ThenSavesCorrectAiResponseFromAi() {
//        String userMessageContent = "Hey @BrickAI, please help with my renovation";
//        String aiMessageContent = "I sure can!";
//        ChatMessage userMessage = new ChatMessage(userMessageContent, Instant.now(), channel, user);
//        ChatMention aiMention = new ChatMention(userMessage, aiUser, 4, 11);
//        userMessage.getMentions().add(aiMention);
//
//        when(aiMessage.getId()).thenReturn(100L);
//        when(aiMessage.getSender()).thenReturn(aiUser);
//        when(brickAiService.getAiUser()).thenReturn(aiUser);
//        when(brickAiService.isAiUser(aiUser)).thenReturn(true);
//        when(chatMessageService.saveMessage(channel.getId(), aiUser.getId(), aiMessageContent, List.of())).thenReturn(aiMessage);
//        when(chatClient.prompt(any(Prompt.class))).thenReturn(chatClientRequestSpec);
//        when(chatClientRequestSpec.advisors((Consumer<ChatClient.AdvisorSpec>) any())).thenReturn(chatClientRequestSpec);
//        when(chatClientRequestSpec.call()).thenReturn(chatClientResponseSpec);
//        when(chatClientResponseSpec.content()).thenReturn(aiMessageContent);
//
//        Optional<OutgoingMessage> optionalAiMessage = chatAiService.handleAiResponse(userMessage).join();
//        assertTrue(optionalAiMessage.isPresent());
//        verify(chatMessageService, times(1))
//                .saveMessage(
//                        eq(channel.getId()),
//                        eq(aiUser.getId()),
//                        eq(aiMessageContent),
//                        eq(List.of())
//                );
//
//    }
//
//    @Test
//    void testHandleAiResponse_WhenChatClientThrowsError_ThenSavesCorrectAiFallbackMessage() {
//        String userMessageContent = "Hey @BrickAI, please help with my renovation";
//        String aiMessageContent = ChatAiService.RESPONSE_FAILURE_MESSAGE;
//        ChatMessage userMessage = new ChatMessage(userMessageContent, Instant.now(), channel, user);
//        ChatMention aiMention = new ChatMention(userMessage, aiUser, 4, 11);
//        userMessage.getMentions().add(aiMention);
//        when(aiMessage.getId()).thenReturn(100L);
//        when(aiMessage.getSender()).thenReturn(aiUser);
//        when(brickAiService.isAiUser(aiUser)).thenReturn(true);
//        when(brickAiService.getAiUser()).thenReturn(aiUser);
//        when(chatMessageService.saveMessage(channel.getId(), aiUser.getId(), aiMessageContent, List.of())).thenReturn(aiMessage);
//        when(chatClient.prompt(any(Prompt.class))).thenThrow(new RuntimeException("ERROR"));
//
//        Optional<OutgoingMessage> optionalAiMessage = chatAiService.handleAiResponse(userMessage).join();
//        assertTrue(optionalAiMessage.isPresent());
//        verify(chatMessageService, times(1))
//                .saveMessage(
//                        eq(channel.getId()),
//                        eq(aiUser.getId()),
//                        eq(aiMessageContent),
//                        eq(List.of())
//                );
//    }
//
//    @Test
//    void testChat_ThenConstructsPromptCorrectly() {
//        String message = "Hello @BrickAI";
//        when(chatClient.prompt(any(Prompt.class))).thenReturn(chatClientRequestSpec);
//        when(chatClientRequestSpec.advisors((Consumer<ChatClient.AdvisorSpec>) any())).thenReturn(chatClientRequestSpec);
//        when(chatClientRequestSpec.call()).thenReturn(chatClientResponseSpec);
//        when(chatClientResponseSpec.content()).thenReturn("AI response");
//
//        String response = chatAiService.chat(message, channel);
//
//        ArgumentCaptor<Prompt> promptCaptor = ArgumentCaptor.forClass(Prompt.class);
//        verify(chatClient).prompt(promptCaptor.capture());
//        Prompt prompt = promptCaptor.getValue();
//
//        assertTrue(prompt.getInstructions().stream().anyMatch(m -> m.getText().contains("BrickAI")));
//        assertTrue(prompt.getInstructions().stream().anyMatch(m -> m.getText().contains(message)));
//        assertTrue(prompt.getInstructions().stream().anyMatch(m -> m.getText().contains(renovation.getName())));
//        assertTrue(prompt.getInstructions().stream().anyMatch(m -> m.getText().contains(renovation.getDescription())));
//        assertEquals("AI response", response);
//    }
//
//    @Test
//    void testChat_WhenChatClientThrowsError_ThenReturnsFallbackErrorMessage() {
//        when(chatClient.prompt(any(Prompt.class))).thenThrow(new RuntimeException("ERROR"));
//
//        String response = chatAiService.chat("Hello @BrickAI", channel);
//        assertEquals(ChatAiService.RESPONSE_FAILURE_MESSAGE, response);
//    }
}
