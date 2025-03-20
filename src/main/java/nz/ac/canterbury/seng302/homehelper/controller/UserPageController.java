package nz.ac.canterbury.seng302.homehelper.controller;

import java.security.Principal;
import java.sql.SQLException;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Spring Boot controller class; defines endpoints as functions with HTTP mappings
 */
@Controller
public class UserPageController {
    Logger logger = LoggerFactory.getLogger(UserPageController.class);
    private final UserService userService;

    @Autowired
    public UserPageController(UserService userService) {
        this.userService = userService;
    }

    /**
     * GET user profile page
     */
    @GetMapping("/userPage")
    public String userPage(Model model, HttpServletRequest request) {
        logger.info("GET /userPage");
        // Get authenticated user's email
//        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//        String email = auth.getPrincipal().toString();
//        User user = userService.findUserByEmail(email);
//        model.addAttribute("fname", user.getFname());
//        model.addAttribute("lname", user.getLname());
//        model.addAttribute("email", email);
        // model.addAttribute("date", formatDate(user.getCreatedTimestamp().toString()));
        return "userPage";
    }


    @GetMapping("/userPage/edit")
    public String editUserPage(Model model) {
        logger.info("GET /userPage/edit");
        return "editUserPage";
    }

    @PostMapping("/userPage")
    public String submitEditUserForm(@RequestParam String firstNameInput,
                                     @RequestParam String lastNameInput,
                                     @RequestParam String emailInput,
                                     Model model, HttpServletRequest request) {
        Principal userPrincipal = request.getUserPrincipal();
        //If userPage has been accessed then there must be an authenticated user present hence no null check
        long id = Long.parseLong(userPrincipal.getName());
        User user = userService.findUserById(id);
        try {
            userService.updateUser(user, firstNameInput, lastNameInput, emailInput);
        } catch (IllegalArgumentException e) {
            model.addAttribute("editError", e.getMessage());
            //Send inputs back to the model so the user can see their invalid changes
            model.addAttribute("firstName", firstNameInput.trim());
            model.addAttribute("lastName", lastNameInput.trim());
            model.addAttribute("email", emailInput.trim());
            return "editUserPage";
        }
        return "redirect:/userPage";
    }
}
