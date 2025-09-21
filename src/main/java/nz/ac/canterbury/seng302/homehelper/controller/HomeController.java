package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.RecentlyAccessedRenovation;
import nz.ac.canterbury.seng302.homehelper.entity.user.User;
import nz.ac.canterbury.seng302.homehelper.service.renovation.RecentlyAccessedRenovationService;
import nz.ac.canterbury.seng302.homehelper.service.user.UserService;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * This is a basic spring boot controller, note the @link{Controller} annotation which defines this.
 * This controller defines endpoints as functions with specific HTTP mappings
 */

@Controller
public class HomeController {

    private final Logger logger = LoggerFactory.getLogger(HomeController.class);
    private final UserService userService;
    private final RecentlyAccessedRenovationService recentlyAccessedRenovationService;

    @Autowired
    public HomeController(UserService userService, RecentlyAccessedRenovationService recentlyAccessedRenovationService) {
        this.userService = userService;
        this.recentlyAccessedRenovationService = recentlyAccessedRenovationService;
    }

    /**
     * Redirects GET default url '/' to '/home'
     *
     * @return redirect to /home
     */
    @GetMapping("/")
    public String home() {
        logger.info("GET /");
        return "redirect:./home";
    }

    /**
     * Gets the thymeleaf page representing the /home page (a basic welcome screen with a navbar)
     *
     * @return thymeleaf home
     */
    @GetMapping("/home")
    public String getTemplate(Model model, HttpServletRequest request) {
        logger.info("GET /home");
        model.addAttribute("activeLink", "Home");

        Optional<User> optionalUser = UserUtil.getOptionalUserFromHttpServletRequest(userService, request);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            List<RecentlyAccessedRenovation> recentlyAccessedRenovations = recentlyAccessedRenovationService.getRecentlyAccessedRenovationsForUser(user);
            model.addAttribute("recentlyAccessedRenovations", recentlyAccessedRenovations);
            model.addAttribute("user", user);
            return "pages/dashboard";
        }
        return "pages/homePage";
    }

}

