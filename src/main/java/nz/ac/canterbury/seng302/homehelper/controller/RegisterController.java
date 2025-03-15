package nz.ac.canterbury.seng302.homehelper.controller;

import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.sql.SQLException;


import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.controller.advice.UserAdvice;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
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


    /**
     * Constructs an {@code LoginController} with the required service
     * @param userService the user service
     */
    @Autowired
    public RegisterController(UserService userService) {
        this.userService = userService;
    }

    /**
     * GETs initial register page
     * @return register page
     */
    @GetMapping("/register")
    public String registerPage(Model model) {
        logger.info("GET /register");
        model.addAttribute("user", new User());
        model.addAttribute("activeLink", "register");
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
    public String submitRegisterForm(@ModelAttribute User user, Model model, HttpServletRequest request) throws SQLException {
        logger.info("POST /register");

        try {
            String password = user.getPassword();
            userService.addUser(user);

            request.login(user.getEmail(), password);
            logger.info(String.valueOf(request.getUserPrincipal()));
            // UserAdvice adv = new UserAdvice(userService);
            // adv.addUserToModel(model, request);
            return "redirect:/userPage"; //TODO Change to user page once imported
        } catch (IllegalArgumentException e) {
            model.addAttribute("registerError", e.getMessage());
            return "register";
        } catch (InvalidKeySpecException | NoSuchAlgorithmException | ServletException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }
}
