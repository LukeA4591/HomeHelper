package nz.ac.canterbury.seng302.homehelper.controller.renovation;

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
     * @param email
     * @param renovation
     * @param model
     * @param request
     * @return
     */
    @PostMapping("/submitInvitation")
    public String submitInvitation(@RequestParam("invitee") String email,
                                   @RequestParam("renovation") Renovation renovation,
                                   Model model, HttpServletRequest request) {
        // TODO: this
        // Update request params with whatever; needs frontend branch
        // Should be able to send multiple invites at once I think
        // Do validation on submitted data; need stuff from validation branch

        // Create invite:
        Invitation invitation = invitationService.createInvite(email, renovation);
        // Send email:
        invitationService.sendInvitationEmail(invitation);
        model.addAttribute("renovation", renovation);
        return "pages/renovation/individualRenovationPage";
    }

}
