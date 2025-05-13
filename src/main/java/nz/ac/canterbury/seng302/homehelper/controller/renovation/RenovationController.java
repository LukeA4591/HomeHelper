package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.entity.calendar.Calendar;
import nz.ac.canterbury.seng302.homehelper.exceptions.LocationException;
import nz.ac.canterbury.seng302.homehelper.exceptions.RenovationDetailsException;
import nz.ac.canterbury.seng302.homehelper.exceptions.TagException;
import nz.ac.canterbury.seng302.homehelper.exceptions.TaskDetailsExceptions;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.service.*;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.security.Principal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.*;

/**
 * Controller for renovation form
 */
@Controller
public class RenovationController {
    private final RenovationService renovationService;
    private final UserService userService;
    private final TaskRepository taskRepository;
    private final TagService tagService;
    private final RenovationRepository renovationRepository;
    private final CalendarService calendarService;
    private final LocationService locationService;

    Logger logger = LoggerFactory.getLogger(RenovationController.class);

    @Autowired
    public RenovationController(RenovationService renovationService, UserService userService, TaskRepository taskRepository,
                                TagService tagService, RenovationRepository renovationRepository, CalendarService calendarService,
                                LocationService locationService) {
        this.renovationService = renovationService;
        this.userService = userService;
        this.taskRepository = taskRepository;
        this.tagService = tagService;
        this.renovationRepository = renovationRepository;
        this.calendarService = calendarService;
        this.locationService = locationService;
    }

    /**
     * Gets form to be displayed, includes the ability to display results of previous form when linked to from POST form
     * Also can limit displayed renovations based on search
     * @param renovationName            previous name entered into form to be displayed
     * @param renovationDescription     previous description entered into form to be displayed
     * @param search                    search string
     * @param page                      current page number
     * @param gotoPage                  page to navigate to next
     * @param model                     (map-like) representation of name, description for use in thymeleaf
     * @param request                   the request sent by the browser to get the authenticated user from
     * @param redirectAttributes        redirection attributes
     * @return                          thymeleaf myRenovations
     */
    @GetMapping("/myRenovations")
    public String getTemplate(@RequestParam(name = "renovationName", defaultValue = "") String renovationName,
                              @RequestParam(name = "renovationDescription", required = false, defaultValue = "") String renovationDescription,
                              @RequestParam(name = "search", required = false, defaultValue = "") String search,
                              @RequestParam(name = "page", defaultValue = "1") int page,
                              @RequestParam(name = "gotoPage", required = false) String gotoPage,
                              Model model, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        logger.info("GET /myRenovations");
        Principal userPrincipal = request.getUserPrincipal();
        // Check user is logged in
        if (userPrincipal != null) {
            long id = Long.parseLong(userPrincipal.getName());
            User user = userService.findUserById(id);
            model.addAttribute("activeLink", "My Renovations");
            model.addAttribute("renovationName", renovationName);
            model.addAttribute("renovationDescription", renovationDescription);
            model.addAttribute("errorMessage", "");

            Page<Renovation> renovations;
            String normalizedSearch = search.trim().toLowerCase();

            if (!normalizedSearch.isEmpty()) {
                //Search string provided; show Renovations that match query

                String redirect = Pagination.handlePagination(page, gotoPage, "/myRenovations",
                        pageable -> renovationService.getRenovationsBySearch(normalizedSearch, user, pageable),
                        model, redirectAttributes, Map.of("search", normalizedSearch));

                if (redirect != null) {
                    // Something about request was wrong, return error message
                    return redirect;
                }

                // Get Renovations
                Pageable pageable = PageRequest.of(page - 1, 3);
                renovations = renovationService.getRenovationsBySearch(normalizedSearch, user, pageable);
                if (renovations.isEmpty()) {
                    // No search results
                    model.addAttribute("searchError", "No renovations match your search");
                }

                model.addAttribute("search", normalizedSearch);
                model.addAttribute("searchUrl", "&search=" + normalizedSearch);

            } else {
                // Search string not provided; display all Renovations for user

                String redirect = Pagination.handlePagination(page, gotoPage, "/myRenovations",
                        (pageable) -> renovationService.getUserRenovations(user, pageable),
                        model, redirectAttributes, Map.of("search", normalizedSearch));

                if (redirect != null) {
                    // Return error message
                    return redirect;
                }

                // Get Renovations
                Pageable pageable = PageRequest.of(page - 1, 3);
                renovations = renovationService.getUserRenovations(user, pageable);
            }

            model.addAttribute("renovations", renovations);
            model.addAttribute("roomNames", new ArrayList<>());
            model.addAttribute("renovationId", null);
            return "pages/renovation/myRenovationsPage";
        }
        // User not logged in
        return "redirect:/login";
    }

