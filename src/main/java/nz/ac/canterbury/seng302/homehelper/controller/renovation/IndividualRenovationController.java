package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.entity.calendar.Calendar;
import nz.ac.canterbury.seng302.homehelper.entity.calendar.CalendarItem;
import nz.ac.canterbury.seng302.homehelper.exceptions.RenovationDetailsException;
import nz.ac.canterbury.seng302.homehelper.exceptions.TagException;
import nz.ac.canterbury.seng302.homehelper.exceptions.UnauthenticatedException;
import nz.ac.canterbury.seng302.homehelper.model.Pagination;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.service.*;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Controller;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.util.UriComponentsBuilder;


import java.security.Principal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;



/**
 * Controller responsible for handling individual renovation requests.
 */
@Controller
public class IndividualRenovationController {
    private final Logger logger = LoggerFactory.getLogger(getClass());
    private final UserService userService;
    private final RenovationService renovationService;
    private final CalendarService calendarService;
    private final RenovationRepository renovationRepository;
    private final TagService tagService;
    private final PaginationService paginationService;

    @Autowired
    public IndividualRenovationController(UserService userService, RenovationService renovationService, CalendarService calendarService, RenovationRepository renovationRepository, TagService tagService, PaginationService paginationService) {
        this.userService = userService;
        this.renovationService = renovationService;
        this.calendarService = calendarService;
        this.renovationRepository = renovationRepository;
        this.tagService = tagService;
        this.paginationService = paginationService;
    }

    /**
     * Handles GET requests for displaying the task calendar of an individual renovation.
     *
     * @param id       the ID of the renovation requesting the task calendar.
     * @param monthStr the month string of the calendar to show.
     * @param yearStr  the year string of the calendar to view.
     * @param dateStr  the date string of the calendar to view.
     * @param model    the model to populate attributes for the view.
     * @param request  the HTTP servlet request,
     * @return the name of the tasks calendar fragment template.
     * @throws UnauthenticatedException if the user is not unauthenticated.
     * @throws NoResourceFoundException if the renovation with the given ID was not found.
     */
    @GetMapping("/tasks-calendar/{id}")
    public String getIndividualRenovationTaskCalendar(@PathVariable long id,
                                                      @RequestParam(name = "month", required = false) String monthStr,
                                                      @RequestParam(name = "year", required = false) String yearStr,
                                                      @RequestParam(required = false) String dateStr,
                                                      @RequestParam(name = "states", required = false) List<TaskState> states,
                                                      Model model,
                                                      HttpServletRequest request
    ) throws NoResourceFoundException, UnauthenticatedException {
        logger.info("GET /myRenovations/{}/tasks-calendar - month={}, year={}", id, monthStr, yearStr);
        Renovation renovation = renovationService.getRenovation(id).stream().findFirst()
                .orElseThrow(() -> new NoResourceFoundException(HttpMethod.GET, "Renovation not found"));

        // prevent users access to a private renovations task calendar if they have not created it
        try {
            User user = UserUtil.getUserFromHttpServletRequest(userService, request);
            if (!renovation.getIsPublic() && renovation.getOwner() != user) {
                throw new NoResourceFoundException(HttpMethod.GET, "Renovation not found");
            }
        } catch (UnauthenticatedException ignored) {
        }

        BiFunction<LocalDate, LocalDate, List<CalendarItem>> itemsSupplier = (start, end) ->
                renovationService.getTasksByDateRangeAndStates(start, end, id, states).stream()
                        .map(task -> (CalendarItem) task)
                        .toList();
        Calendar calendar = calendarService.parseAndGenerateCalendar(yearStr, monthStr, dateStr, itemsSupplier);
        model.addAttribute("calendar", calendar);
        model.addAttribute("renovation", renovation);
        model.addAttribute("highlightedDate", dateStr);
        return "fragments/renovation/individualRenovationTasksCalendarFragment";
    }

