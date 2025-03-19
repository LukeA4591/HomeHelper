package nz.ac.canterbury.seng302.homehelper.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class ResetPasswordController {
    Logger logger = LoggerFactory.getLogger(RenovationController.class);

    @GetMapping("lost-password")
    public String getLostPasswordTemplate(Model model) {
        logger.info("/GET /lost-password");
        model.addAttribute("email", "");
        return "lostPassword";
    }

    @GetMapping("reset-password")
    public String getResetPasswordTemplate(@RequestParam(required = false) String token, Model model) {
        logger.info("/GET /reset-password - token: {}", token);

        // if the token isn't given in the URL then send them to the login page
        if (token == null) {
            return "redirect:/login";
        }

        return "resetPassword";
    }

    @PostMapping("lost-password")
    public String postLostPasswordTemplate(@ModelAttribute String email, Model model) {
        logger.info("/POST /lost-password - email: {}", email);
        return "lostPassword";
    }

    @PostMapping
    public String postResetPasswordTemplate(@ModelAttribute String password, @ModelAttribute String confirmedPassword) {
        logger.info("/POST /lost-password - newPassword: {}, confirmedPassword: {}", password, confirmedPassword);
        return "resetPassword";
    }
}
