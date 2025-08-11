package nz.ac.canterbury.seng302.homehelper.controller.auth;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.entity.Invitation;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationMember;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.exceptions.UserNotActivatedException;
import nz.ac.canterbury.seng302.homehelper.exceptions.UserDetailsInvalidException;
import nz.ac.canterbury.seng302.homehelper.service.InvitationService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationMemberService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Objects;

import static nz.ac.canterbury.seng302.homehelper.model.RenovationMemberRole.MEMBER;

@Controller
public class LoginController {

    private  final RenovationService renovationService;
    private final UserService userService;
    private final InvitationService invitationService;
    Logger logger = LoggerFactory.getLogger(LoginController.class);


    @Autowired
    public LoginController(UserService userService, RenovationService renovationService, InvitationService invitationService) {
        this.userService = userService;
        this.renovationService = renovationService;
        this.invitationService = invitationService;
    }

    /**
     * GETs initial login page
     *
     * @return Login page
     */
    @GetMapping("/login")
    public String loginPage(Model model, String from, HttpServletRequest request) {
        logger.info("GET /login");

        // redirect the user to home if they are already logged in
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !auth.getPrincipal().equals("anonymousUser")) {
            return "redirect:/";
        }

        HttpSession session = request.getSession(false);
        // If the login did NOT come from an invitation, clear the invitation session attribute
        if (session != null && (from == null || !from.equals("invitation"))) {
            session.removeAttribute("invitation");
            logger.info("Cleared 'invitation' session attribute (not from invitation)");
        }

        model.addAttribute("user", new User());
        model.addAttribute("activeLink", "login");
        return "pages/auth/loginPage";
    }

    /**
     * Controller to log a user out
     *
     * @param request the request sent to the server
     * @return a redirect to the login page
     */
    @GetMapping("/logout")
    public String logoutPage(HttpServletRequest request) {
        try {
            request.logout();
            request.getSession().invalidate();
        } catch (ServletException e) {
            throw new RuntimeException(e);
        }
        return "redirect:/home";
    }

    /**
     * Log in and authenticate the user OR reject login if credentials are invalid
     *
     * @param user    User object
     * @param model   Model
     * @param request HTTP request object
     * @return Either remain on login page or redirect to main page
     */
    @PostMapping("/do_login")
    public String submitLogin(@ModelAttribute User user, Model model, HttpServletRequest request) {
        logger.info("POST /do_login - Email: {}", user.getEmail());
        try {
            userService.validateUserForSignIn(user);
            request.login(user.getEmail(), user.getPassword());
            //Checks for an invitation token
            HttpSession session = request.getSession(false);
            if (session != null) {
                Invitation invitation = (Invitation) session.getAttribute("invitation");
                if (invitation != null && Objects.equals(invitation.getEmail(), user.getEmail())) {
                    invitationService.acceptInvitation(invitation);
                    session.removeAttribute("invitation");
                    return "redirect:/browse"; //TODO: Replace destination with actual renovation
                }
                session.removeAttribute("invitation");
            }
        } catch (UserNotActivatedException e) {
            return "redirect:/verification";
        } catch (UserDetailsInvalidException e) {
            model.addAttribute("errors", e);
            return "pages/auth/loginPage";
        } catch (ServletException e) {
            // should not happen due to having our own authentication provider
            logger.error("Encountered unexpected authentication exception", e);
            return "pages/auth/loginPage";
        }
        return "redirect:/home";
    }

}
