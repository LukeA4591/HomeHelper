package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.entity.TaskState;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.calendar.Calendar;
import nz.ac.canterbury.seng302.homehelper.exceptions.UnauthenticatedException;
import nz.ac.canterbury.seng302.homehelper.model.Pagination;
import nz.ac.canterbury.seng302.homehelper.service.*;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.DateTimeException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Controller responsible for handling browsing of renovation requests.
 */
@Controller
public class BrowseRenovationsController {
    private final Logger logger = LogManager.getLogger(getClass());
    private final UserService userService;
    private final RenovationService renovationService;
    private final CalendarService calendarService;
    private final PaginationService paginationService;
    private final TagService tagService;

    @Autowired
    public BrowseRenovationsController(UserService userService, RenovationService renovationService, CalendarService calendarService, PaginationService paginationService, TagService tagService) {
        this.userService = userService;
        this.renovationService = renovationService;
        this.calendarService = calendarService;
        this.paginationService = paginationService;
        this.tagService = tagService;
    }

//    /**
//     * Handles GET requests to browse public renovations.
//     *
//     * @param page     current page number
//     * @param gotoPage page to navigate to next
//     * @param model    the model to populate attributes for the view.
//     * @return the name of the browse renovation page template or a redirection link.
//     */

    /**
     * Handles HTTP GET requests to the /browse endpoint for displaying a paginated list
     * of public renovations.
     *
     * @param page the current page number to display, defaults to the first page
     * @param gotoPage an optional specific page to navigate to
     * @param search an optional search query string used to filter renovations by keyword
     * @param selectedTagList an optional list of tags used to filter renovations
     * @param model the Model object used to pass attributes to the view
     * @param request the HttpServletRequest object containing request data and parameters
     * @return the name of the view template to render
     */
    @GetMapping("/browse")
    public String getBrowseRenovations(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "gotoPage", required = false) String gotoPage,
            @RequestParam(name = "search", required = false, defaultValue = "") String search,
            @RequestParam(name = "selectedTagList", required = false) List<String> selectedTagList,
            Model model, HttpServletRequest request
    ) {
        logger.info("GET /browse");
        model.addAttribute("activeLink", "Browse Renovations");

        String normalizedSearch = search.trim();
        if (!normalizedSearch.isEmpty()) {
            model.addAttribute("searchUrl", "&search=" + normalizedSearch);
            model.addAttribute("search", normalizedSearch);
        }

        Function<Pageable, Page<Renovation>> pageSupplier = pageable ->
                renovationService.findPublicRenovations(search, selectedTagList, pageable);
        Pagination<Renovation> pagination = paginationService.paginate(page, gotoPage, pageSupplier, request);
        model.addAttribute("pagination", pagination);

        if (pagination.getItems().isEmpty()) {
            model.addAttribute("searchError", "No renovations match your search");
        }

        return "pages/renovation/browseRenovationsPage";
    }

    /**
     * Get an individual Renovation from Browse Renovations
     *
     * @param id                 Renovation ID
     * @param tab                Task/calendar tab
     * @param page               Pagination page number
     * @param gotoPage           Pagination page to go to
     * @param monthId            Current calendar month
     * @param yearId             Current calendar year
     * @param states             Task states
     * @param request            HTTP Request object
     * @param model              Model object
     * @return Individual renovation page
     * @throws NoResourceFoundException NoResourceFoundException
     */
    @GetMapping("/browse/{id}")
    public String getBrowseRenovation(@PathVariable(name = "id") long id,
                                      @RequestParam(name = "tab", required = false) String tab,
                                      @RequestParam(name = "page", defaultValue = "1") int page,
                                      @RequestParam(name = "gotoPage", required = false) String gotoPage,
                                      @RequestParam(name = "month", required = false) Integer monthId,
                                      @RequestParam(name = "year", required = false) Integer yearId,
                                      @RequestParam(name = "states", required = false) List<TaskState> states,
                                      HttpServletRequest request, Model model) throws NoResourceFoundException {
        Renovation renovation = renovationService.getRenovation(id)
                .orElseThrow(() -> new NoResourceFoundException(HttpMethod.GET, "Renovation not found"));
        model.addAttribute("states", states == null ? new ArrayList<>() : states);

        if (!renovation.getIsPublic()) {
            try {
                User user = UserUtil.getUserFromHttpServletRequest(userService, request);
                if (renovation.getUser().equals(user)) {
                    return "redirect:/myRenovations/" + id;
                }
            } catch (UnauthenticatedException ignored) {
            }
            throw new NoResourceFoundException(HttpMethod.GET, "Renovation not found");
        }

        Pagination<Task> pagination = paginationService.paginate(
                page,
                gotoPage,
                pageable -> renovationService.getTaskListFiltered(renovation.getId(), states, pageable),
                request);
        model.addAttribute("pagination", pagination);

        // generateCalendar will throw an error if yearId is too large or too small, or if year is not in [1, 12]
        try {
            Calendar calendar = calendarService.generateCalendar(yearId, monthId, List.of());
            model.addAttribute("calendar", calendar);
        } catch (DateTimeException exception) {
            logger.error("Generate calendar error: {}", exception.getMessage());

            // redirect the user to the same page they are on, but it will use the current month and year
            String redirectUrl = ServletUriComponentsBuilder.fromCurrentRequest()
                    .replaceQueryParam("year")
                    .replaceQueryParam("month")
                    .toUriString();

            return "redirect:" + redirectUrl;
        }

        model.addAttribute("renovation", renovation);
        model.addAttribute("tab", tab);
        return "pages/renovation/individualPublicRenovationPage";
    }
}
