package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.VerificationEmailService;
import org.springframework.ui.Model;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller for verification page
 */
@Controller
public class VerificationController {

    Logger logger = LoggerFactory.getLogger(VerificationController.class);

    private final UserService userService;
    private final VerificationEmailService verificationEmailService;

    @Autowired
    public VerificationController(UserService userService, VerificationEmailService verificationEmailService) {
        this.userService = userService;
        this.verificationEmailService = verificationEmailService;
    }

    /**
     * GETs verification code input page
     * @return verification page
     */
    @GetMapping("/verificationPage")
    public String verificationPage(Model model, HttpServletRequest request) {
        logger.info("GET /verification");

        // Get user's email using the HttpSession instead of authentication
        HttpSession session = request.getSession(true);
        String email = session.getAttribute("userEmail").toString();
        if (session.getAttribute("userMessage") != null) {
            String message = session.getAttribute("userMessage").toString();
            model.addAttribute("userMessage", message);
        }
        model.addAttribute("email", email);

        return "verificationPage";
    }

    /**
     * Submits the verification code to be checked and activates the user if successful
     * @param verificationCode the verification code inputted by the user
     * @param model map-like representation of user email and error message
     * @param redirectAttributes sends a success message to the sign-in page
     * @param request the request which we get the session from to carry over the user email from register page
     * @return sign-in page if successful, otherwise stay on this page
     */
    @PostMapping("/verificationPage")
    public String submitVerification(@RequestParam("verificationCode") String verificationCode, Model model, RedirectAttributes redirectAttributes, HttpServletRequest request) {
        logger.info("POST /verificationPage");

        HttpSession session = request.getSession(true);
        String email = session.getAttribute("userEmail").toString();

        User user = userService.findUserByEmail(email);
        boolean isCodeValid = false;

        try {
            isCodeValid = verificationEmailService.verifyVerificationCode(verificationCode, user);
        } catch (NullPointerException e) {
            model.addAttribute("verificationError", "Signup code invalid");
        }

        if (isCodeValid) {
            user.setActivated(true);
            userService.saveUser(user);

            // Deletes token after user activation
            verificationEmailService.deleteTokenByUser(user);

            redirectAttributes.addFlashAttribute("successMessage", "Your account has been activated, please log in");
            return "redirect:/login";
        } else {
            model.addAttribute("verificationError", "Signup code invalid");
            model.addAttribute("email", email);
            return "verificationPage";
        }
    }
}
