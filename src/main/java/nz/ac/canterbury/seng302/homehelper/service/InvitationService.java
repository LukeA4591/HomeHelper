package nz.ac.canterbury.seng302.homehelper.service;


import nz.ac.canterbury.seng302.homehelper.entity.*;

import nz.ac.canterbury.seng302.homehelper.entity.Invitation;
import nz.ac.canterbury.seng302.homehelper.exceptions.InvitationException;
import nz.ac.canterbury.seng302.homehelper.model.PublicUserDetails;
import nz.ac.canterbury.seng302.homehelper.model.PublicUserDetailsRenovation;
import nz.ac.canterbury.seng302.homehelper.repository.InvitationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationMemberRepository;
import nz.ac.canterbury.seng302.homehelper.validation.InvitationValidation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import nz.ac.canterbury.seng302.homehelper.validation.UserValidation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service responsible for handling invitation related operations.
 */
@Service
public class InvitationService {

    private final Logger logger = LoggerFactory.getLogger(InvitationService.class);

    private final EmailService emailService;
    private final UserService userService;
    private final InvitationRepository invitationRepository;
    private final RenovationMemberRepository renovationMemberRepository;

    @Autowired
    public InvitationService(EmailService emailService, UserService userService,
                             RenovationMemberRepository renovationMemberRepository, InvitationRepository invitationRepository) {
        this.emailService = emailService;
        this.userService = userService;
        this.renovationMemberRepository = renovationMemberRepository;
        this.invitationRepository = invitationRepository;
    }

    /**
     * Send an email informing recipient about the provided Invitation.
     * Probably redundant, consider removing.
     *
     * @param invitation Invitation object
     */
    public void sendInvitationEmail(Invitation invitation) {
        emailService.sendInvitationMail(invitation);
    }

    /**
     * Finds a list of public user detail suggestions where the users name or email matches the provided
     * input. Only users that the searching user has collaborated with will be considered in the result.
     *
     * @param input the input to find autocompletion matches for.
     * @return a list of public user details to show as autocompletion.
     */
    public List<PublicUserDetails> findUserAutoCompletionMatches(User user, String input) {
        List<PublicUserDetails> users = renovationMemberRepository.findCollaboratorsInRenovations(user, input)
                .stream()
                .map(PublicUserDetails::new)
                .toList();
        logger.info("Found {} users that user with ID {} has collabrated with", users.size(), user.getId());
        return users;
    }

    /**
     * Finds a list of public user detail suggestions where the users name or email matches the provided
     * input. Only users that the searching user has collaborated with will be considered in the result. The returned
     * objects include information about if the user is in the provided renovation or has is currently invited.
     *
     * @param input the input to find autocompletion matches for.
     * @return a list of public user details to show as autocompletion.
     */
    public List<PublicUserDetailsRenovation> findUserAutoCompletionMatches(User user, Renovation renovation, String input) {
        Set<Long> memberIds = renovation.getMembers()
                .stream()
                .map(u -> u.getUser().getId())
                .collect(Collectors.toSet());
        List<Invitation> invitations = findInvitesByRenovation(renovation);

        List<PublicUserDetailsRenovation> memberDetails = renovationMemberRepository.findCollaboratorsInRenovations(user, input)
                .stream()
                .map(u -> new PublicUserDetailsRenovation(u, memberIds.contains(u.getId()), false))
                .toList();
        List<PublicUserDetailsRenovation> invitationDetails = invitations.stream()
                .map(invitation -> {
                    User invitedUser = invitation.getUser();
                    if (invitedUser != null) {
                        return new PublicUserDetailsRenovation(invitedUser, false, true);
                    }

                    // attempt to resolve user by email (in case they registered later)
                    String email = invitation.getEmail();
                    User resolvedUser = userService.findUserByEmail(email);

                    if (resolvedUser != null) {
                        return new PublicUserDetailsRenovation(resolvedUser, false, true);
                    }
                    return new PublicUserDetailsRenovation(-1, "", "", invitation.getEmail(), false, true);
                })
                .toList();

        List<PublicUserDetailsRenovation> combined = new LinkedList<>();
        combined.addAll(memberDetails);
        combined.addAll(invitationDetails);

        logger.info("Found {} users that user with ID {} has collabrated with", combined.size(), user.getId());
        return combined;
    }

    /**
     * Finds an Invitation for the given User and Renovation if it exists.
     *
     * @param user User
     * @param reno Renovation
     * @return Invite
     */
    public Optional<Invitation> findByRenovationAndUser(User user, Renovation reno) {
        Optional<Invitation> invite = invitationRepository.findByRenovationAndUser(reno, user);
        if (invite.isEmpty()) {
            logger.info("Invite for user {} {} and renovation {} not found", user.getFname(), user.getLname(), reno.getId());
        } else {
            logger.info("Found invite for user {} {} for renovation {}", user.getFname(), user.getLname(), reno.getId());
        }
        return invite;
    }

