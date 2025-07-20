package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.model.PublicUserDetails;
import nz.ac.canterbury.seng302.homehelper.model.PublicUserDetailsInvitation;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationMemberRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service responsible for handling invitation related operations.
 */
@Service
public class InvitationService {

    private final Logger logger = LoggerFactory.getLogger(InvitationService.class);
    private final RenovationMemberRepository renovationMemberRepository;

    @Autowired
    public InvitationService(RenovationMemberRepository renovationMemberRepository) {
        this.renovationMemberRepository = renovationMemberRepository;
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
        System.out.println("memberIds=" + memberIds.size());
        memberIds.forEach(m -> System.out.println(" - memberId=" + m));
        List<PublicUserDetailsInvitation> users = renovationMemberRepository.findCollaboratorsInRenovations(user, input)
                .stream()
                .peek(u -> System.out.println("loop u id=" + u.getId() + " is in memberIds=" + memberIds.contains(u.getId())))
                .map(u -> new PublicUserDetailsInvitation(u, memberIds.contains(u.getId()), false))
                .toList();

        logger.info("Found {} users that user with ID {} has collabrated with", users.size(), user.getId());
        return users;
    }
}