    /**
     * Gets an individual renovation to be shown if the user owns the renovation
     *
     * @param id       the id of the renovation.
     * @param page     the current page of tasks to be shown.
     * @param gotoPage the page requested to go to entered on the form.
     * @param model    map-like representation of user email and error message
     * @param request  the request which we get the session from to carry over the user email from register page
     * @return thymeleaf template/redirection to be shown
     */
    @GetMapping("/myRenovations/{id}")
    public String getRenovation(@PathVariable(name = "id") long id,
                                @RequestParam(name = "tab", required = false) String tab,
                                @RequestParam(name = "page", defaultValue = "1") int page,
                                @RequestParam(name = "gotoPage", required = false) String gotoPage,
                                @RequestParam(name = "states", required = false) List<TaskState> states,
                                Model model, HttpServletRequest request
    ) throws NoResourceFoundException {
        logger.info("GET /myRenovations/{} - page {}", id, page);
        User user = UserUtil.getUserFromHttpServletRequest(userService, request);
        Renovation renovation = renovationService.getRenovationByIdAndUser(id, user).stream().findFirst()
                .orElseThrow(() -> new NoResourceFoundException(HttpMethod.GET, "Renovation not found"));
        model.addAttribute("states", states);

        Pagination<Task> pagination = paginationService.paginate(
                page,
                gotoPage,
                pageable -> renovationService.getTaskListFiltered(renovation.getId(), states, pageable),
                request);
        model.addAttribute("pagination", pagination);

        List<Expense> expenses = renovationService.getExpenses(renovation);
        model.addAttribute("expenseNumber", expenses.size());
        model.addAttribute("expenseTotal", renovationService.getExpenseTotal(expenses));

        String referer = request.getHeader("referer");
        if (referer != null && referer.contains("calendar")) {
            tab = "calendar";
        }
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

        model.addAttribute("renovation", renovation);
        model.addAttribute("tab", tab);
        return "pages/renovation/individualRenovationPage";
    }

    /**
     * PostMapping for setting a renovation to public or private
     *
     * @param id       the id of the renovation to change visibility
     * @param isPublic true if the renovation is to be public, false if it is to be private
     * @param request  the request sent, need to retrieve the user to ensure they own the renovation
     * @return redirect back to the renovation whose publicity was being changed
     */
    @PostMapping("/myRenovations/{id}/setVisibility")
    public String setRenovationVisibility(@PathVariable(name = "id") long id,
                                          @RequestParam(name = "isPublic") Boolean isPublic,
                                          HttpServletRequest request) {
        User user;
        try {
            user = UserUtil.getUserFromHttpServletRequest(userService, request);
        } catch (RuntimeException e) {
            return "redirect: /login";
        }
        List<Renovation> renovations = renovationService.getRenovationByIdAndUser(id, user);
        if (renovations.isEmpty()) {
            return "redirect:/notFound";
        }
        if (isPublic != null) {
            Renovation renovation = renovations.getFirst();
            renovation.setPublic(isPublic);
            renovationRepository.save(renovation);
        }
        return "redirect:/myRenovations/" + id;
    }

    /**
     * Gets a renovation form for editing a renovation
     *
     * @param id      the id of the renovation to be edited
     * @param model   the of the renovation with the prefilled information
     * @param request the request that is made to the server to find if a user is currently authenticated
     * @return the renovation form to edit a renovation, or a redirect to login if a user is not currently authenticated
     * or a redirect to the not found page if the renovation doesn't exit or doesn't belong to the user currently logged in
     */
    @GetMapping("myRenovations/{id}/editRenovation")
    public String editRenovation(@PathVariable(name = "id") long id,
                                 Model model, HttpServletRequest request) {
        Principal userPrincipal = request.getUserPrincipal();

        if (userPrincipal != null) {
            long userId = Long.parseLong(userPrincipal.getName());
            User user = userService.findUserById(userId);
            List<Renovation> renovations = renovationService.getRenovationByIdAndUser(id, user);
            if (renovations.isEmpty()) {
                return "redirect:/notFound";
            }
            Renovation renovation = renovations.get(0);
            model.addAttribute("renovation", renovation);
            model.addAttribute("location", renovation.getLocation());
            List<String> roomNames = new ArrayList<>();
            roomNames.add("");
            roomNames.addAll(renovation.getRooms().stream().map(Room::getName).toList());
            List<Long> roomIds = new ArrayList<>();
            roomIds.add(-1L);
            roomIds.addAll(renovation.getRooms().stream().map(Room::getId).toList());
            model.addAttribute("roomNames", roomNames);
            model.addAttribute("roomIds", roomIds);
            model.addAttribute("isNewRenovation", false);
            model.addAttribute("redirectedUrl", request.getHeader("Referer"));
            return "pages/renovation/createEditRenovationPage";
        }
        return "redirect:/login";
    }

