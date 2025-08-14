package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import nz.ac.canterbury.seng302.homehelper.entity.User;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.exceptions.InvitationException;
import nz.ac.canterbury.seng302.homehelper.exceptions.token.TokenExpiredException;
import nz.ac.canterbury.seng302.homehelper.exceptions.token.TokenInvalidException;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
import nz.ac.canterbury.seng302.homehelper.validation.InvitationValidation;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.service.InvitationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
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
     * @param id       renovation id
     * @param invitees list of emails from invitees
     * @param model    the model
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

    /**
     * Get mapping for accepting an invitation
     *
     *
     * @param model the model
     * @param invitationToken the unique token associated with an invitation
     * @param session the http session
     * @param request the http servlet request
     * @return
     */
    @GetMapping("/invitation")
    public String openInvitation(Model model,
                                 @RequestParam(name = "token") String invitationToken,
                                 HttpSession session, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        try {
            Invitation invitation = validateInvitationToken(invitationToken);

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            //Case: User is not logged in
            if (auth.getPrincipal().equals("anonymousUser")) {
                session.setAttribute("invitation", invitation);
                User user = userService.findUserByEmail(invitation.getEmail());
                if (user != null) {
                    return "redirect:/login?from=invitation"; // Adds attribute so login page knows if to clear session attributes or not
                } else {
                    // Page loads with email already entered
                    User newUser = new User();
                    newUser.setEmail(invitation.getEmail());
                    redirectAttributes.addFlashAttribute("user", newUser);
                    redirectAttributes.addFlashAttribute("location", new Location());
                    invitationService.markAsAcceptedPendingRegistration(invitation);
                    return "redirect:/register";
                }
            }
            //Case: User is logged in
            if (auth.isAuthenticated() && !auth.getPrincipal().equals("anonymousUser")) {
                User user = UserUtil.getUserFromHttpServletRequest(userService, request);
                if (Objects.equals(user.getEmail(), invitation.getEmail())) {
                    invitationService.acceptInvitation(invitation);
                    return "redirect:/browse"; //TODO: NEED TO REDIRECT THEM TO RENOVATION ONCE PERMISSIONS ARE IMPLEMENTED
                }
            }

        } catch (TokenExpiredException e) {
            logger.error(e.getMessage());
            return renderExpiredOrInvalidPage(model, invitationToken, true);

        } catch (TokenInvalidException e) {
            logger.error(e.getMessage());
            return renderExpiredOrInvalidPage(model, invitationToken, false);

        } catch (Exception e) {
            logger.error(e.getMessage());
            return "pages/notFoundPage";
        }
        return "pages/homePage";
    }

    /**
     * Get mapping for declining an invitation
     *
     * @param model the model
     * @param invitationToken the unique token associated with an invitation
     * @return the declined renovation page
     */
    @GetMapping("/decline-invitation")
    public String declineInvitation(Model model, @RequestParam(name = "token") String invitationToken) {
        try {
            Invitation invitation = validateInvitationToken(invitationToken);

            model.addAttribute("invitee", invitation.getEmail());
            model.addAttribute("renovationName", invitation.getRenovation().getName());
            model.addAttribute("renovationOwner", invitation.getRenovation().getOwner().getFname() + " "
                    + invitation.getRenovation().getOwner().getLname());
            invitationService.declineInvitation(invitation);

        } catch (TokenExpiredException e) {
            logger.error(e.getMessage());
            return renderExpiredOrInvalidPage(model, invitationToken, true);

        } catch (TokenInvalidException e) {
            logger.error(e.getMessage());
            return renderExpiredOrInvalidPage(model, invitationToken, false);

        } catch (Exception e) {
            logger.error(e.getMessage());
            return "pages/notFoundPage";
        }
       return "pages/declinedInvitationPage";
    }

    @GetMapping("/invitation/expiredInvalidInvitation")
    public String invitationExpired() {
        return "pages/expiredInvalidInvitationPage";
    }

    /**
     * Helper method to validate and return an invitation for accept/decline flow.
     * @param token  the invitation token from request
     * @return       the Invitation object if valid, or throws TokenInvalidException / TokenExpiredException
     */
    private Invitation validateInvitationToken(String token) {
        Optional<Invitation> invitationOpt = invitationService.getInvitation(token);

        // Check if token exists
        if (invitationOpt.isEmpty()) {
            throw new TokenInvalidException("Token invalid");
        }

        Invitation invitation = invitationOpt.get();
        // Check for expired
        if (invitation.getInvitationStatus() == InvitationStatus.EXPIRED) {
            throw new TokenExpiredException("Token expired");
        }

        // Check for non-pending
        if (invitation.getInvitationStatus() != InvitationStatus.PENDING) {
            throw new TokenInvalidException("Token invalid");
        }

        return invitation;
    }

    /**
     * Helper method to populate the model for the expired/invalid invitation page and return the page.
     * @param model             the model of the expired/invalid page
     * @param invitationToken   the invitation token that was caught by the exception
     * @param isExpired         boolean of if the exception was TokenExpiredException or TokenInvalidException
     * @return                  the expired/invalid page to show
     */
    private String renderExpiredOrInvalidPage(Model model, String invitationToken, boolean isExpired) {
        Invitation invitation = invitationService.getInvitation(invitationToken).orElse(null);
        if (invitation != null) {
            model.addAttribute("isInviteExpired", isExpired);
            model.addAttribute("invitee", invitation.getEmail());
            model.addAttribute("renovationName", invitation.getRenovation().getName());
            model.addAttribute("renovationOwner", invitation.getRenovation().getOwner().getFname() + " "
                    + invitation.getRenovation().getOwner().getLname());
            return "pages/expiredInvalidInvitationPage";
        }
        return "pages/notFoundPage";
    }


}
