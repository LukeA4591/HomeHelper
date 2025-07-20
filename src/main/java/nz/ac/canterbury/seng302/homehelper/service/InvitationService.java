package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;

import nz.ac.canterbury.seng302.homehelper.entity.Invitation;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.model.PublicUserDetails;
import nz.ac.canterbury.seng302.homehelper.model.PublicUserDetailsInvitation;
import nz.ac.canterbury.seng302.homehelper.repository.InvitationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationMemberRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import nz.ac.canterbury.seng302.homehelper.validation.UserValidation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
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
    public List<PublicUserDetailsInvitation> findUserAutoCompletionMatches(User user, Renovation renovation, String input) {
        Set<Long> memberIds = renovation.getMembers()
                .stream()
                .map(u -> u.getUser().getId())
                .collect(Collectors.toSet());
        List<Invitation> invitations = findInvitesByRenovation(renovation);

        List<PublicUserDetailsInvitation> memberDetails = renovationMemberRepository.findCollaboratorsInRenovations(user, input)
                .stream()
                .map(u -> new PublicUserDetailsInvitation(u, memberIds.contains(u.getId()), false))
                .toList();
        List<PublicUserDetailsInvitation> invitationDetails = invitations.stream()
                        .map(invitation -> {
                            User invitedUser = invitation.getUser();
                            if (invitedUser != null) {
                                return new PublicUserDetailsInvitation(invitedUser, false, true);
                            }

                            // attempt to resolve user by email (in case they registered later)
                            String email = invitation.getEmail();
                            User resolvedUser = userService.findUserByEmail(email);

                            if (resolvedUser != null) {
                                return new PublicUserDetailsInvitation(resolvedUser, false, true);
                            }
                            return new PublicUserDetailsInvitation(-1, "", "", invitation.getEmail(), false, true);
                        })
                .toList();

        List<PublicUserDetailsInvitation> combined = new LinkedList<>();
        combined.addAll(memberDetails);
        combined.addAll(invitationDetails);

        logger.info("Found {} users that user with ID {} has collabrated with", combined.size(), user.getId());
        return combined;
    }

    /**
     * Finds a list of Invites for the specified Renovation.
     * @param reno      Renovation
     * @return          Invitation list
     */
    public List<Invitation> findInvitesByRenovation(Renovation reno) {
        List<Invitation> invites = invitationRepository.findByRenovation(reno);
        logger.info("Found {} invites for renovation {}", invites.size(), reno.getId());
        return invites;
    }

    /**
     * Create a new Invitation between the specified User and Renovation.
     * @param user      User
     * @param reno      Renovation
     * @return          New Invitation
     */
    public Invitation createInvite(User user, Renovation reno) {
        return new Invitation(user, reno);
    }

}