    /**
     * Posts a renovation form from editing
     *
     * @param id                    the id of the renovation that has been edited
     * @param roomNames             a new list of room names for the renovation
     * @param roomIds               a list of roomIds with -1 if the room is a new room
     * @param model                 the model give the html if updating renovation is not successful
     * @param request               the request sent by the browser to get the authenticated user from
     * @param redirectedUrl         the url that directed the user to the edit page
     * @return the renovation form with errors shown if unsuccessful, or the renovation that was edited
     */
    @PostMapping("myRenovations/{id}/editRenovation")
    public String submitEditRenovation(@PathVariable(name = "id") long id,
                                       @ModelAttribute(name = "renovation") Renovation renovation,
                                       @RequestParam(name = "roomName[]", required = false) List<String> roomNames,
                                       @RequestParam(name = "roomIds[]", required = false) List<String> roomIds,
                                       @RequestParam(required = false) String redirectedUrl,
                                       @ModelAttribute("location") Location location,
                                       Model model, HttpServletRequest request) {
        Renovation renovationFromDB = renovationService.getRenovation(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatusCode.valueOf(404),
                        "Renovation with the provided ID was not found"));
        try {
            Principal userPrincipal = request.getUserPrincipal();
            long userId = Long.parseLong(userPrincipal.getName());
            User user = userService.findUserById(userId);
            renovationFromDB.setName(renovation.getName().trim());
            renovationFromDB.setDescription(renovation.getDescription().trim());
            renovationFromDB.setLocation(location);
            renovationService.saveRenovation(renovationFromDB, user);
            List<Room> rooms = renovationFromDB.getRooms();
            if (roomIds != null) {
                List<Long> roomIdLongs = roomIds.stream().map(Long::parseLong).toList();
                List<Long> roomsToRemove = rooms.stream()
                        .map(Room::getId)
                        .filter(roomId -> !roomIdLongs.contains(roomId))
                        .toList();
                for (Long roomId : roomsToRemove) {
                    renovationService.removeRoomFromRenovation(id, roomId);
                }
                if (!roomNames.isEmpty()) {
                    for (int i = 0; i < roomIdLongs.size(); i++) {
                        if (roomIdLongs.get(i) == -1L) {
                            String roomName = roomNames.get(i);
                            renovationService.addRoomToRenovation(id, roomName);
                        }
                    }
                }
            }
        } catch (RenovationDetailsException e) {
            model.addAttribute("renovation", renovation);
            model.addAttribute("roomNames", roomNames);
            model.addAttribute("roomIds", roomIds);
            model.addAttribute("location", location);
            model.addAttribute("isNewRenovation", false);
            model.addAttribute("redirectedUrl", redirectedUrl);

            // Add errors to model
            renovationService.populateErrors(location, model, e);
            return "pages/renovation/createEditRenovationPage";
        }

