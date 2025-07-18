package nz.ac.canterbury.seng302.homehelper.validation;

import nz.ac.canterbury.seng302.homehelper.entity.User;

import java.util.ArrayList;
import java.util.Objects;

public class InviteValidation {

    public static final String DUPLICATE_INVITE_ERROR = " has already been selected.";

    public String checkForDuplicates(ArrayList<User> currentUsers, User newUser) {
        for (User user : currentUsers) {
            if (Objects.equals(user.getId(), newUser.getId())) {
                return user.getEmail() + DUPLICATE_INVITE_ERROR;
            }
        }
        return "";
    }



}
