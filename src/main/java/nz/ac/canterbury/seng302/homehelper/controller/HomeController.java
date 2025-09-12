package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.user.User;
import nz.ac.canterbury.seng302.homehelper.service.renovation.TaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * This is a basic spring boot controller, note the @link{Controller} annotation which defines this.
 * This controller defines endpoints as functions with specific HTTP mappings
 */

@Controller
public class HomeController {

    private final TaskService taskService;
    Logger logger = LoggerFactory.getLogger(HomeController.class);

    public HomeController(TaskService taskService) {
        this.taskService = taskService;
    }

    /**
     * Redirects GET default url '/' to '/home'
     *
     * @return redirect to /home
     */
    @GetMapping("/")
    public String home(Model model) {
        logger.info("GET /");
        return "redirect:./home";
    }

    /**
     * Gets the thymeleaf page representing the /home page (a basic welcome screen with a navbar)
     *
     * @return thymeleaf home
     */
    @GetMapping("/home")
    public String getTemplate(Model model) {
        logger.info("GET /home");
        model.addAttribute("activeLink", "Home");
        User user = (User) model.getAttribute("user");
        if (user != null) {
            model.addAttribute("tasks", taskService.findUpcomingTasks(user.getId()));
        }
        return "pages/homePage";
    }
}
