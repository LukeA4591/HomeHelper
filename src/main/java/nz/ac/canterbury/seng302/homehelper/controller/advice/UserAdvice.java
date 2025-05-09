package nz.ac.canterbury.seng302.homehelper.controller.advice;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.security.Principal;

@ControllerAdvice
public class UserAdvice {
    private final UserService userService;
    Logger logger = LoggerFactory.getLogger(UserAdvice.class);

    @Autowired
    public UserAdvice(UserService userService) {
        this.userService = userService;
    }

    /**
     * Add the user's information to the model so their details can be retrieved easily
     *
     * @param model   Model
     * @param request HTTP request
     */
    @ModelAttribute()
    public void addUserToModel(Model model, HttpServletRequest request) {
        Principal userPrincipal = request.getUserPrincipal();
        if (userPrincipal != null) {
            long id = Long.parseLong(userPrincipal.getName());
            User user = userService.findUserById(id);
            // If user is logged in
            if (user != null) {
                // Add user to model
                model.addAttribute("user", user);
                model.addAttribute("formattedDate", UserUtil.formatDate(user.getCreatedTimestamp().toString().substring(0, 10)));
                model.addAttribute("isAuthenticated", true);
            }
        } else {
            // User is not logged in
            model.addAttribute("isAuthenticated", false);
        }
    }
}
