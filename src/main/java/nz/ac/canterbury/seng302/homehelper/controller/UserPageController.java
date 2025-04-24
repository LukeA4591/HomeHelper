package nz.ac.canterbury.seng302.homehelper.controller;

import java.security.Principal;
import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.exceptions.UserDetailsInvalidException;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;


import org.slf4j.LoggerFactory;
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
     * @return the user page
     */
    @GetMapping("/userPage")
    public String userPage(Model model) {
        logger.info("GET /userPage");
        return "userPage";
    }

    /**
     * The get for the edit user page
     * @param model unused model
     * @return the edit user page
     */
    @GetMapping("/userPage/edit")
    public String editUserPage(Model model) {
        logger.info("GET /userPage/edit");
        return "editUserPage";
    }

    /**
     * The post mapping for editing a user
     * @param fname the first name from the edit user form
     * @param lname the last name from the edit user form
     * @param email the email from the edit user form
     * @param model a model of the user to return
     * @param request the request made to the server
     * @return if editing is successful redirect to the user page, if unsuccessful the edit user page with errors preventing submission shown.
     */
    @PostMapping("/userPage")
    public String submitEditUserForm(@RequestParam String fname,
                                     @RequestParam String lname,
                                     @RequestParam String email,
                                     Model model, HttpServletRequest request) {
        Principal userPrincipal = request.getUserPrincipal();
        //If userPage has been accessed then there must be an authenticated user present hence no null check
        long id = Long.parseLong(userPrincipal.getName());
        User user = userService.findUserById(id);
        try {
            userService.updateUser(user, fname, lname, email);
        } catch (UserDetailsInvalidException e) {
            //Send inputs back to the model so the user can see their invalid changes
//            model.addAttribute("firstName", fname.trim());
//            model.addAttribute("lastName", lname.trim());
//            model.addAttribute("email", email.trim());
            model.addAttribute("firstNameError", e.getFirstNameError());
            model.addAttribute("lastNameError", e.getLastNameError());
            model.addAttribute("emailError", e.getEmailError());
            return "editUserPage";
        }
        return "redirect:/userPage";
    }
}
