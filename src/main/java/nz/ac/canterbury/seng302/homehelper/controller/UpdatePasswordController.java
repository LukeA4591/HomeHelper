package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.UserPasswordUpdate;
import nz.ac.canterbury.seng302.homehelper.exceptions.UserUpdatePasswordException;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.apache.juli.logging.Log;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import static nz.ac.canterbury.seng302.homehelper.utility.UserUtil.getUserFromHttpServletRequest;

@Controller
public class UpdatePasswordController {
    private final Logger logger = LoggerFactory.getLogger(UpdatePasswordController.class);
    private final UserService userService;

    @Autowired
    public UpdatePasswordController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/update-password")
    public String updatePasswordPage(Model model, HttpServletRequest request) {
        model.addAttribute("passwordUpdate", new UserPasswordUpdate());
        model.addAttribute("activeLink", "updatePassword");
        return "updatePassword";
    }

    @PostMapping("/update-password")
    public String updatePasswordSubmit(@ModelAttribute UserPasswordUpdate passwordUpdate, Model model, HttpServletRequest request) {
        User user = getUserFromHttpServletRequest(userService, request);
        try {
            userService.updateUserPassword(user, passwordUpdate);
            return "redirect:/userPage";
        } catch (UserUpdatePasswordException e) {
            logger.error(e.getOldPasswordError());
            logger.error(e.getNewPasswordError());
            logger.error(e.getRetypedNewPasswordError());
            model.addAttribute("oldPasswordError", e.getOldPasswordError());
            model.addAttribute("newPasswordError", e.getNewPasswordError());
            model.addAttribute("retypedNewPasswordError", e.getRetypedNewPasswordError());
        }
        logger.info(passwordUpdate.toString());
        model.addAttribute("passwordUpdate", passwordUpdate);
        return "updatePassword";
    }
}
