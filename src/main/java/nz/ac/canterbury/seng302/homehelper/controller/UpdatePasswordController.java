package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.UserPasswordUpdate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class UpdatePasswordController {
    private final Logger logger = LoggerFactory.getLogger(UpdatePasswordController.class);

    @GetMapping("/update-password")
    public String updatePasswordPage(Model model, HttpServletRequest request) {
        model.addAttribute("passwordUpdate", new UserPasswordUpdate());
        model.addAttribute("activeLink", "updatePassword");
        return "updatePassword";
    }

    @PostMapping("/update-password")
    public String updatePasswordSubmit(@ModelAttribute UserPasswordUpdate passwordUpdate, Model model, HttpServletRequest request) {
        model.addAttribute("passwordUpdate", passwordUpdate);
        return "updatePassword";
    }
}
