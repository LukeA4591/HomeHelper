package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.component.AppConfig;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

/**
 * Controller responsible for handling individual renovation requests.
 */
@Controller
@RequestMapping("/renovation/{id}")
public class NewIndividualRenovationController {

    private final Logger logger = LoggerFactory.getLogger(getClass());
    private final AppConfig appConfig;
    private final RenovationService renovationService;
    private final UserService userService;

    /**
     * Constructs a new NewIndividualRenovationController
     * @param appConfig - the application config
     * @param renovationService - the renovation service
     * @param userService - the user service
     */
    @Autowired
    public NewIndividualRenovationController(AppConfig appConfig, RenovationService renovationService, UserService userService) {
        this.appConfig = appConfig;
        this.renovationService = renovationService;
        this.userService = userService;
    }

    /**
     * Handles GET requests for the renovation tasks page.
     *
     * @param model      The model object.
     * @param user       The authenticated user.
     * @param renovation The renovation being accessed.
     * @return The tasks page template.
     */
    @GetMapping("tasks")
    public String getRenovationTasks(
            Model model,
            @ModelAttribute("user") User user,
            @ModelAttribute("renovation") Renovation renovation
    ) {
        return getRenovationPageContent(model, "tasks");
    }

    /**
     * Handles GET requests for the renovation calendar page.
     *
     * @param model      The model object.
     * @param user       The authenticated user.
     * @param renovation The renovation being accessed.
     * @return The overview page template.
     */
    @GetMapping("calendar")
    public String getRenovationCalendar(
            Model model,
            @ModelAttribute("user") User user,
            @ModelAttribute("renovation") Renovation renovation
    ) {
        return getRenovationPageContent(model, "calendar");
    }

    /**
     * Handles GET requests for the renovation budget page.
     *
     * @param model      The model object.
     * @param user       The authenticated user.
     * @param renovation The renovation being accessed.
     * @param isMember   Flag indicating if the user is a member of the renovation or not.
     * @return The budget page template.
     */
    @GetMapping("budget")
    public String getRenovationBudget(
            Model model,
            @ModelAttribute("user") User user,
            @ModelAttribute("renovation") Renovation renovation,
            @ModelAttribute("isMember") boolean isMember
    ) {
        if (!isMember) {
            return "redirect:/renovation/" + renovation.getId();
        }
        return getRenovationPageContent(model, "budget");
    }

    /**
     * PostMapping for setting a renovation to public or private
     *
     * @param id       the id of the renovation to change visibility
     * @param isPublic true if the renovation is to be public, false if it is to be private
     * @param request  the request sent, need to retrieve the user to ensure they own the renovation
     * @return redirect back to the renovation whose publicity was being changed
     */
    @PostMapping("setVisibility")
    public String setRenovationVisibility(@PathVariable(name = "id") long id,
                                          @RequestParam(name = "isPublic") Boolean isPublic,
                                          HttpServletRequest request) throws NoResourceFoundException {
        User user = UserUtil.getUserFromHttpServletRequest(userService, request);

        Renovation renovation = renovationService.getRenovation(id)
                .orElseThrow(() -> new NoResourceFoundException(HttpMethod.GET, "Renovation not found"));

        if (!renovation.getOwner().equals(user)) {
            throw new NoResourceFoundException(HttpMethod.GET, "Renovation not found");
        }

        if (isPublic != null) {
            renovation.setPublic(isPublic);
            renovationService.saveRenovation(renovation, user);
        }
        return "redirect:/renovation/" + id;
    }

    /**
     * Handles GET requests for the renovation expenses page.
     *
     * @param model      The model object.
     * @param user       The authenticated user.
     * @param renovation The renovation being accessed.
     * @param isMember   Flag indicating if the user is a member of the renovation or not.
     * @return The expenses page template.
     */
    @GetMapping("expenses")
    public String getRenovationExpenses(
            Model model,
            @ModelAttribute("user") User user,
            @ModelAttribute("renovation") Renovation renovation,
            @ModelAttribute("isMember") boolean isMember
    ) {
        if (!isMember) {
            return "redirect:/renovation/" + renovation.getId();
        }
        return getRenovationPageContent(model, "expenses");
    }

    /**
     * Loads the renovation and authenticated user into the model for all handler methods in this controller. Throws
     * a 404 error if the renovation does not exist or the user does not have access.
     *
     * @param id the ID of the renovation.
     * @param model    The model object.
     */
    @ModelAttribute
    public void getRenovationAndUser(@PathVariable String id, Model model) throws NoResourceFoundException {
        Renovation renovation = null;
        User user = null;
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (userId != null) {
            logger.debug("Fetching user with ID: {}", userId);
            user = userService.findUserById(userId);
            if (user == null) {
                logger.debug("User not found for ID: {}", userId);
            } else {
                logger.debug("User found: {}", user.getEmail());
            }
        } else {
            logger.debug("User not authenticated");
        }

        logger.debug("Fetching renovation with ID: {}", id);
        try {
            renovation = renovationService.findRenovation(Long.parseLong(id)).orElse(null);
            if (renovation == null) {
                logger.debug("Renovation not found for ID: {}", id);
            } else if (renovation.getIsPublic() || (user != null && renovation.isMember(user))) {
                boolean isPublic = renovation.getIsPublic();
                boolean isMember = user != null && renovation.isMember(user);
                boolean isOwner = renovation.getOwner().equals(user);
                model.addAttribute("isPublic", renovation.getIsPublic());
                model.addAttribute("isMember", user != null && renovation.isMember(user));
                model.addAttribute("isOwner", renovation.getOwner().equals(user));
                logger.debug("Renovation found and accessible: {} - isPublic={}, isMember={}, isOwner={}",
                        renovation.getName(), isPublic, isMember, isOwner);
            } else {
                logger.debug("Renovation is private and user is not a member");

            }
        } catch (NumberFormatException e) {
            logger.debug("Invalid renovation ID format: {}", id);
        }

        if (renovation == null) {
            throw new NoResourceFoundException(HttpMethod.GET, "Renovation not found");
        }

        model.addAttribute("renovation", renovation);
        model.addAttribute("user", user);
        model.addAttribute("baseUrl", appConfig.getBaseUrl());
        model.addAttribute("fullBaseUrl", appConfig.getFullBaseUrl());

    }


    /**
     * Handles GET requests for the renovation overview page.
     *
     * @param model      The model object.
     * @param user       The authenticated user.
     * @param renovation The renovation being accessed.
     * @return The overview page template.
     */
    @GetMapping("")
    public String getRenovationOverview(
            Model model,
            @ModelAttribute("user") User user,
            @ModelAttribute("renovation") Renovation renovation
    ) {
        return getRenovationPageContent(model, "overview");
    }

    /**
     * Sets the content type for the renovation layout template. Responsible for choosing which content to render
     * on the individual renovation page.
     *
     * @param model    The model object.
     * @param pageName The name of the content page.
     * @return The layout template.
     */
    private String getRenovationPageContent(Model model, String pageName) {
        model.addAttribute("contentType", pageName);
        return "renovation/layout";
    }
}
