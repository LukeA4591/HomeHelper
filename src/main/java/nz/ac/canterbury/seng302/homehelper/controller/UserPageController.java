package nz.ac.canterbury.seng302.homehelper.controller;

import java.security.Principal;
import java.sql.SQLException;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import nz.ac.canterbury.seng302.homehelper.entity.User;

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
     * Reformats date to a more readable form
     * @param date          Date string in form YYYY-MM-DD
     * @return              Date string in form DD/MM/YYYY
     */
    public String formatDate(String date) {
        String[] dateArray = date.split("-");
        return dateArray[2] + "/" + dateArray[1] + "/" + dateArray[0];
    }

    /**
     * GETs initial user page
     * @return user page
     */
    @GetMapping("/userPage")
    public String userPage(Model model) {
        logger.info("GET /userPage");
        model.addAttribute("activeLink", "userPage");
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