    /**
     * Posts a form response with name and description of renovation
     *
     * @param renovationName        name of Renovation
     * @param renovationDescription Renovation Description
     * @param location Renovation Location
     * @param model                 (map-like) representation of name, language and isJava boolean for use in thymeleaf,
     *                              with values being set to relevant parameters provided
     * @param request               the request sent by the browser to get the authenticated user from
     * @return thymeleaf ...
     */
    @PostMapping("/myRenovations/newRenovation")
    public String submitRenovation(@RequestParam(name = "renovationName") String renovationName,
                                   @RequestParam(name = "renovationDescription") String renovationDescription,
                                   @RequestParam(name = "roomName[]", required = false) List<String> roomNames,
                                   @ModelAttribute("location") Location location,
                                   Model model, HttpServletRequest request) {
        logger.info("POST /myRenovations");
        Principal userPrincipal = request.getUserPrincipal();
        logger.info(String.valueOf(location));
        if (userPrincipal != null) {
            long id = Long.parseLong(userPrincipal.getName());
            User user = userService.findUserById(id);
            try {
                Renovation renovation = new Renovation(renovationName.trim().replaceAll("\s\s+", " "), renovationDescription);
                renovation.setUser(user);
                renovation.setLocation(location);
                renovationService.saveRenovation(renovation, user);
                for (String room : roomNames) {
                    renovationService.addRoomToRenovation(renovation.getId(), room);
                }
                Pageable page = PageRequest.of(1, 3);
                model.addAttribute("renovations", renovationService.getUserRenovations(user, page));
                model.addAttribute("activeLink", "My Renovations");
                return "redirect:/myRenovations/" + renovation.getId();
            } catch (RenovationDetailsException e) {
                model.addAttribute("renovationName", renovationName.trim());
                model.addAttribute("renovationDescription", renovationDescription.trim());
                model.addAttribute("roomNames", roomNames);
                model.addAttribute("location", location);
                if (!e.getNameErrorMessage().isEmpty()) {
                    model.addAttribute("renovationNameError", e.getNameErrorMessage());
                }
                if (!e.getDescriptionErrorMessage().isEmpty()) {
                    model.addAttribute("renovationDescriptionError", e.getDescriptionErrorMessage());
                }
                if (!e.getStreetError().isEmpty()) {
                    model.addAttribute("renovationStreetError", e.getStreetError());
                }
                if (!e.getSuburbError().isEmpty()) {
                    model.addAttribute("renovationSuburbError", e.getSuburbError());
                }
                if (!e.getCityError().isEmpty()) {
                    model.addAttribute("renovationCityError", e.getCityError());
                }
                if (!e.getPostcodeError().isEmpty()) {
                    model.addAttribute("renovationPostcodeError", e.getPostcodeError());
                }
                if (!e.getCountryError().isEmpty()) {
                    model.addAttribute("renovationCountryError", e.getCountryError());
                }
                if (!e.getFieldError().isEmpty()) {
                    model.addAttribute("renovationFieldError", e.getFieldError());
                }
                model.addAttribute("isNewRenovation", true);
                return "pages/renovation/createEditRenovationPage";
            }
        }
        return "redirect:/login"; // This should theoretically never happen, but in the odd case that it does a user is pushed back to log in
    }