        return "redirect:" + (redirectedUrl != null ? redirectedUrl : "/myRenovations/" + id);
    }

    /**
     * POST method to create a new tag and add it to a renovation
     *
     * @param id                 the ID of the renovation
     * @param tagName            the name of the tag
     * @param request   HttpServletRequest object
     * @param redirectAttributes container for flash attributes used during a redirect
     * @return redirection string to the renovation page
     */
    @PostMapping("myRenovations/{id}")
    public String submitTag(
            @PathVariable(name = "id") long id,
            @RequestParam(name = "tagName") String tagName,
            HttpServletRequest request, RedirectAttributes redirectAttributes
    ) {
        Renovation renovation = renovationService.getRenovation(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatusCode.valueOf(404),
                        "Renovation with the provided ID was not found"));
        Tag newTag = new Tag(tagName.toLowerCase(), renovation);
        try {
            tagService.save(newTag);
            logger.info("Added tag '{}' to renovation {}", newTag.getTag(), newTag.getRenovation().getId());
        } catch (TagException e) {
            redirectAttributes.addFlashAttribute("tagError", e.getMessage());
        }
        return "redirect:" + request.getHeader("Referer");
    }

    /**
     * Delete a tag from renovation
     *
     * @param id                 the ID of the renovation
     * @param tagName            the name of the tag
     * @param request       HttpServletRequest object
     * @return redirection string to the renovation page
     */
    @PostMapping("myRenovations/{id}/deleteTag/")
    public String deleteTag(
            @PathVariable(name = "id") long id,
            @RequestParam(name = "tag") String tagName,
            HttpServletRequest request) {
        logger.info("POST /myRenovations/{id}/deleteTag/");
        List<Tag> tags = tagService.getByRenovationID(id);
        Tag tag = tags.stream().filter(t -> t.getTag().equals(tagName)).findFirst().orElse(null);
        if (tag != null) {
            tagService.remove(tag);
            logger.info("Removed tag '{}' from renovation {}", tag.getTag(), tag.getRenovation().getId());
        }
        return "redirect:" + request.getHeader("Referer");
    }

    /**
     * Retrieve Renovation Expenditures page.
     * @param id            Renovation ID
     * @param model         Model
     * @param request       HttpServletRequest
     * @return              Renovation Expenditures page
     */
    @GetMapping("myRenovations/{id}/expenditures")
    public String renovationExpenditures(
            @PathVariable(name = "id") long id,
            Model model,
            HttpServletRequest request) throws NoResourceFoundException {
        logger.info("GET /myRenovations/{}/expenditures", id);
        User user = UserUtil.getUserFromHttpServletRequest(userService, request);
        Renovation renovation = renovationService.getRenovationByIdAndUser(id, user).stream().findFirst()
                .orElseThrow(() -> new NoResourceFoundException(HttpMethod.GET, "Renovation not found"));
        List<Expense> expenses = renovationService.getExpenses(renovation);
        model.addAttribute("renovation", renovation);
        model.addAttribute("expenses", expenses);
        model.addAttribute("expenseTotal", renovationService.getExpenseTotal(expenses));

        return "pages/renovation/individualRenovationExpendituresPage";
    }

    /**
     * Temporary endpoint for working on charts.
     * TODO: Delete later
     */
    @GetMapping("charts/{id}")
    public String getChartPage(@PathVariable(name = "id") long id, Model model) {
        Renovation renovation = renovationService.getRenovation(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatusCode.valueOf(404),
                "Renovation with the provided ID was not found"));

        model.addAttribute("miscExpenses",
                renovationService.getExpenseTotalByCategory(renovation, ExpenseCategory.MISCELLANEOUS));
        model.addAttribute("miscBudget", "100");

        model.addAttribute("materialExpenses",
                renovationService.getExpenseTotalByCategory(renovation, ExpenseCategory.MATERIAL));
        model.addAttribute("materialBudget", "1000");

        model.addAttribute("labourExpenses",
                renovationService.getExpenseTotalByCategory(renovation, ExpenseCategory.LABOUR));
        model.addAttribute("labourBudget", "1000");

        model.addAttribute("equipmentExpenses",
                renovationService.getExpenseTotalByCategory(renovation, ExpenseCategory.EQUIPMENT));
        model.addAttribute("equipmentBudget", "1000");

        model.addAttribute("serviceExpenses",
                renovationService.getExpenseTotalByCategory(renovation, ExpenseCategory.PROFESSIONAL_SERVICES));
        model.addAttribute("serviceBudget", "100");

        model.addAttribute("permitExpenses",
                renovationService.getExpenseTotalByCategory(renovation, ExpenseCategory.PERMIT));
        model.addAttribute("permitBudget", "1000");

        model.addAttribute("cleanupExpenses",
                renovationService.getExpenseTotalByCategory(renovation, ExpenseCategory.CLEANUP));
        model.addAttribute("cleanupBudget", "1000");

        model.addAttribute("deliveryExpenses",
                renovationService.getExpenseTotalByCategory(renovation, ExpenseCategory.DELIVERY));
        model.addAttribute("deliveryBudget", "1000");

        return "pages/customCharts";
    }

}
