package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Invitation;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.model.PublicUserDetailsRenovation;
import nz.ac.canterbury.seng302.homehelper.repository.InvitationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationMemberRepository;
import nz.ac.canterbury.seng302.homehelper.validation.UserValidation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
     * Finds a list of public user detail suggestions based on a user's past collaboration history
     * and existing invitations for a specific renovation. The resulting list contains unique users or invitees
     * whose email matches the given input. Each user detail object includes metadata indicating whether the
     * user is already a member of the renovation or has been invited to it.
     *
     * @param user       the user performing the search.
     * @param renovation the renovation for which collaborators/invitees are being queried.
     * @param input      the partial email to autocomplete against.
     * @return a list of distinct public user details matching the input, including membership/invitation status.
     */
    public List<PublicUserDetailsRenovation> findUserAutoCompletionMatches(User user, Renovation renovation, String input) {
        Set<Long> memberIds = renovation.getMembers().stream()
                .map(u -> u.getUser().getId())
                .collect(Collectors.toSet());
        List<Invitation> invitations = invitationRepository.findByRenovationOwner(user, input);
        List<PublicUserDetailsRenovation> memberDetails = getMemberDetails(renovation, user, input, memberIds);
        List<PublicUserDetailsRenovation> invitationDetails = getInvitationDetails(invitations);
        Map<String, PublicUserDetailsRenovation> uniqueByEmail = new LinkedHashMap<>();
        memberDetails.forEach(details -> uniqueByEmail.put(details.getEmail(), details));

        invitationDetails.forEach(details -> {
            if (details.isInvited() && details.getRenovationId() != renovation.getId()) {
                details.setInvited(false);
            }

            PublicUserDetailsRenovation existing = uniqueByEmail.get(details.getEmail());
            if (existing == null) {
                // if the email is not in uniqueByEmail yet add them
                uniqueByEmail.put(details.getEmail(), details);
                return;
            }


            // if the user is a member (already in uniqueByEmail) then disregard it (we want to keep the entry that
            // shows they are a member)
            if (existing.isMember() || existing.isKnown()) {
                return;
            }

            // if they are already marked as invited on this renovation, then disregard (they will have been invited to
            // another renovation)
            if (existing.getRenovationId() == renovation.getId() && existing.isInvited()) {
                return;
            }

            uniqueByEmail.put(details.getEmail(), details);
        });

        invitationDetails.forEach(details -> uniqueByEmail.put(details.getEmail(), details));
        logger.info("Found {} users that user with ID {} has collaborated with", uniqueByEmail.size(), user.getId());
        return new ArrayList<>(uniqueByEmail.values());
    }

    /**
     * Retrieves a list of collaborators the given user has previously worked with, filtered
     * by the provided input. Adds flags indicating whether each user is already a member
     * of the current renovation.
     *
     * @param user      the user performing the search.
     * @param input     the name or email input to match against collaborators.
     * @param memberIds a set of user IDs that are already members of the renovation.
     * @return a list of matching public user details for collaborators.
     */
    private List<PublicUserDetailsRenovation> getMemberDetails(Renovation renovation, User user, String input, Set<Long> memberIds) {
        return renovationMemberRepository.findCollaboratorsInRenovations(user, input)
                .stream()
                .map(u -> new PublicUserDetailsRenovation(u, memberIds.contains(u.getId()), false, true, renovation.getId()))
                .toList();
    }

    /**
     * Converts a list of renovation invitations into public user detail objects.
     * For each invitation:
     * - If the invite is linked to a registered user, use their details.
     * - If not, attempt to resolve the user by email.
     * - If resolution fails, return a placeholder user detail using the invitation's email.
     *
     * @param invitations the list of invitations associated with the renovation.
     * @return a list of public user details representing the invitees.
     */
    private List<PublicUserDetailsRenovation> getInvitationDetails(List<Invitation> invitations) {
        return invitations.stream()
                .map(invite -> {
                    User invitedUser = invite.getUser();
                    if (invitedUser != null) {
                        return new PublicUserDetailsRenovation(invitedUser, false, true, false, invite.getRenovation().getId());
                    }

                    String email = invite.getEmail();
                    User resolvedUser = userService.findUserByEmail(email);
                    if (resolvedUser != null) {
                        return new PublicUserDetailsRenovation(resolvedUser, false, true, false, invite.getRenovation().getId());
                    }

                    return new PublicUserDetailsRenovation(-1, "", "", email, null, false, true, false, invite.getRenovation().getId());
                })
                .toList();
    }

    /**
     * Finds a list of Invites for the specified Renovation.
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
     * Create a new Invitation between the specified User and Renovation.
     *
     * @param user User
     * @param reno Renovation
     * @return New Invitation
     */
    public Invitation createInvite(User user, Renovation reno) {
        return new Invitation(user, reno);
    }

}
