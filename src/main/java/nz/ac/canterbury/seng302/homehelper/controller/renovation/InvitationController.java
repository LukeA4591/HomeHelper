package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import nz.ac.canterbury.seng302.homehelper.exceptions.InvitationException;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;

@Controller
public class InvitationController {

    private final Logger logger = LoggerFactory.getLogger(InvitationController.class);
    private final InvitationService invitationService;

    @Autowired
    public InvitationController(InvitationService invitationService) {
        this.invitationService = invitationService;
    }

    /**
     * Submit invitations for new Renovation members and send appropriate emails.
     * @param emails            List of email addresses to invite
     * @param renovation        Renovation to invite to
     * @param model             Model
     * @param request           HttpServletRequest
     * @return                  Relevant Thymeleaf template
     */
    @PostMapping("/submitInvitation")
    public String submitInvitation(@RequestParam("invitee") ArrayList<String> emails,
                                   @RequestParam("renovation") Renovation renovation,
                                   Model model, HttpServletRequest request) {
        // TODO: Update request params with whatever; needs frontend branch
        //       Should be able to send multiple invites at once I think

        try {
            // Perform validation
            invitationService.validateInvitationData(emails, renovation);

            // Send invites
            for (String email : emails) {
                // Create invite:
                Invitation invitation = invitationService.createInvite(email, renovation);
                // Send email:
                invitationService.sendInvitationEmail(invitation);
            }
            model.addAttribute("renovation", renovation);
            return "redirect:/myRenovations/" + renovation.getId();
        } catch (InvitationException e) {
            // One or more validation errors occurred
            // TODO: populate error messages on page if necessary?
            model.addAttribute("renovation", renovation);
            return "pages/renovation/individualRenovationPage";
        }
    }

}
