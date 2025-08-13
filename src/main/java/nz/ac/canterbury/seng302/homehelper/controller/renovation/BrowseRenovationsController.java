package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.component.AppConfig;
import nz.ac.canterbury.seng302.homehelper.entity.*;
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
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * Controller responsible for handling browsing of renovation requests.
 */
@Controller
public class BrowseRenovationsController {
    private final Logger logger = LogManager.getLogger(getClass());
    private final UserService userService;
    private final RenovationService renovationService;
    private final PaginationService paginationService;
    private final MemberService memberService;
    private final AppConfig appConfig;

    @Autowired
    public BrowseRenovationsController(UserService userService, RenovationService renovationService,
                                       PaginationService paginationService, AppConfig appConfig, MemberService memberService) {
        this.userService = userService;
        this.renovationService = renovationService;
        this.paginationService = paginationService;
        this.appConfig = appConfig;
        this.memberService = memberService;
    }

    /**
     * Handles HTTP GET requests to the /browse endpoint for displaying a paginated list
     * of public renovations.
     *
     * @param page              the current page number to display, defaults to the first page
     * @param gotoPage          an optional specific page to navigate to
     * @param search            an optional search query string used to filter renovations by keyword
     * @param tags              an optional list of tags used to filter renovations
     * @param onlyMine          an optional flag indicating whether to show only the users own renovations.
     * @param model             the Model object used to pass attributes to the view
     * @param request           the HttpServletRequest object containing request data and parameters
     * @return the name of the view template to render
     */
    @GetMapping("/browse")
    public String getBrowseRenovations(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "gotoPage", required = false) String gotoPage,
            @RequestParam(name = "search", required = false, defaultValue = "") String search,
            @RequestParam(name = "tags", required = false) List<String> tags,
            @RequestParam(defaultValue = "false") boolean onlyMine,
            Model model, HttpServletRequest request) {
        logger.info("GET /browse");
        model.addAttribute("activeLink", "Browse Renovations");
        model.addAttribute("onlyMine", onlyMine);

        String normalizedSearch = search.trim();
        if (!normalizedSearch.isEmpty()) {
            model.addAttribute("searchUrl", "&search=" + normalizedSearch);
        }
        model.addAttribute("search", normalizedSearch);
        model.addAttribute("tags", tags);

        Optional<User> user = onlyMine ? UserUtil.getOptionalUserFromHttpServletRequest(userService, request) : Optional.empty();
        if (onlyMine && user.isEmpty()) {
            return "redirect:" + appConfig.buildUriFromRequest(request)
                    .replaceQueryParam("onlyMine")
                    .build();
        }

        Function<Pageable, Page<Renovation>> pageSupplier = pageable ->
                onlyMine ?
                        renovationService.findUsersRenovations(user.get(), search, tags, pageable) :
                        renovationService.findPublicRenovations(search, tags, pageable);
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
     * @param id       Renovation ID
     * @param tab      Task/calendar tab
     * @param page     Pagination page number
     * @param gotoPage Pagination page to go to
     * @param states   Task states
     * @param request  HTTP Request object
     * @param model    Model object
     * @return Individual renovation page
     * @throws NoResourceFoundException NoResourceFoundException
     */
    @GetMapping("/browse/{id}")
    public String getBrowseRenovation(@PathVariable(name = "id") long id,
                                      @RequestParam(name = "tab", required = false) String tab,
                                      @RequestParam(name = "page", defaultValue = "1") int page,
                                      @RequestParam(name = "gotoPage", required = false) String gotoPage,
                                      @RequestParam(name = "states", required = false) List<TaskState> states,
                                      HttpServletRequest request, Model model) throws NoResourceFoundException {
        Renovation renovation = renovationService.getRenovation(id)
                .orElseThrow(() -> new NoResourceFoundException(HttpMethod.GET, "Renovation not found"));
        model.addAttribute("states", states == null ? new ArrayList<>() : states);
        User user = null;
        boolean isMember = false;

        try {
            user = UserUtil.getUserFromHttpServletRequest(userService, request);
            isMember = memberService.checkMembership(user, renovation);
        }  catch (UnauthenticatedException | NoResourceFoundException ignored) {}

        if (renovation.getOwner().equals(user)) {
            isMember = false;
        }

        if (!renovation.getIsPublic()) {
            if (!renovation.getOwner().equals(user)) {
                throw new NoResourceFoundException(HttpMethod.GET, "Renovation not found");
            }
        }

        Pagination<Task> pagination = paginationService.paginate(
                page,
                gotoPage,
                pageable -> renovationService.getTaskListFiltered(renovation.getId(), states, pageable),
                request);
        model.addAttribute("isMember", isMember);
        model.addAttribute("pagination", pagination);
        model.addAttribute("renovation", renovation);
        model.addAttribute("tab", tab);

        List<Expense> expenses = renovationService.getExpenses(renovation);
        model.addAttribute("expenseNumber", expenses.size());
        model.addAttribute("expenseTotal", renovationService.getExpenseTotal(expenses));

        return "pages/renovation/individualPublicRenovationPage";
    }
}
