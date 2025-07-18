package nz.ac.canterbury.seng302.homehelper.validation;

import nz.ac.canterbury.seng302.homehelper.entity.User;

import java.util.ArrayList;
import java.util.Objects;

public class InviteValidation {

    public static final String DUPLICATE_INVITE_ERROR = " has already been selected.";
    public static final String SELF_INVITE_ERROR = "You cannot invite yourself.";

    /**
     * Check the current list of users to invite and make sure the latest addition is not already there.
     * @param currentUsers      Current list of users to invite.
     * @param newUser           Next user to be added.
     * @return                  Empty string if user is not already in list, otherwise error message.
     */
    public String checkForDuplicates(ArrayList<User> currentUsers, User newUser) {
        for (User user : currentUsers) {
            if (Objects.equals(user.getId(), newUser.getId())) {
                return user.getEmail() + DUPLICATE_INVITE_ERROR;
            }
        }
        return "";
    }

    /**
     * Check to ensure the current user is not in the invite list.
     * @param inviteUsers       List of users to be invited.
     * @param currentUser       Current user.
     * @return                  Empty string if user is not in the list, otherwise error message.
     */
    public String checkForSelf(ArrayList<User> inviteUsers, User currentUser) {
        for (User user : inviteUsers) {
            if (Objects.equals(user.getId(), currentUser.getId())) {
                return user.getEmail() + SELF_INVITE_ERROR;
            }
        }
        return "";
    }

}
