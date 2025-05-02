package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationController;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.List;

/**
 * Controller for renovation search bar
 */
@Controller
public class SearchController {

    private final RenovationService renovationService;
    private final UserService userService;
    Logger logger = LoggerFactory.getLogger(RenovationController.class);

    @Autowired
    public SearchController(RenovationService renovationService, UserService userService) {
        this.renovationService = renovationService;
        this.userService = userService;
    }

    /**
     * Gets all renovations to be shown when a user searches for keywords
     *
     * @param search the string the user is searching for
     * @param model the representation of the renovation
     * @param request the request sent to the server
     * @return redirect to login page if the user isn't logged in, not found if no renovations found, and the renovations
     * page if there are one or more
     */
    @GetMapping("/myRenovations/search")
    public String getRenovationsBySearch(@RequestParam(name = "search", defaultValue = "") String search,
                                         Model model, HttpServletRequest request) {
        Principal userPrincipal = request.getUserPrincipal();
        if (userPrincipal == null) {
            return "redirect:/login";
        }

        String normalizedSearch = search.trim().toLowerCase();

        long userId = Long.parseLong(userPrincipal.getName());
        User user = userService.findUserById(userId);
        List<Renovation> renovations = renovationService.getRenovationsBySearch(normalizedSearch, user);

        if (renovations.isEmpty())
        {
            model.addAttribute("searchError", "No renovations match your search");
        } else {
            model.addAttribute("searchError", null);
        }

        model.addAttribute("activeLink", "My Renovations");
        model.addAttribute("renovations", renovations);
        model.addAttribute("search", search.trim());

        return "pages/renovation/myRenovationsPage";
    }
}
