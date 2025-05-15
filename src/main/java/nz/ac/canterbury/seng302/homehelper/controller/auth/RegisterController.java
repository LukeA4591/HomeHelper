package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.mail.MessagingException;
import nz.ac.canterbury.seng302.homehelper.entity.Location;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.VerificationToken;
import nz.ac.canterbury.seng302.homehelper.exceptions.RenovationDetailsException;
import nz.ac.canterbury.seng302.homehelper.exceptions.UserDetailsInvalidException;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.VerificationTokenService;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Spring Boot controller class; defines endpoints as functions with HTTP mappings
 */
@Controller
public class RegisterController {
    private final UserService userService;
    private final VerificationTokenService verificationTokenService;
    Logger logger = LoggerFactory.getLogger(RegisterController.class);

    /**
     * Constructs an {@code LoginController} with the required service
     *
     * @param userService              the user service
     * @param verificationTokenService the verification token service
     */
    @Autowired
    public RegisterController(UserService userService, VerificationTokenService verificationTokenService) {
        this.userService = userService;
        this.verificationTokenService = verificationTokenService;
    }

    /**
     * GETs initial register page
     *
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
        model.addAttribute("location", new Location());
        model.addAttribute("activeLink", "register");
        return "pages/auth/registerPage";
    }

    /**
     * Handles the submission of the user registration form.
     *
     * @param user               the user data to add to database
     * @param model              the model thymeleaf model containing error message attributes
     * @param redirectAttributes the redirect attributes for setting flash attributes during redirection.
     * @return "/" home page if success, otherwise return register
     */
    @PostMapping("/register")
    public String submitRegisterForm(@ModelAttribute User user, @ModelAttribute Location location,
                                     Model model, RedirectAttributes redirectAttributes) {
        logger.info("POST /register");
        try {
            user.setActivated(false);
            user.setLocation(location);
            userService.addUser(user);
            verificationTokenService.sendVerificationEmail(user);
            redirectAttributes.addFlashAttribute("email", user.getEmail());
            return "redirect:/verification";
        } catch (UserDetailsInvalidException e) {
            populateErrors(location, model, e);
            return "pages/auth/registerPage";
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Add error messages to model if there are problems with the registration forms.
     * @param location              Location object
     * @param model                 Model object
     * @param e                     UserDetailsInvalidException containing error messages
     */
    private void populateErrors(@ModelAttribute("location") Location location, Model model, UserDetailsInvalidException e) {
        model.addAttribute("location", location);
        if (!e.getFirstNameError().isEmpty()) {
            model.addAttribute("firstName", e.getFirstNameError());
        }
        if (!e.getLastNameError().isEmpty()) {
            model.addAttribute("lastName", e.getLastNameError());
        }
        if (!e.getEmailError().isEmpty()) {
            model.addAttribute("email", e.getEmailError());
        }
        if (!e.getPasswordError().isEmpty()) {
            model.addAttribute("password", e.getPasswordError());
        }
        if (!e.getStreetError().isEmpty()) {
            model.addAttribute("streetError", e.getStreetError());
        }
        if (!e.getSuburbError().isEmpty()) {
            model.addAttribute("suburbError", e.getSuburbError());
        }
        if (!e.getCityError().isEmpty()) {
            model.addAttribute("cityError", e.getCityError());
        }
        if (!e.getPostcodeError().isEmpty()) {
            model.addAttribute("postcodeError", e.getPostcodeError());
        }
        if (!e.getCountryError().isEmpty()) {
            model.addAttribute("countryError", e.getCountryError());
        }
        if (!e.getFieldError().isEmpty()) {
            model.addAttribute("fieldError", e.getFieldError());
        }
    }

}
