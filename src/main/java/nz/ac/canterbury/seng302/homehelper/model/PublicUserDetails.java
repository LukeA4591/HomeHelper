package nz.ac.canterbury.seng302.homehelper.model;

import nz.ac.canterbury.seng302.homehelper.entity.User;

/**
 * Represents the public details of a user that can be shared or displayed without revealing
 * sensitive information.
 */
public class PublicUserDetails {
    private final long id;
    private final String firstName;
    private final String lastName;

    public PublicUserDetails(User user) {
        this(user.getId(), user.getFname(), user.getLname());
    }

    public PublicUserDetails(long id, String firstName, String lastName) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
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
}
