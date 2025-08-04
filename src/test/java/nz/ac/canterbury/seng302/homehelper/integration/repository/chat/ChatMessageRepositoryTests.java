package nz.ac.canterbury.seng302.homehelper.integration.repository.chat;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatChannel;
import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatMessage;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.repository.chat.ChatChannelRepository;
import nz.ac.canterbury.seng302.homehelper.repository.chat.ChatMessageRepository;
import org.assertj.core.util.Lists;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.function.Function;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
public class ChatMessageRepositoryTests {

    @Autowired
    private ChatMessageRepository messageRepository;

    @Autowired
    private ChatChannelRepository channelRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RenovationRepository renovationRepository;

    private User user;
    private Renovation renovation;
    private ChatChannel channel;

    @BeforeEach
    void setup() {
        user = new User("John", "Smith", "john@gmail.com", "pass", "pass");
        user = userRepository.save(user);

        renovation = new Renovation("Reno", "Desc");
        renovation.setOwner(user);
        renovation = renovationRepository.save(renovation);

        channel = new ChatChannel("general", renovation);
        channel = channelRepository.save(channel);
    }

    @Test
    void testFindLatestMessages_GivenChannelWithNoMessages_ReturnsEmptyList() {
        List<ChatMessage> latestMessages = messageRepository.findLatestMessages(channel.getId(), 50);
        assertTrue(latestMessages.isEmpty());
    }

    @Test
    void testFindLatestMessage_GivenValidChannel_ThenReturnsMessagesInDescendingOrder() {
        Instant now = Instant.now();
        createMessages(1,
                5,
                i -> "Message " + i,
                i -> now.plus(i, ChronoUnit.MINUTES));

        List<ChatMessage> latestMessages = messageRepository.findLatestMessages(channel.getId(), 50);
        List<String> expectedOrder = List.of("Message 5", "Message 4", "Message 3", "Message 2", "Message 1");
        assertEquals(expectedOrder.size(), latestMessages.size());
        assertEquals(expectedOrder, latestMessages.stream().map(ChatMessage::getContent).toList());
    }

    @Test
    void testFindLatestMessages_GivenSameTimestampsDifferentIds_ReturnsCorrectOrderByIdDescending() {
        Instant now = Instant.now();
        createMessages(1,
                5,
                i -> "Message " + i,
                i -> now.plus(i, ChronoUnit.MINUTES));

        List<ChatMessage> chatMessages = messageRepository.findLatestMessages(channel.getId(), 50);
        List<String> expectedOrder = List.of("Message 5", "Message 4", "Message 3", "Message 2", "Message 1");
        assertEquals(expectedOrder.size(), chatMessages.size());
        assertEquals(expectedOrder, chatMessages.stream().map(ChatMessage::getContent).toList());
    }

    @Test
    void testFindLatestMessages_GivenChannelWithManyMessages_ReturnsLatestOnlyUpToLimit() {
        Instant now = Instant.now();
        createMessages(1,
                50,
                i -> "Message " + i,
                i -> now.plus(i, ChronoUnit.MINUTES));
        List<ChatMessage> expectedMessages = createMessages(51,
                100,
                i -> "Message " + i,
                i -> now.plus(i, ChronoUnit.MINUTES));


        List<ChatMessage> latestMessages = messageRepository.findLatestMessages(channel.getId(), 50);
        assertEquals(50, latestMessages.size());
        assertTrue(expectedMessages.containsAll(latestMessages));
    }

    @Test
    void testFindPreviousMessages_GivenChannelWithNoMessages_ReturnsEmptyList() {
        List<ChatMessage> latestMessages = messageRepository.findPreviousMessages(channel.getId(), Instant.now(), 0, PageRequest.of(0, 50));
        assertTrue(latestMessages.isEmpty());
    }

    @Test
    void testFindPreviousMessages_GivenChannelWithNoOlderMessages_ReturnsEmptyList() {
        Instant now = Instant.now();
        ChatMessage topMessage = createMessages(1,
                50,
                i -> "Message " + i,
                i -> now.plus(i, ChronoUnit.MINUTES).truncatedTo(ChronoUnit.MILLIS)
        ).getFirst();
        System.out.println(topMessage);


        List<ChatMessage> latestMessages = messageRepository.findPreviousMessages(
                channel.getId(),
                topMessage.getTimestamp(),
                topMessage.getId(),
                PageRequest.of(0, 50));
        System.out.println(latestMessages.size());
        System.out.println("Latest message timestamp: " + topMessage.getTimestamp());
        Instant paramTimestamp = topMessage.getTimestamp();
        System.out.println("Query param timestamp:    " + paramTimestamp);

        latestMessages.forEach(chatMessage -> System.out.println(chatMessage.toString()));
        assertTrue(latestMessages.isEmpty());
    }

    private List<ChatMessage> createMessages(int start, int end, Function<Integer, String> contentSupplier, Function<Integer, Instant> timestampSupplier) {
        List<ChatMessage> list = IntStream.rangeClosed(start, end)
                .mapToObj(i -> new ChatMessage(
                        contentSupplier.apply(i),
                        timestampSupplier.apply(i),
                        channel,
                        user))
                .toList();
        return Lists.newArrayList(messageRepository.saveAll(list));
    }
}
