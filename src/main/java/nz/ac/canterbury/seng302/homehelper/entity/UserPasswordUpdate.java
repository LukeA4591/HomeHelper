package nz.ac.canterbury.seng302.homehelper.entity;

/**
 * Represents a user's password update request containing the old password, new password, and the retyped
 * new password. This class is used as a model attribute in Thymeleaf templates to bind to the form.
 */
public class UserPasswordUpdate {
    private String oldPassword;
    private String newPassword;
    private String retypedNewPassword;

    /**
     * Gets the current password of the user.
     *
     * @return the old password
     */
    public String getOldPassword() {
        return oldPassword;
    }

    /**
     * Gets the new password that the user wants to set.
     *
     * @return the new password
     */
    public String getNewPassword() {
        return newPassword;
    }

    /**
     * Gets the retyped new password to confirm the user's input.
     *
     * @return the retyped new password
     */
    public String getRetypedNewPassword() {
        return retypedNewPassword;
    }
}
