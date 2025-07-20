package nz.ac.canterbury.seng302.homehelper.controller.rest_controller;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.model.PublicUserDetails;
import nz.ac.canterbury.seng302.homehelper.service.InvitationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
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

    private final UserService userService;
    private final InvitationService invitationService;

    @Autowired
    public InvitationAutoCompleteController(UserService userService, InvitationService invitationService) {
        this.userService = userService;
        this.invitationService = invitationService;
    }

    /**
     * Handles get requests for getting user autocompletion suggestions.
     *
     * @param search the name input to match for.
     * @return a list of public user details matching the search criteria.
     */
    @GetMapping("/invitation/user-matching")
    public List<PublicUserDetails> getInvitationNames(
            @RequestParam(required = false, defaultValue = "") String search,
            HttpServletRequest request
    ) {
        User user = UserUtil.getUserFromHttpServletRequest(userService, request);
        String normalisedSearch = search.trim().toLowerCase();
        return invitationService.findUserAutoCompletionMatches(user, normalisedSearch);
    }
}
