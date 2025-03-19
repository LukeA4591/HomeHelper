package nz.ac.canterbury.seng302.homehelper.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ResetPasswordController {
    @GetMapping("lost-password")
    public String getLostPasswordTemplate() {
        return "lostPassword";
    }

    @GetMapping("reset-password")
    public String getResetPasswordTemplate() {
        return "resetPassword";
    }
}
