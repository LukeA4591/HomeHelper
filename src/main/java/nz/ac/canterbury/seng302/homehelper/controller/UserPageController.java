package nz.ac.canterbury.seng302.homehelper.controller;

import java.sql.SQLException;

import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.User;

import org.slf4j.LoggerFactory;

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

    @GetMapping("/userPage")
    public String userPage(Model model, HttpServletRequest request) {
        logger.info("GET /userPage");

        // Get authenticated user's details
        // User user = getUser(model, request);
        try {
            model.addAttribute("formattedDate", formatDate(model.getAttribute("date").toString().substring(0, 10)));
        } catch (NullPointerException e){
            model.addAttribute("formattedDate", "Error formatting date");
        }
        return "userPage";
    }

    public User getUser(Model model, HttpServletRequest request) {
        String email = request.getUserPrincipal().getName();
        User user = userService.findUserByEmail(email);
        model.addAttribute("fname", user.getFname());
        model.addAttribute("lname", user.getLname());
        model.addAttribute("image", user.getImage());
        model.addAttribute("email", email);
        model.addAttribute("date", formatDate(user.getDate().toString()));
        return user;
    }
}