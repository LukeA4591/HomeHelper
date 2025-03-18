package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@Controller
public class TaskController {
    Logger logger = LoggerFactory.getLogger(TaskController.class);

    /**
     * Gets the thymeleaf page representing the /taskForm page (a basic form page to add a task to a record)
     * @return thymeleaf home
     */
    //@GetMapping("/taskForm")
    //public String getTemplate(Model model) {
        //logger.info("GET /taskForm");
        //model.addAttribute("activeLink", "My Renovations");
        //return "taskForm";
    //}
    //@PostMapping("/task")
    //public String getTask(Model model) {
        //logger.info("SUBMITTED");
        //return "taskForm";
    //}
}
