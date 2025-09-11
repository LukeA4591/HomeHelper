package nz.ac.canterbury.seng302.homehelper.model.chat.fragment;

public class ChatMessageFragmentMention implements ChatMessageFragment {

    private final long mentionedUserId;
    private final String mentionedUserName;

    public ChatMessageFragmentMention(long mentionedUserId, String mentionedUserName) {
        this.mentionedUserId = mentionedUserId;
        this.mentionedUserName = mentionedUserName;
    }

    @Override
    public ChatMessageFragmentType getType() {
        return ChatMessageFragmentType.MENTION;
    }

    public long getMentionedUserId() {
        return mentionedUserId;
    }

    public String getMentionedUserName() {
        return mentionedUserName;
    }

    @Override
    public String toString() {
        return "@" + mentionedUserName;
    }
}
