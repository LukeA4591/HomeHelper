package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.LostPasswordToken;
import nz.ac.canterbury.seng302.homehelper.service.LostPasswordService;
import nz.ac.canterbury.seng302.homehelper.service.ResetPasswordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

/**
 * Controller responsible for handling password reset requests.
 */
@Controller
public class ResetPasswordController {

    Logger logger = LoggerFactory.getLogger(RenovationController.class);

    private final LostPasswordService lostPasswordService;

    @Autowired
    public ResetPasswordController(LostPasswordService lostPasswordService) {
        this.lostPasswordService = lostPasswordService;
    }

//    private final ResetPasswordService resetPasswordService;
//
//    @Autowired
//    public ResetPasswordController(ResetPasswordService resetPasswordService) {
//        this.resetPasswordService = resetPasswordService;
//    }

    /**
     * Handles GET requests for the lost password page.
     *
     * @param model the model to populate attributes for the view.
     * @return the name of the lost password page template.
     */
    @GetMapping("lost-password")
    public String getLostPasswordTemplate(Model model) {
        logger.info("/GET /lost-password");
        model.addAttribute("email", "");
        return "lostPassword";
    }

    /**
     * Handles GET requests for the reset password page.
     *
     * @param token the password reset token, if provided.
     * @param model the model to populate attributes for the view.
     * @return the name of the reset password page template.
     */
    @GetMapping("reset-password")
    public String getResetPasswordTemplate(@RequestParam(required = false) String token, Model model, RedirectAttributes redirectAttributes) {
        logger.info("/GET /reset-password - token: {}", token);

        try {
            LostPasswordToken lostPasswordToken =  lostPasswordService.findLostPasswordToken(token);
            model.addAttribute("token", lostPasswordToken.getId().toString());
            return "resetPassword";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/login";
        }
    }

    /**
     * Handles POST requests for submitting a lost password request.
     *
     * @param email the email address of the user requesting a password reset.
     * @param model the model to populate attributes for the view.
     * @return the name of the lost password page template.
     */
    @PostMapping("lost-password")
    public String postLostPasswordTemplate(@RequestParam String email, Model model) {
        logger.info("/POST /lost-password - email: {}", email);
        try {
            lostPasswordService.sendResetPasswordEmail(email);
            model.addAttribute("emailSentMessage", "An email was sent to the address if it was recognised");
        } catch (IllegalArgumentException e) {
            model.addAttribute("emailErrorMessage", e.getMessage());
        }
        return "lostPassword";
    }

    /**
     * Handles POST requests for submitting a password reset.
     *
     * @param password the new password chosen by the user.
     * @param confirmedPassword the confirmed password chosen by the user.
     * @param model the model to populate attributes for the view.
     * @return the name of the reset password page template.
     */
    @PostMapping("reset-password")
    public String postResetPasswordTemplate(@RequestParam String password, @RequestParam String confirmedPassword, Model model) {
        logger.info("/POST /reset-password - newPassword: {}, confirmedPassword: {}", password, confirmedPassword);
        return "resetPassword";
    }
}
