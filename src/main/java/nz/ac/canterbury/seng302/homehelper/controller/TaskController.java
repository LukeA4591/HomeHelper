package nz.ac.canterbury.seng302.homehelper.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class TaskController {
    Logger logger = LoggerFactory.getLogger(TaskController.class);

    /**
     * Gets the thymeleaf page representing the /taskForm page (a basic form page to add a task to a record)
     * @return thymeleaf home
     */
    @GetMapping("/taskForm")
    public String getTemplate(Model model) {
        logger.info("GET /taskForm");
        model.addAttribute("activeLink", "My Renovations");
        return "taskForm";
    }
    @PostMapping("/task")
    public String getTask(Model model) {
        logger.info("SUBMITTED");
        return "taskForm";
    }
}
