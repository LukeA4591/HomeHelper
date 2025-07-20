package nz.ac.canterbury.seng302.homehelper.model;

import nz.ac.canterbury.seng302.homehelper.entity.User;

public class PublicUserDetailsInvitation extends PublicUserDetails{
    private final boolean isMember;
    private final boolean isInvited;

    public PublicUserDetailsInvitation(User user, boolean isMember, boolean isInvited) {
        super(user);
        this.isMember = isMember;
        this.isInvited = isInvited;
    }

    public PublicUserDetailsInvitation(long id, String firstName, String lastName, String email, boolean isMember, boolean isInvited) {
        super(id, firstName, lastName, email);
        this.isMember = isMember;
        this.isInvited = isInvited;
    }

    public boolean isMember() {
        return isMember;
    }

    public boolean isInvited() {
        return isInvited;
    }
}
