package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.entity.calendar.Calendar;
import nz.ac.canterbury.seng302.homehelper.exceptions.PaginationException;
import nz.ac.canterbury.seng302.homehelper.exceptions.UnauthenticatedException;
import nz.ac.canterbury.seng302.homehelper.service.CalendarService;
import nz.ac.canterbury.seng302.homehelper.service.PaginationService;
import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.Pagination;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
import java.security.Principal;
import java.util.List;
import java.util.Map;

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

    /**
     * Handles GET requests to browse public renovations.
     *
     * @param page               current page number
     * @param gotoPage           page to navigate to next
     * @param model              the model to populate attributes for the view.
     * @param redirectAttributes redirection attributes
     * @return the name of the browse renovation page template or a redirection link.
     */
    @GetMapping("/browse")
    public String getBrowseRenovations(@RequestParam(name = "page", defaultValue = "1") int page,
                                       @RequestParam(name = "gotoPage", required = false) String gotoPage,
                                       @RequestParam(name = "search", required = false, defaultValue = "") String search,
                                       @RequestParam(name = "selectedTagList", required = false) List<String> selectedTagList,
                                       Model model, RedirectAttributes redirectAttributes, HttpServletRequest request) {
        Principal userPrincipal = request.getUserPrincipal();
        String redirect;
        Page<Renovation> renovations = Page.empty();
        if (selectedTagList != null && !selectedTagList.isEmpty()) {
            String normalizedSearch = search.trim().toLowerCase();
            redirect = Pagination.handlePagination(page, gotoPage, "/browse",
                    pageable -> tagService.getPublicRenovationsByTags(selectedTagList, selectedTagList.size(), normalizedSearch, pageable), model,
                    redirectAttributes, Map.of("search", normalizedSearch));
            Pageable pageable = PageRequest.of(page - 1, 3);
            renovations = tagService.getPublicRenovationsByTags(selectedTagList, selectedTagList.size(), normalizedSearch, pageable);
        } else {
            if (userPrincipal == null) {
                if (search.isEmpty()) {
                    redirect = Pagination.handlePagination(page, gotoPage, "/browse",
                            renovationService::getPublicRenovations, model,
                            redirectAttributes, Map.of());
                    Pageable pageable = PageRequest.of(page - 1, 3);
                    renovations = renovationService.getPublicRenovations(pageable);
                } else {
                    String normalizedSearch = search.trim().toLowerCase();
                    redirect = Pagination.handlePagination(page, gotoPage, "/browse",
                            pageable -> renovationService.getPublicRenovationsBySearch(normalizedSearch, pageable), model,
                            redirectAttributes, Map.of("search", normalizedSearch));
                    Pageable pageable = PageRequest.of(page - 1, 3);
                    renovations = renovationService.getPublicRenovationsBySearch(normalizedSearch, pageable);
                }
            } else {
                if (search.isEmpty()) {
                    redirect = Pagination.handlePagination(page, gotoPage, "/browse",
                            renovationService::getPublicRenovations, model,
                            redirectAttributes, Map.of());
                    Pageable pageable = PageRequest.of(page - 1, 3);
                    renovations = renovationService.getPublicRenovations(pageable);
                } else {
                    redirect = "redirect:/myRenovations?search=" + search;
                }
            }
        }

        if (renovations != null && renovations.isEmpty()) {
            // No search results
            model.addAttribute("searchError", "No renovations match your search");
        }
        if (redirect != null) {
            return redirect;
        }
        model.addAttribute("activeLink", "Browse Renovations");
        return "pages/renovation/browseRenovationsPage";
    }

    /**
     * Get an individual Renovation from Browse Renovations
     * @param id                        Renovation ID
     * @param tab                       Task/calendar tab
     * @param page                      Pagination page number
     * @param gotoPage                  Pagination page to go to
     * @param monthId                   Current calendar month
     * @param yearId                    Current calendar year
     * @param states                    Task states
     * @param request                   HTTP Request object
     * @param model                     Model object
     * @param redirectAttributes        Redirect attributes
     * @return                          Individual renovation page
     * @throws NoResourceFoundException NoResourceFoundException
     */
    @GetMapping("/browse/{id}")
    public String getBrowseRenovation(@PathVariable(name = "id") long id,
                                      @RequestParam(name = "tab", required = false) String tab,
                                      @RequestParam(name = "page", defaultValue = "1") int page,
                                      @RequestParam(name = "gotoPage", required = false) String gotoPage,
                                      @RequestParam(name = "month", required = false) Integer monthId,
                                      @RequestParam(name = "year", required = false) Integer yearId,
                                      @RequestParam(name = "states", required = false ) List<TaskState> states,
                                      HttpServletRequest request, Model model, RedirectAttributes redirectAttributes) throws NoResourceFoundException {
        Renovation renovation = renovationService.getRenovation(id)
                .orElseThrow(() -> new NoResourceFoundException(HttpMethod.GET, "Renovation not found"));
        model.addAttribute("states", states == null ? new ArrayList<>() : states);

        // redirect the user to the renovation page if it is theirs
            try {
                User user = UserUtil.getUserFromHttpServletRequest(userService, request);
                if (renovation.getUser().equals(user)) {
                    return "redirect:/myRenovations/" + id;
                }
            } catch (UnauthenticatedException ignored) {
                if(!renovation.getIsPublic()) {
                throw new NoResourceFoundException(HttpMethod.GET, "Renovation not found");}

            }


        try {
            Pagination<Task> paginate = paginationService.paginate(page,
                    gotoPage,
                    "/browse/" + id,
                    pageable -> renovationService.getTaskListFiltered(renovation.getId(), states == null ? new ArrayList<>() : states, pageable));
            model.addAttribute("pagination", paginate);
        } catch (PaginationException e) {
            return paginationService.handlePaginationException(request, redirectAttributes, e, page);
        }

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
