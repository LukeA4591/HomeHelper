package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.websocket.SessionException;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.VerificationEmailService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
    public String verificationPage(Model model, HttpServletRequest request) throws MessagingException {
        logger.info("GET /verification");

        // Get user's email using the HttpSession instead of authentication
        HttpSession session = request.getSession(true);
        String email = session.getAttribute("userEmail").toString();
        model.addAttribute("email", email);

        return "verificationPage";
    }

    @PostMapping("/verificationPage")
    public String submitVerification(@RequestParam("verificationCode") String verificationCode, Model model, RedirectAttributes redirectAttributes, HttpServletRequest request) {
        logger.info("POST /verificationPage");

        HttpSession session = request.getSession(true);
        String email = session.getAttribute("userEmail").toString();

        User user = userService.findUserByEmail(email);
        boolean userCode = false;

        try {
            userCode = verificationEmailService.verifyVerificationCode(verificationCode, user.getVerificationToken());
        } catch (NullPointerException e) {
            model.addAttribute("verificationError", "Verification Error");
        }


        if (userCode) {
            user.setActivated(true);
            redirectAttributes.addFlashAttribute("successMessage", "Your account has been activated, please log in");
            return "redirect:/login";
        } else {
            model.addAttribute("verificationError", "Signup code invalid");
            return "verificationPage";
        }
    }
}
