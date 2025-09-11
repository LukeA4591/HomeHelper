package nz.ac.canterbury.seng302.homehelper.model.chat.fragment;

public class ChatMessageFragmentText implements ChatMessageFragment {

    private final String text;

    public ChatMessageFragmentText(String text) {
        this.text = text;
    }

    @Override
    public ChatMessageFragmentType getType() {
        return ChatMessageFragmentType.TEXT;
    }

    public String getText() {
        return text;
    }

    @Override
    public String toString() {
        return text;
    }
}
