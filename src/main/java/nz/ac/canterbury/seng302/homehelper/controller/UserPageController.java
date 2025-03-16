package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;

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
     * GET user profile page
     */
    @GetMapping("/userPage")
    public String userPage(Model model, HttpServletRequest request) {
        logger.info("GET /userPage");
        return "userPage";
    }
}