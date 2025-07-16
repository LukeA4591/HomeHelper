package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.model.PublicUserDetails;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service responsible for handling invitation related operations.
 */
@Service
public class InvitationService {

    /**
     * Finds a list of public user detail suggestions where the users name or email matches the provided
     * input. Only users that the searching user has collaborated with will be considered in the result.
     * @param input the input to find autocompletion matches for.
     * @return a list of public user details to show as autocompletion.
     */
    public List<PublicUserDetails> findUserAutoCompletionMatches(String input) {
        return List.of();
    }
}
