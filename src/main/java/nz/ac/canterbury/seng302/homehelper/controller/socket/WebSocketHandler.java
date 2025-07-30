package nz.ac.canterbury.seng302.homehelper.controller.socket;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WebSocketHandler extends TextWebSocketHandler {

    private final Logger logger = LoggerFactory.getLogger(getClass());
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(@NotNull WebSocketSession session) throws Exception {
        String sessionId = session.getId();
        sessions.put(sessionId, session);
        logger.info("Socket connection established with id {}", sessionId);
    }

    @Override
    public void afterConnectionClosed(
            @NotNull WebSocketSession session,
            @NotNull CloseStatus status
    ) {
        String sessionId = session.getId();
        sessions.remove(sessionId);
        logger.info("Socket connection closed with id {}", sessionId);
    }

    @Override
    protected void handleTextMessage(
            @NotNull WebSocketSession session,
            @NotNull TextMessage message
    ) {
        Long userId = (Long) session.getAttributes().get("userId");
        if (userId == null) {
            logger.warn("Received text message without userId");
            return;
        }

        logger.info("Received text message from user with id {}: {}", userId, message.getPayload());
        // just send the message to all web socket sessions
        sessions.values().forEach(s -> {
            try {
                s.sendMessage(message);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }
}
