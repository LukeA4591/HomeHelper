package nz.ac.canterbury.seng302.homehelper.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import nz.ac.canterbury.seng302.homehelper.controller.advice.UserAdvice;

/**
 * This is a basic spring boot controller, note the @link{Controller} annotation which defines this.
 * This controller defines endpoints as functions with specific HTTP mappings
 */

@Controller
public class HomeController {

    Logger logger = LoggerFactory.getLogger(HomeController.class);

    /**
     * Redirects GET default url '/' to '/home'
     * @return redirect to /home
     */
    @GetMapping("/")
    public String home() {
        logger.info("GET /");
        return "redirect:./home";
    }

    /**
     * Gets the thymeleaf page representing the /home page (a basic welcome screen with a navbar)
     * @return thymeleaf home
     */
    @GetMapping("/home")
    public String getTemplate(Model model) {
        logger.info("GET /home");
        model.addAttribute("activeLink", "Home");
        return "home";
    }
}