    /**
     * Gets an individual renovation to be shown if the user owns the renovation
     *
     * @param id                 the id of the renovation.
     * @param page               the current page of tasks to be shown.
     * @param gotoPage           the page requested to go to entered on the form.
     * @param model              map-like representation of user email and error message
     * @param request            the request which we get the session from to carry over the user email from register page
     * @param redirectAttributes sends a success message to the sign-in page
     * @return thymeleaf template/redirection to be shown
     */
    @GetMapping("/myRenovations/{id}")
    public String getRenovation(@PathVariable(name = "id") long id,
                                @RequestParam(name = "tab", required = false) String tab,
                                @RequestParam(name = "page", defaultValue = "1") int page,
                                @RequestParam(name = "gotoPage", required = false) String gotoPage,
                                @RequestParam(name = "month", required = false) Integer monthId,
                                @RequestParam(name = "year", required = false) Integer yearId,
                                Model model, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        logger.info("GET /myRenovations/" + id + " - page {}", page);

        User user = UserUtil.getUserFromHttpServletRequest(userService, request);
        List<Renovation> renovations = renovationService.getRenovationByIdAndUser(id, user);
        if (renovations.isEmpty()) {
            return "redirect:/notFound";
        }
        Renovation renovation = renovations.get(0);
        model.addAttribute("renovation", renovation);

        String redirect = Pagination.handlePagination(page,
                gotoPage,
                "/myRenovations/" + id,
                (pageable) -> renovationService.getTaskList(renovation.getId(), pageable),
                model,
                redirectAttributes, Map.of("search", ""));
        if (redirect != null) {
            return redirect;
        }

        if (monthId == null)
            monthId = LocalDate.now().getMonthValue();
        if (yearId == null)
            yearId = LocalDate.now().getYear();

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

        model.addAttribute("tab", tab);
        model.addAttribute("tags", renovation.getTags());
        model.addAttribute("numberOfTags", renovation.getTags().size());
        return "pages/renovation/individualRenovationPage";
    }

    /**
     * A post mapping to delete a renovation
     *
     * @param id    the id of the renovation to delete
     * @param model the model only has which link to show as active
     * @return a redirect to my renovations
     */
    @PostMapping("/delete")
    public String deleteRenovation(@RequestParam(name = "renovationInstance") String id, Model model) {
        Optional<Renovation> renovation = renovationService.findRenovation(Long.parseLong(id));
        if (renovation.isPresent()) {
            Renovation r = renovation.get();
            renovationService.removeRenovation(r);
            logger.info("POST /delete");
        } else {
            logger.info("Renovation not found");
        }
        model.addAttribute("activeLink", "My Renovations");
        return "redirect:/myRenovations";
    }

    /**
     * PostMapping for setting a renovation to public or private
     * @param id the id of the renovation to change visibility
     * @param isPublic true if the renovation is to be public, false if it is to be private
     * @param request the request sent, need to retrieve the user to ensure they own the renovation
     * @return redirect back to the renovation whose publicity was being changed
     */
    @PostMapping("/myRenovations/{id}/setVisibility")
    public String setRenovationVisibility(@PathVariable(name="id") long id,
                                          @RequestParam(name="isPublic") Boolean isPublic,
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
     * Gets the task form to display
     * @param id the id of the renovation the task is for
     * @param dueDate the due date for the task if task form was accessed via the calendar
     * @param model model to add information needed in the html:
     *              - the renovation this task is for
     *              - the title for the form
     *              - the name for the submit button
     *              - the tasks due date if accessed via the calendar
     * @return the task form
     */
    @GetMapping("/myRenovations/{id}/newTask")
    public String getTaskForm(@PathVariable(name = "id") long id,
                              @RequestParam(name = "taskDueDate", required = false) String dueDate,
                              Model model) {
        Renovation renovation = renovationService.getRenovation(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatusCode.valueOf(404),
                        "Renovation with the provided ID was not found"));
        model.addAttribute("renovation", renovation);
        model.addAttribute("isNewTask", true);
        model.addAttribute("formTitle", "Add Task");
        model.addAttribute("buttonName", "Create");
        model.addAttribute("taskDueDate", dueDate);

        return "pages/renovation/createEditTaskPage";
    }

