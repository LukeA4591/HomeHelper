package nz.ac.canterbury.seng302.homehelper.model;

import nz.ac.canterbury.seng302.homehelper.entity.User;

import java.util.Objects;

/**
 * Represents the public details of a user that can be shared or displayed without revealing
 * sensitive information.
 */
public class PublicUserDetails {
    private final long id;
    private final String firstName;
    private final String lastName;
    private final String email;

    /**
     * Constructs a new PublicUserDetails from a User entity.
     *
     * @param user the user entity to extract public details from.
     */
    public PublicUserDetails(User user) {
        this(user.getId(), user.getFname(), user.getLname(), user.getEmail());
    }

    /**
     * Constructs a new PublicUserDetails with the provided user information.
     *
     * @param id        the user's unique ID
     * @param firstName the user's first name
     * @param lastName  the user's last name
     * @param email     the user's email address
     */
    public PublicUserDetails(long id, String firstName, String lastName, String email) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    public long getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof PublicUserDetails that)) return false;
        return id == that.id && Objects.equals(firstName, that.firstName) && Objects.equals(lastName, that.lastName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, firstName, lastName);
    }

    @Override
    public String toString() {
        return "PublicUserDetails{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                '}';
    }
}
