package nz.ac.canterbury.seng302.homehelper.service;


import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.validation.UserValidation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * Service class for handling invitations.
 */
@Service
public class InvitationService {


    private final EmailService emailService;


    private final UserService userService;


    private final RenovationService renovationService;

    // This repo exists on another branch, need to add this back later
    // private final InvitationRepository invitationRepository;


    /**
     * Constructs a new InvitationService
     *
     * @param emailService The service responsible for sending emails.
     * @param userService The service for user-related operations.
     * @param renovationService The service for renovation-related operations.
     */
    @Autowired
    public InvitationService(EmailService emailService, UserService userService, RenovationService renovationService) {
        this.emailService = emailService;
        this.userService = userService;
        this.renovationService = renovationService;
    }


    /**
     * Sends a password reset email to the specified email address.
     *
     * @param email the email of the user requesting the password reset.
     * @throws IllegalArgumentException If the email format is invalid.
     */
    public void sendInvitationEmail(String email) {
        String emailValidationError = UserValidation.validateEmailFormat(email);
        if (!emailValidationError.isEmpty()) {
            throw new IllegalArgumentException(emailValidationError);
        }


        User user = userService.findUserByEmail(email);
        if (user == null) {
            return;
        }

        emailService.sendInvitationMail(user);
    }
}
