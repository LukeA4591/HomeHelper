package nz.ac.canterbury.seng302.homehelper.model.ai;

import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatMessage;

public record ChatMessageAiView(
        String sender,
        String content,
        String timestamp
) {
    public ChatMessageAiView(ChatMessage chatMessage) {
        this(
                chatMessage.getSender().getFullName(),
                chatMessage.getContent(),
                chatMessage.getTimestamp().toString()
        );
    }
}
