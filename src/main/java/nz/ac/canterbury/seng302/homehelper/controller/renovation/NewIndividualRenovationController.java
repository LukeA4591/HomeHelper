package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.TaskState;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.calendar.Calendar;
import nz.ac.canterbury.seng302.homehelper.entity.calendar.CalendarItem;
import nz.ac.canterbury.seng302.homehelper.exceptions.UnauthenticatedException;
import nz.ac.canterbury.seng302.homehelper.service.CalendarService;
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
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Controller responsible for handling individual renovation requests.
 */
@Controller
@RequestMapping("/renovation/{id}")
public class NewIndividualRenovationController {

    private final Logger logger = LoggerFactory.getLogger(getClass());
    private final RenovationService renovationService;
    private final UserService userService;
    private final CalendarService calendarService;


    /**
     * Constructs a new NewIndividualRenovationController
     * @param renovationService - the renovation service
     * @param userService - the user service
     */
    @Autowired
    public NewIndividualRenovationController(RenovationService renovationService, UserService userService, CalendarService calendarService) {
        this.renovationService = renovationService;
        this.userService = userService;
        this.calendarService = calendarService;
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
            @ModelAttribute("renovation") Renovation renovation,
            @RequestParam(name = "month", required = false) String monthStr,
            @RequestParam(name = "year", required = false) String yearStr,
            @RequestParam(required = false) String dateStr,
            @RequestParam(name = "states", required = false) List<TaskState> states,
            HttpServletRequest request
    ) {

        logger.info("GET task calender- month={}, year={}", monthStr, yearStr);
        String referer = request.getHeader("referer");
        if (referer != null && referer.contains("month")) {
            UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(referer);

            String month = builder.build().getQueryParams().getFirst("month");
            if (month != null && !month.trim().isEmpty()) {
                model.addAttribute("month", month);
            }
            String year = builder.build().getQueryParams().getFirst("year");
            if (year != null && !year.trim().isEmpty()) {
                model.addAttribute("year", year);
            }
        }

        // prevent users access to a private renovations task calendar if they have not created it
        try {
            if(renovation.isMember(user)) {
                model.addAttribute("canEdit", true);
            } else {
                if (!renovation.getIsPublic()) {
                    throw new NoResourceFoundException(HttpMethod.GET, "Renovation not found");
                }
            }
        } catch (NoResourceFoundException e) {
            throw new RuntimeException(e);
        }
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
    public void getRenovationAndUser(@PathVariable String id, Model model) {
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
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Renovation not found");
        }

        model.addAttribute("renovation", renovation);
        model.addAttribute("user", user);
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