    /**
     * Finds a list of Invitations for the specified Renovation.
     *
     * @param reno Renovation
     * @return Invitation list
     */
    public List<Invitation> findInvitesByRenovation(Renovation reno) {
        List<Invitation> invites = invitationRepository.findByRenovation(reno);
        logger.info("Found {} invites for renovation {}", invites.size(), reno.getId());
        return invites;
    }

    /**
     * Finds a list of Invitations for the specified User.
     *
     * @param user User
     * @return Invitation list
     */
    public List<Invitation> findInvitesByUser(User user) {
        List<Invitation> invites = invitationRepository.findByUser(user);
        logger.info("Found {} invites for user {} {}", invites.size(), user.getFname(), user.getLname());
        return invites;
    }

    /**
     * Finds a list of Invitations for the specified email address.
     *
     * @param email Email address
     * @return Invitation list
     */
    public List<Invitation> findInvitesByEmail(String email) {
        List<Invitation> invites = invitationRepository.findByEmail(email);
        logger.info("Found {} invites for email {}", invites.size(), email);
        return invites;
    }

    /**
     * Create a new Invitation for the specified Renovation.
     * The User with the given email will be invited if they exist, otherwise an invitation is sent to the unregistered email.
     *
     * @param email Email to send invite to; user with this email may or may not exist
     * @param reno  Renovation to invite the recipient to
     * @return New Invitation object
     */
    public Invitation createInvite(String email, Renovation reno) throws IllegalArgumentException {
        String emailValidationError = UserValidation.validateEmailFormat(email);
        if (!emailValidationError.isEmpty()) {
            throw new IllegalArgumentException(emailValidationError);
        }
        User user = userService.findUserByEmail(email);
        Invitation invite;
        if (user == null) {
            // User does not exist; create an Invitation that stores the invitee's email instead
            logger.info("Creating invite for unregistered email {} and renovation {}", email, reno.getId());
            invite = new Invitation(email, reno);
            invitationRepository.save(invite);
        } else {
            // User exists; create an Invitation that stores their User object
            logger.info("Creating invite for user {} {} and renovation {}", user.getFname(), user.getLname(), reno.getId());
            invite = new Invitation(user, reno);
            invitationRepository.save(invite);
        }
        return invite;
    }

    /**
     * Perform all Invitation validation steps on supplied information.
     * @param emails        List of emails to invite
     * @param renovation    Renovation to invite to
     */
    public void validateInvitationData(ArrayList<String> emails, Renovation renovation) {
        // TODO: how do we make this less wildly inefficient
        InvitationException exception = new InvitationException();
        boolean valid = true;

        // Check list is nonempty
        String listEmptyError = InvitationValidation.checkUsers(emails);
        if (!listEmptyError.isEmpty()) {
            valid = false;
            exception.addEmail("");
            exception.addMessage(listEmptyError);
        }

        // Check all emails are in a valid format
        for (String email : emails) {
            String emailValidationError = UserValidation.validateEmailFormat(email);
            if (!emailValidationError.isEmpty()) {
                valid = false;
                exception.addEmail(email);
                exception.addMessage(emailValidationError);
            }
        }

        // Check Renovation owner's email is not in list
        User owner = renovation.getOwner();
        String ownerEmailError = InvitationValidation.checkSelf(emails, owner);
        if (!ownerEmailError.isEmpty()) {
            valid = false;
            exception.addEmail(owner.getEmail());
            exception.addMessage(ownerEmailError);
        }

        // Check there are no duplicates in list
        for (String email : emails) {
            String duplicateUserError = InvitationValidation.checkDuplicates(emails, email);
            if (!duplicateUserError.isEmpty()) {
                valid = false;
                exception.addEmail(email);
                exception.addMessage(duplicateUserError);
            }
        }

        // Check no one has been invited to this Reno already
        for (String email : emails) {
            String userAlreadyInvitedError = InvitationValidation.checkEmail(invitationRepository.findByRenovation(renovation), email);
            if (!userAlreadyInvitedError.isEmpty()) {
                valid = false;
                exception.addEmail(email);
                exception.addMessage(userAlreadyInvitedError);
            }
        }

        // Check emails are not already members of this Reno
        for (String email : emails) {
            for (RenovationMember member : renovation.getMembers()) {
                if (member.getUser().getEmail().equals(email)) {
                    valid = false;
                    exception.addEmail(email);
                    exception.addMessage(member.getUser().getEmail() + " is already a member of this renovation.");
                    // TODO: extract this to InviteValidation
                }
            }
        }

        // If errors occurred:
        if (!valid) {
            throw exception;
        }
        //Otherwise everything is valid
    }

}
