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
    public UserAdvice(UserService userService) {
        this.userService = userService;
    }

    @ModelAttribute
    public void addUserToModel(Model model, HttpServletRequest request) {
        Principal userPrincipal = request.getUserPrincipal();
        if (userPrincipal != null) {
            String email = userPrincipal.getName();
            User user = userService.findUserByEmail(email);
            if (user != null) {
                model.addAttribute("user", user);
                model.addAttribute("date", user.getDate());
                model.addAttribute("isAuthenticated", true);
                return;
            }
        }
        model.addAttribute("isAuthenticated", false);
    }
}
