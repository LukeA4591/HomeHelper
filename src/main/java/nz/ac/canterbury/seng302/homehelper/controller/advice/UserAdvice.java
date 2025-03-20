package nz.ac.canterbury.seng302.homehelper.controller.advice;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.controller.UserPageController;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.UserService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

@ControllerAdvice
public class UserAdvice {
    Logger logger = LoggerFactory.getLogger(UserAdvice.class);

    private final UserService userService;

    @Autowired
    public UserAdvice( UserService userService) {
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
     * Add the user's information to the model so their details can be retrieved easily
     * @param model         Model
     * @param request       HTTP request
     */
    @ModelAttribute()
    public void addUserToModel(Model model, HttpServletRequest request) {
        Principal userPrincipal = request.getUserPrincipal();
        if (userPrincipal != null) {
            long id = Long.parseLong(userPrincipal.getName());
            User user = userService.findUserById(id);
            // If user is logged in
            String email = user.getEmail();
            if (user != null) {
                // Add user to model
                model.addAttribute("user", user);
                model.addAttribute("formattedDate", formatDate(user.getCreatedTimestamp().toString().substring(0, 10)));
                model.addAttribute("isAuthenticated", true);
                logger.info(user.getImage());
                return;
            }
        } else {
            // User is not logged in
            model.addAttribute("isAuthenticated", false);
        }
    }
}
