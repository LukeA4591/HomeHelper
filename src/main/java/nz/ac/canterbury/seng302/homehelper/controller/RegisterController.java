package nz.ac.canterbury.seng302.homehelper.controller;

import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.exceptions.UserDetailsInvalidException;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.VerificationTokenService;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Spring Boot controller class; defines endpoints as functions with HTTP mappings
 */
@Controller
public class RegisterController {
    Logger logger = LoggerFactory.getLogger(RegisterController.class);

    private final UserService userService;
    private final VerificationTokenService verificationTokenService;

    /**
     * Constructs an {@code LoginController} with the required service
     * @param userService the user service
     * @param verificationTokenService the verification token service
     */
    @Autowired
    public RegisterController(UserService userService, VerificationTokenService verificationTokenService) {
        this.userService = userService;
        this.verificationTokenService = verificationTokenService;
    }

    /**
     * GETs initial register page
     * @param model representation of the user and the activeLink in thymeleaf
     * @return register page
     */
    @GetMapping("/register")
    public String registerPage(Model model) {
        logger.info("GET /register");

        // redirect the user to home if they are already logged in
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !auth.getPrincipal().equals("anonymousUser")) {
            return "redirect:/";
        }

        model.addAttribute("user", new User());
        model.addAttribute("activeLink", "register");
        return "register";
    }

    /**
     * Submits inputted user data into database after calling validation
     * @param user    User to add to database
     * @param model   Representation of registerError for use in thymeleaf
     * @param request HttpServletRequest used to get the session
     * @return "/" home page if success, otherwise return register
     */
    @PostMapping("/register")
    public String submitRegisterForm(@ModelAttribute User user, Model model, HttpServletRequest request) {
        logger.info("POST /register");
        try {
            user.setActivated(false);
            userService.addUser(user);
            HttpSession session = request.getSession(true);
            String email = user.getEmail();
            session.setAttribute("userEmail", email);
            session.setAttribute("userMessage", null);
            verificationTokenService.sendVerificationEmail(user);
            return "redirect:/verification";
        } catch (UserDetailsInvalidException e) {
            model.addAttribute("firstNameError", e.getFirstNameError());
            model.addAttribute("lastNameError", e.getLastNameError());
            model.addAttribute("emailError", e.getEmailError());
            model.addAttribute("passwordError", e.getPasswordError());
            return "register";
        } catch ( MessagingException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

}
