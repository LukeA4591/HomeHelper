package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.validation.UserValidation;
import org.springframework.stereotype.Service;

/**
 * Service class responsible for handling password reset functionality
 */
@Service
public class ResetPasswordService {

    /**
     * Sends a password reset email to the specified email address.
     *
     * @param email the email of the user requesting the password reset.
     */
    public void sendResetPassword(String email) {
        String emailValidationError = UserValidation.validateEmailFormat(email);
        if (!emailValidationError.isEmpty()) {
            throw new IllegalArgumentException(emailValidationError);
        }
        // need the refactored user reno service to validate email
    }

    /**
     * Reset's the users password using a valid reset token.
     *
     * @param token the password reset token used to authenticate the request.
     * @param password the new password chosen by the user.
     * @param confirmedPassword the confirmation of the new password chosen by the user.
     */
    public void resetPassword(String token, String password, String confirmedPassword) {
        // need the refactored user reno service to validate passwords
    }
}
