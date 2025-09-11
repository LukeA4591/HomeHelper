package nz.ac.canterbury.seng302.homehelper.model.chat;

public record ChatMentionDto(
        long mentionedUserId,
        int startPosition,
        int endPosition
) {
}
