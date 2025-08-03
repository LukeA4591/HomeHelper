package nz.ac.canterbury.seng302.homehelper.entity;


import jakarta.persistence.*;


import java.util.UUID;


/**
 * Entity representing an invitation token for inviting users to a renovation. Each token is associated with a specific
 * user and renovation
 */
@Entity
public class Invitation {


    /**
     * Unique identifier for the invitation token, automatically generated as a UUID.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;


    /**
     * The user being invited to the renovation, if they exist
     */
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    /**
     * Store invitee's email only if they do not have an account already
     */
    @Column
    private String email;

    /**
     * The renovation the user is being invited to
     */
    @ManyToOne
    @JoinColumn(name = "renovation_id", nullable = false)
    private Renovation renovation;


    /**
     * Whether the invitation has been responded to by the invitee
     */
    @Column
    private boolean resolved;


    /**
     * JPA Constructor
     */
    public Invitation() {


    }


    /**
     * Constructs an Invitation with a specified User and Renovation.
     * Use if the invite recipient already has an account.
     *
     * @param user          User being invited
     * @param renovation    Renovation the User is invited to
     */
    public Invitation(User user, Renovation renovation) {
        this.user = user;
        this.renovation = renovation;
        this.resolved = false;
        this.email = user.getEmail();
    }

    /**
     * Constructs an Invitation with a specified email and Renovation.
     * Use if there is no User registered to the invitee's email address.
     *
     * @param email         Invitee's email
     * @param renovation    Renovation the recipient is invited to
     */
    public Invitation(String email, Renovation renovation) {
        this.email = email;
        this.renovation = renovation;
        this.resolved = false;
    }


    /**
     * Gets the unique identifier of the token
     *
     * @return the UUID of the token
     */
    public UUID getId() {
        return id;
    }


    /**
     * Sets the unique identifier of the token
     *
     * @param id the UUID of the token
     */
    public void setId(UUID id) {
        this.id = id;
    }


    /**
     * Gets the user being invited
     *
     * @return the user linked to the token
     */
    public User getUser() {
        return user;
    }

    /**
     * Sets the user being invited
     *
     * @param user the user to link to the token
     */
    public void setUser(User user) {
        this.user = user;
    }

    /**
     * Set email address if recipient does not have an account.
     * @param email     Email address string
     */
    public void setEmail(String email) { this.email = email; }

    /**
     * Get email address if recipient does not have an account.
     * @return          Email address string
     */
    public String getEmail() { return email; }

    /**
     * Gets the renovation the user is invited to
     *
     * @return the renovation linked to the token
     */
    public Renovation getRenovation() {
        return renovation;
    }


    /**
     * Sets the renovation that the user will be invited to
     *
     * @param renovation the renovation that the user will be invited to
     */
    public void setRenovation(Renovation renovation) {
        this.renovation = renovation;
    }

    /**
     * Checks if the invite is resolved
     *
     * @return true if resolved, false if not
     */
    public boolean isResolved() {
        return resolved;
    }


    /**
     * Sets the state of the invite
     *
     * @param resolved if the invite is resolved or not
     */
    public void setResolved(boolean resolved) {
        this.resolved = resolved;
    }

}
