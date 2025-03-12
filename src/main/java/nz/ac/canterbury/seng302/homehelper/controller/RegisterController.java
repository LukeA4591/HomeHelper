package nz.ac.canterbury.seng302.homehelper.controller;

import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.sql.SQLException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.servlet.http.HttpServletRequest;

import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.utility.PasswordUtil;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Spring Boot controller class; defines endpoints as functions with HTTP mappings
 */
@Controller
public class RegisterController {
    Logger logger = LoggerFactory.getLogger(RegisterController.class);
    PasswordUtil passwordUtil = new PasswordUtil();

    private UserService userService;

    private AuthenticationManager authenticationManager;

    @Autowired
    public RegisterController(UserService userService, AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
    }

    /**
     * GETs initial register page
     * @return register page
     */
    @GetMapping("/register")
    public String registerPage(Model model) {
        logger.info("GET /register");
        model.addAttribute("user", new User());
        return "register";
    }

    /**
     * Submits inputted user data into database after calling validation
     * @param user    User to add to database
     * @param model   Representation of registerError for use in thymeleaf
     * @return "/" home page if success, otherwise return register
     * @throws SQLException if database adding fails
     */
    @PostMapping("/register")
    public String submitRegisterForm(@ModelAttribute User user, Model model) throws SQLException {
        logger.info("POST /register");

        try {
            userService.addUser(user);
            return "redirect:/userPage";
        } catch (IllegalArgumentException e) {
            model.addAttribute("registerError", e.getMessage());
            return "register";
        } catch (InvalidKeySpecException | NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
