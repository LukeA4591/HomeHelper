package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
public class MainPageController {

    Logger logger = LoggerFactory.getLogger(MainPageController.class);

    User user = new User();

    /**
     * GETs initial user page
     * @return user page
     */
    @GetMapping("/mainPage")
    public String mainPage(Model model) {
        logger.info("GET /mainPage");
        return "mainPage";
    }
}
