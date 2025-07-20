package nz.ac.canterbury.seng302.homehelper.model;

import nz.ac.canterbury.seng302.homehelper.entity.User;

import java.util.Objects;

public class PublicUserDetailsInvitation extends PublicUserDetails{
    private final boolean member;
    private final boolean invited;

    public PublicUserDetailsInvitation(User user, boolean member, boolean invited) {
        super(user);
        this.member = member;
        this.invited = invited;
    }

    public PublicUserDetailsInvitation(long id, String firstName, String lastName, String email, boolean member, boolean invited) {
        super(id, firstName, lastName, email);
        this.member = member;
        this.invited = invited;
    }

    public boolean isMember() {
        return member;
    }

    public boolean isInvited() {
        return invited;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof PublicUserDetailsInvitation that)) return false;
        if (!super.equals(o)) return false;
        return member == that.member && invited == that.invited;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), member, invited);
    }

    @Override
    public String toString() {
        return "PublicUserDetailsInvitation{" +
                "isMember=" + member +
                ", isInvited=" + invited +
                "} " + super.toString();
    }
}
