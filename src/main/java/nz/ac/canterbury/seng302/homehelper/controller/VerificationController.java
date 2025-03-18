package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.repository.VerificationTokenRepository;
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

@Controller
public class VerificationController {

    private final UserRepository userRepository;
    private final VerificationTokenRepository verificationTokenRepository;
    Logger logger = LoggerFactory.getLogger(VerificationController.class);

    private final UserService userService;
    private final VerificationEmailService verificationEmailService;

    @Autowired
    public VerificationController(UserService userService, VerificationEmailService verificationEmailService, UserRepository userRepository, VerificationTokenRepository verificationTokenRepository) {
        this.userService = userService;
        this.verificationEmailService = verificationEmailService;
        this.userRepository = userRepository;
        this.verificationTokenRepository = verificationTokenRepository;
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
        model.addAttribute("email", email);

        return "verificationPage";
    }

    @PostMapping("/verificationPage")
    public String submitVerification(@RequestParam("verificationCode") String verificationCode, Model model, RedirectAttributes redirectAttributes, HttpServletRequest request) {
        logger.info("POST /verificationPage");

        HttpSession session = request.getSession(true);
        String email = session.getAttribute("userEmail").toString();

        User user = userService.findUserByEmail(email);
        boolean isValid = false;

        try {
            isValid = verificationEmailService.verifyVerificationCode(verificationCode, user);
        } catch (NullPointerException e) {
            model.addAttribute("verificationError", "Verification Error");
        }

        if (isValid) {
            user.setActivated(true);
            userRepository.save(user);
            // Deletes token after user activation
            verificationTokenRepository.deleteByUser(user);

            redirectAttributes.addFlashAttribute("successMessage", "Your account has been activated, please log in");
            return "redirect:/login";
        } else {
            model.addAttribute("verificationError", "Signup code invalid");
            return "verificationPage";
        }
    }
}
