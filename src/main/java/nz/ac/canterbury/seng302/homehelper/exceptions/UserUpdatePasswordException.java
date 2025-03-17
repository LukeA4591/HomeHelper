package nz.ac.canterbury.seng302.homehelper.exceptions;

public class UserUpdatePasswordException extends RuntimeException {
    private final String oldPasswordError;
    private final String newPasswordError;
    private final String retypedNewPasswordError;

    public UserUpdatePasswordException(String oldPasswordError, String newPasswordError, String retypedNewPasswordError) {
        this.oldPasswordError = oldPasswordError;
        this.newPasswordError = newPasswordError;
        this.retypedNewPasswordError = retypedNewPasswordError;
    }

    public String getOldPasswordError() {
        return oldPasswordError;
    }

    public String getNewPasswordError() {
        return newPasswordError;
    }

    public String getRetypedNewPasswordError() {
        return retypedNewPasswordError;
    }

    public static UserUpdatePasswordException createOldPasswordError(String oldPasswordError) {
        return new UserUpdatePasswordException(oldPasswordError, null, null);
    }

    public static UserUpdatePasswordException createNewPasswordError(String newPasswordError) {
        return new UserUpdatePasswordException(null, newPasswordError, null);
    }

    public static UserUpdatePasswordException createRetypedNewPasswordError(String retypedNewPasswordError) {
        return new UserUpdatePasswordException(null, null, retypedNewPasswordError);
    }
}
