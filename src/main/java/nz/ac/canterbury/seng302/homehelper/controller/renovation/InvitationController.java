package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.exceptions.InvitationException;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
import nz.ac.canterbury.seng302.homehelper.validation.InvitationValidation;
import org.springframework.http.HttpMethod;
import org.springframework.ui.Model;
import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.Invitation;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.service.InvitationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class InvitationController {

    private final Logger logger = LoggerFactory.getLogger(InvitationController.class);
    private final InvitationService invitationService;
    private final RenovationService renovationService;
    private final UserService userService;

    @Autowired
    public InvitationController(InvitationService invitationService, RenovationService renovationService, UserService userService) {
        this.invitationService = invitationService;
        this.renovationService = renovationService;
        this.userService = userService;
    }

    /**
     * Post mapping request for inviting users to a renovation
     *
     * @param id renovation id
     * @param invitees list of emails from invitees
     * @param model the model
     * @return returns the individual renovation page
     */
    @PostMapping("/myRenovations/{id}/invite")
    public String inviteMembersToRenovation(@PathVariable String id,
                                            @RequestParam(name = "invitees[]", required = false) ArrayList<String> invitees,
                                            Model model, HttpServletRequest request) throws NoResourceFoundException {

        User user = UserUtil.getUserFromHttpServletRequest(userService, request);
        Renovation renovation = renovationService.getRenovation(Long.parseLong(id))
                .orElseThrow(() -> new NoResourceFoundException(HttpMethod.GET, "Renovation not found"));

        if (!renovation.getOwner().equals(user)) {
            logger.error("User {} invite users to {} without permission", user.getId(), renovation.getId());
            throw new NoResourceFoundException(HttpMethod.GET, "Renovation not found");
        }

        logger.info("Invitees {}", invitees);

        try {
            // Send invites
            invitationService.validateInvitationData(invitees, renovation);
            for (String email : invitees) {
                Invitation invitation = invitationService.createInvite(email, renovation);
                invitationService.sendInvitationEmail(invitation);
            }
            model.addAttribute("renovation", renovation);
            return "redirect:/myRenovations/" + id;
        } catch (InvitationException e) {
            // One or more validation errors occurred
            model.addAttribute("renovation", renovation);
            if (e.getMessages().contains(InvitationValidation.USER_LIST_EMPTY_ERROR)) {
                model.addAttribute("invitationErrorMessage", InvitationValidation.USER_LIST_EMPTY_ERROR);
            }
            // Frontend already handles input errors so these are just for safety on backend
            // Don't need to display to the user at this point
            return "pages/renovation/individualRenovationPage";
        }
    }

}
