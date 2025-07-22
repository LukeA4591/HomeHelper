package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import nz.ac.canterbury.seng302.homehelper.exceptions.InvitationException;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.validation.InvitationValidation;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class InvitationController {

    private final Logger logger = LoggerFactory.getLogger(InvitationController.class);
    private final InvitationService invitationService;
    private final RenovationService renovationService;

    @Autowired
    public InvitationController(InvitationService invitationService, RenovationService renovationService) {
        this.invitationService = invitationService;
        this.renovationService = renovationService;
    }

    @PostMapping("/myRenovations/{id}/invite")
    public String inviteMembersToRenovation(@PathVariable String id,
                                            @RequestParam(name = "invitees[]", required = false) ArrayList<String> invitees,
                                            Model model) {

        Optional<Renovation> renoOptional = renovationService.getRenovation(Long.parseLong(id));
        if (renoOptional.isEmpty()) {
            logger.info("GET /notFound");
            return "pages/notFoundPage";
        }
        Renovation renovation = renoOptional.get();

        logger.info("Invitees {}", invitees);

        try {
            // Perform validation
            invitationService.validateInvitationData(invitees, renovation);

            // Send invites
            for (String email : invitees) {
                // Create invite:
                Invitation invitation = invitationService.createInvite(email, renovation);
                // Send email:
                invitationService.sendInvitationEmail(invitation);
            }
            model.addAttribute("renovation", renovation);
            return "redirect:/myRenovations/" + id;
        } catch (InvitationException e) {
            // One or more validation errors occurred
            // TODO: populate error messages on page if necessary?
            model.addAttribute("renovation", renovation);
            if (e.getMessages().contains(InvitationValidation.USER_LIST_EMPTY_ERROR)) {
                model.addAttribute("invitationErrorMessage", InvitationValidation.USER_LIST_EMPTY_ERROR);
            }
            return "pages/renovation/individualRenovationPage";
        }
    }

}
