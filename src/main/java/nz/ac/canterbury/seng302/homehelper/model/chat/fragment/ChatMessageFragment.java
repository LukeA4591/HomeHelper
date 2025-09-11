package nz.ac.canterbury.seng302.homehelper.model.chat.fragment;

/**
 * Represents a fragment of a chat message.
 */
public interface ChatMessageFragment {

    /**
     * Returns the type of this fragment.
     *
     * @return the fragment type
     */
    ChatMessageFragmentType getType();

    /**
     * Returns the text of the fragment to display.
     *
     * @return the text to display
     */
    String getText();
}
