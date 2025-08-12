package nz.ac.canterbury.seng302.homehelper.model;


import nz.ac.canterbury.seng302.homehelper.entity.User;

/**
 * Represents the only details needed for a chat message to prevent revealing sensitive information
 */
public class ChatUserDetails {
    private final String firstName;
    private final String lastName;
    private final String image;
    private final Long id;

    /**
     * Constructs a new ChatUserDetails from a User entity.
     *
     * @param user the user entity to extract the chat user details from
     */
    public ChatUserDetails(User user) {
        this(user.getFname(), user.getLname(), user.getImage(), user.getId());
    }

    /**
     * Constructs a new ChatUserDetails with the provided user information
     *
     * @param firstName the users first name
     * @param lastName the users last name
     * @param image the user profile image
     */
    public ChatUserDetails(String firstName, String lastName, String image, Long id) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.image = image;
        this.id = id;
    }

    public String getFirstName() {return firstName;}

    public String getLastName() {return lastName;}

    public String getImage() {return image;}

    public Long getId() {return id;}
}