    /**
     * Gets fields from form to save task to renovation
     *
     * @param id          the id of the renovation
     * @param name        the name of the task
     * @param description the description of the task
     * @param dueDate     the due date of the task
     * @param roomIds     the ids of the rooms the task is associated with
     * @param dateInvalid a string that will be empty if the date is valid and non-empty if invalid
     * @param model       a model of the renovation to return as well as the task
     * @return a redirection to the individual renovation the task is associated with if creation is successful, or the task form with the errors on the task form visiable
     */
    @PostMapping("/myRenovations/{id}/newTask")
    public String submitTaskForm(@PathVariable(name = "id") long id,
                                 @RequestParam(name = "taskName") String name,
                                 @RequestParam(name = "taskDescription") String description,
                                 @RequestParam(name = "taskDueDate", required = false) String dueDate,
                                 @RequestParam(name = "roomId", required = false) List<Long> roomIds,
                                 @RequestParam(name = "dateInvalid") String dateInvalid,
                                 Model model) {
        Renovation renovation = renovationService.getRenovation(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatusCode.valueOf(404),
                        "Renovation with the provided ID was not found"));
        try {
            Task task = new Task(renovation, name.trim(), description.trim(), "house.png");
            // ChatGPT was used to understand how the passing of the roomIds work with checkboxes, but it did not code this
            if (roomIds != null) {
                for (long roomId : roomIds) {
                    Room room = renovationService.findRoom(roomId)
                            .orElseThrow(() -> new ResponseStatusException(HttpStatusCode.valueOf(404)));
                    task.addRoom(room);
                }
            }
            if (!dateInvalid.isEmpty()) {
                renovationService.saveTask(id, task, dateInvalid);
            } else {
                renovationService.saveTask(id, task, dueDate);
            }
            return "redirect:/myRenovations/{id}";
        } catch (TaskDetailsExceptions e) {
            model.addAttribute("renovation", renovation);
            model.addAttribute("taskName", name.trim());
            model.addAttribute("taskDescription", description.trim());
            model.addAttribute("taskDueDate", dueDate);
            model.addAttribute("roomIds", roomIds);
            if (!e.getNameErrorMessage().isEmpty())
                model.addAttribute("taskNameError", e.getNameErrorMessage());
            if (!e.getDescriptionErrorMessage().isEmpty())
                model.addAttribute("taskDescriptionError", e.getDescriptionErrorMessage());
            if (!e.getDueDateErrorMessage().isEmpty())
                model.addAttribute("taskDueDateError", e.getDueDateErrorMessage());
            model.addAttribute("isNewTask", true);
            return "pages/renovation/createEditTaskPage";
        }

    }

    /**
     * Gets the submitted icon change and redirects back to the renovation view
     *
     * @return thymeleaf individual renovation
     */
    @PostMapping("/myRenovations/{id}/saveIcon")
    public String submitTaskIcon(@PathVariable(name = "id") long id,
                                 @RequestParam(name = "taskId") long taskId,
                                 @RequestParam(name = "selectedIcon") String imageFilename) {
        Task task = renovationService.getTask(taskId);
        if (imageFilename != null) {
            task.setIconFileName(imageFilename);
            LocalDate dueDate = task.getDueDate();
            String dueDateString = null;
            if (dueDate != null) {
                dueDateString = dueDate.toString();
            }
            renovationService.saveTask(id, task, dueDateString);
        }
        return "redirect:/myRenovations/" + id;

    }

    /**
     * When a renovation is not found a user is redirected to this page
     *
     * @return the not found page
     */
    @GetMapping("/notFound")
    public String notFound() {
        logger.info("GET /notFound");
        return "pages/notFoundPage";
    }

    /**
     * Gets task form to display, inserts into to model task details
     *
     * @param renovationId the id of the renovation this task is associated with
     * @param taskId       the id of the task that is being edited
     * @param model        the model of what to display on the edit form
     * @param pageReferer  the referer which contains the page number the task to be edited was on
     * @return the task form
     */
    @GetMapping("/myRenovations/{id}/editTask/{taskId}")
    public String getEditTaskForm(@PathVariable(name = "id") long renovationId,
                                  @PathVariable(name = "taskId") long taskId,
                                  @RequestHeader(value = "Referer", required = false) String pageReferer,
                                  Model model) {
        Renovation renovation = renovationService.getRenovation(renovationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatusCode.valueOf(404),
                        "Renovation with the provided ID was not found"));
        model.addAttribute("renovation", renovation);
        Task task = renovationService.getTask(taskId);
        // ChatGPT was used to understand a referer
        int page = 1;
        if (pageReferer != null && pageReferer.contains("page=")) {
            try {
                page = Integer.parseInt(pageReferer.replaceAll(".*page=(\\d+).*", "$1"));
            } catch (NumberFormatException e) {
                // Leave page as 1
            }
        }
        model.addAttribute("task", task);
        model.addAttribute("taskName", task.getName().trim());
        model.addAttribute("taskDescription", task.getDescription().trim());
        model.addAttribute("taskDueDate", task.getDueDate());
        List<Long> roomIds = task.getRooms().stream().map(Room::getId).toList();
        model.addAttribute("roomIds", roomIds);
        model.addAttribute("isNewTask", false);
        model.addAttribute("pageNumber", page);
        return "pages/renovation/createEditTaskPage";
    }

    /**
     * Posts details from task form, edits a task.
     *
     * @param id          the id of the renovation
     * @param taskId      the id of the task
     * @param name        the name of the task from the edited form
     * @param description the description of the task from the edited form
     * @param dueDate     the due date of the task from the edited form
     * @param roomIds     a list of the ids of the rooms that are associated with the task
     * @param pageNumber  the page number the task the user edited was on
     * @param dateInvalid a string that will be empty if the date is valid and non-empty if invalid
     * @param model       the model of the task information to display if there is an error in the form
     * @return if there are no errors in the form redirect to the individual renovation, or the task form with errors preventing submission
     */
    @PostMapping("/myRenovations/{id}/editTask/{taskId}")
    public String submitEditTaskForm(@PathVariable(name = "id") long id,
                                     @PathVariable(name = "taskId") long taskId,
                                     @RequestParam(name = "taskName") String name,
                                     @RequestParam(name = "taskDescription") String description,
                                     @RequestParam(name = "taskDueDate", required = false) String dueDate,
                                     @RequestParam(name = "roomId", required = false) List<Long> roomIds,
                                     @RequestParam(name = "pageNumber") int pageNumber,
                                     @RequestParam(name = "dateInvalid") String dateInvalid,
                                     Model model) {

        Renovation renovation = renovationService.getRenovation(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatusCode.valueOf(404),
                        "Renovation with the provided ID was not found"));
        Task task = renovationService.getTask(taskId);
        try {
            task.setName(name);
            task.setDescription(description);
            if (roomIds != null) {
                for (long roomId : roomIds) {
                    Room room = renovationService.findRoom(roomId)
                            .orElseThrow(() -> new ResponseStatusException(HttpStatusCode.valueOf(404)));
                    task.addRoom(room);
                }
            } else {
                task.setRooms(null);
            }
            if (!dateInvalid.isEmpty()) {
                renovationService.saveTask(id, task, dateInvalid);
            } else {
                renovationService.saveTask(id, task, dueDate);
            }
            return "redirect:/myRenovations/" + id + "?page=" + pageNumber;
        } catch (TaskDetailsExceptions e) {
            model.addAttribute("renovation", renovation);
            model.addAttribute("task", task);
            model.addAttribute("taskName", name.trim());
            model.addAttribute("taskDescription", description.trim());
            model.addAttribute("taskDueDate", dueDate);
            model.addAttribute("roomIds", roomIds);
            model.addAttribute("pageNumber", pageNumber);
            if (!e.getNameErrorMessage().isEmpty())
                model.addAttribute("taskNameError", e.getNameErrorMessage());
            if (!e.getDescriptionErrorMessage().isEmpty())
                model.addAttribute("taskDescriptionError", e.getDescriptionErrorMessage());
            if (!e.getDueDateErrorMessage().isEmpty())
                model.addAttribute("taskDueDateError", e.getDueDateErrorMessage());
            model.addAttribute("isNewTask", false);
            return "pages/renovation/createEditTaskPage";
        }
    }

    /**
     * Gets a new renovation form
     *
     * @param model   the model of if this is a new renovation to adjust elements in the html
     * @param request the request that is made to the server to find if a user is currently authenticated
     * @return the renovation form for a new renovation, or a redirect to login if a user is not currently authenticated
     */
    @GetMapping("/myRenovations/newRenovation")
    public String getNewRenovationForm(Model model, HttpServletRequest request) {
        logger.info("GET /myRenovations/newRenovation");
        Principal userPrincipal = request.getUserPrincipal();
        if (userPrincipal != null) {
            model.addAttribute("isNewRenovation", true);
            model.addAttribute("location", new Location());
            return "pages/renovation/createEditRenovationPage";
        }
        return "redirect:/login";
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
            model.addAttribute("renovationName", renovation.getName());
            model.addAttribute("renovationDescription", renovation.getDescription());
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
            return "pages/renovation/createEditRenovationPage";
        }
        return "redirect:/login";
    }

    /**
     * Posts a renovation form from editing
     *
     * @param id                    the id of the renovation that has been edited
     * @param renovationName        the new name for the renovation
     * @param renovationDescription the new description for the renovation
     * @param roomNames             a new list of room names for the renovation
     * @param roomIds               a list of roomIds with -1 if the room is a new room
     * @param model                 the model give the html if updating renovation is not successful
     * @param request               the request sent by the browser to get the authenticated user from
     * @return the renovation form with errors shown if unsuccessful, or the renovation that was edited
     */
    @PostMapping("myRenovations/{id}/editRenovation")
    public String submitEditRenovation(@PathVariable(name = "id") long id,
                                       @RequestParam(name = "renovationName") String renovationName,
                                       @RequestParam(name = "renovationDescription") String renovationDescription,
                                       @RequestParam(name = "roomName[]", required = false) List<String> roomNames,
                                       @RequestParam(name = "roomIds[]", required = false) List<String> roomIds,
                                       @ModelAttribute("location") Location location,
                                       Model model, HttpServletRequest request) {
        Renovation renovation = renovationService.getRenovation(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatusCode.valueOf(404),
                        "Renovation with the provided ID was not found"));
        try {
            Principal userPrincipal = request.getUserPrincipal();
            long userId = Long.parseLong(userPrincipal.getName());
            User user = userService.findUserById(userId);
            renovation.setName(renovationName.trim());
            renovation.setDescription(renovationDescription.trim());
            renovation.setLocation(location);
            renovationService.saveRenovation(renovation, user);
            List<Room> rooms = renovation.getRooms();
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
            model.addAttribute("renovationName", renovationName.trim());
            model.addAttribute("renovationDescription", renovationDescription.trim());
            model.addAttribute("roomNames", roomNames);
            model.addAttribute("roomIds", roomIds);
            model.addAttribute("location", location);
            if (!e.getNameErrorMessage().isEmpty()) {
                model.addAttribute("renovationNameError", e.getNameErrorMessage());
            }
            if (!e.getDescriptionErrorMessage().isEmpty()) {
                model.addAttribute("renovationDescriptionError", e.getDescriptionErrorMessage());
            }
            model.addAttribute("isNewRenovation", false);
            return "pages/renovation/createEditRenovationPage";
        }
        return "redirect:/myRenovations/" + id;
    }

    /**
     * POST method to create a new tag and add it to a renovation
     * @param id        Renovation ID
     * @param tagName   Tag string
     * @param model     Model object
     * @param request   HttpServletRequest object
     * @return          Redirect to renovation page
     */
    @PostMapping("myRenovations/{id}")
    public String submitTag(@PathVariable(name = "id") long id,
                            @RequestParam(name = "tagName") String tagName,
                            Model model, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        Renovation renovation = renovationService.getRenovation(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatusCode.valueOf(404),
                        "Renovation with the provided ID was not found"));
        Tag newTag = new Tag(tagName, renovation);
        try {
            tagService.save(newTag);
            logger.info("Added tag '{}' to renovation {}", newTag.getTag(), newTag.getRenovation().getId());
        } catch (TagException e) {
            redirectAttributes.addFlashAttribute("tagError", e.getMessage());
        }
        return "redirect:/myRenovations/" + id;
    }

    /**
     * Delete a tag from renovation
     * @param id            Renovation ID
     * @param tagName       Tag text
     * @param model         Model object
     * @param request       HttpServletRequest object
     * @return              Redirect to renovation page
     */
    @PostMapping("myRenovations/{id}/deleteTag/")
    public String deleteTag(@PathVariable(name = "id") long id,
                            @RequestParam(name = "tag") String tagName,
                            Model model, HttpServletRequest request) {
        logger.info("POST /myRenovations/{id}/deleteTag/");
        List<Tag> tags = tagService.getByRenovationID(id);
        Tag tag = tags.stream().filter(t -> t.getTag().equals(tagName)).findFirst().orElse(null);
        if (tag != null) {
            tagService.remove(tag);
            logger.info("Removed tag '{}' from renovation {}", tag.getTag(), tag.getRenovation().getId());
        }
        return "redirect:/myRenovations/" + id;
    }
}
