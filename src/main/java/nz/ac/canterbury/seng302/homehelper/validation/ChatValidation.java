package nz.ac.canterbury.seng302.homehelper.validation;

import nz.ac.canterbury.seng302.homehelper.exceptions.chat.ChatMessageException;

public class ChatValidation {

    public static final int CHAT_MESSAGE_MAX_LENGTH = 2048;
    public static final String CHAT_MESSAGE_TOO_LONG = "Message must be " + CHAT_MESSAGE_MAX_LENGTH + " characters or less";
    public static final String CHAT_MESSAGE_BLANK = "Message cannot be blank";

    public static void validateChatMessage(String message) {
        if (message.isEmpty()) {
            throw new ChatMessageException(CHAT_MESSAGE_BLANK);
        }

        // takes into a count emojis or characters that are two or more bytes
        // a 2 byte emoji has a length of 2 but a code point count of 1
        int length = message.codePointCount(0, message.length());
        if (length > CHAT_MESSAGE_MAX_LENGTH) {
            throw new ChatMessageException(CHAT_MESSAGE_TOO_LONG);
        }
    }
}
