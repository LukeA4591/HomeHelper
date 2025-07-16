package nz.ac.canterbury.seng302.homehelper.controller.rest_controller;

import nz.ac.canterbury.seng302.homehelper.model.PublicUserDetails;
import nz.ac.canterbury.seng302.homehelper.service.InvitationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Rest controller that handles invitation username auto-completion requests. Provides an
 * endpoint to return a list of user suggestions based on the search input.
 */
@RestController
public class InvitationAutoCompleteController {

    private final InvitationService invitationService;

    @Autowired
    public InvitationAutoCompleteController(InvitationService invitationService) {
        this.invitationService = invitationService;
    }

    /**
     * Handles get requests for getting user autocompletion suggestions.
     *
     * @param search the name input to match for.
     * @return a list
     */
    @GetMapping("/invitation/user-matching")
    public List<PublicUserDetails> getInvitationNames(
            @RequestParam String search
    ) {
        return invitationService.findUserAutoCompletionMatches(search);
    }
}
