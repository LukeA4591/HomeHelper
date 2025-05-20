package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.entity.calendar.Calendar;
import nz.ac.canterbury.seng302.homehelper.exceptions.RenovationDetailsException;
import nz.ac.canterbury.seng302.homehelper.exceptions.TagException;
import nz.ac.canterbury.seng302.homehelper.exceptions.UnauthenticatedException;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.service.CalendarService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.security.Principal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static java.util.Objects.requireNonNullElse;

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

    @Autowired
    public IndividualRenovationController(UserService userService, RenovationService renovationService, CalendarService calendarService, RenovationRepository renovationRepository, TagService tagService) {
        this.userService = userService;
        this.renovationService = renovationService;
        this.calendarService = calendarService;
        this.renovationRepository = renovationRepository;
        this.tagService = tagService;
    }

    /**
     *
     *
     * @param id the ID of the renovation requesting the task calendar.
     * @param month the month of the calendar to show.
     * @param year the year of the calendar to view.
     * @param model the model to populate attributes for the view.
     * @param request the HTTP servlet request,
     * @return the name of the tasks calendar fragment template.
     * @throws UnauthenticatedException if the user is not unauthenticated.
     * @throws NoResourceFoundException if the renovation with the given ID was not found.
     */
    @GetMapping("/myRenovations/{id}/tasks-calendar")
    public String getIndividualRenovationTaskCalendar(@PathVariable long id,
                                                      @RequestParam(required = false) Integer month,
                                                      @RequestParam(required = false) Integer year,
                                                      @RequestParam(required = false) String dateStr,
                                                      Model model,
                                                      HttpServletRequest request
    ) throws NoResourceFoundException, UnauthenticatedException {
        logger.info("GET /myRenovations/{}/tasks-calendar - month={}, year={}, day={}", id, month, year, dateStr);
        User user = UserUtil.getUserFromHttpServletRequest(userService, request);
        Renovation renovation = renovationService.getRenovationByIdAndUser(id, user).stream().findFirst()
                .orElseThrow(() -> new NoResourceFoundException(HttpMethod.GET, "Renovation not found"));

        try {
            if ((month == null || year == null) && dateStr != null) {
                LocalDate date = LocalDate.parse(dateStr);
                year = date.getYear();
                month = date.getMonthValue();
                logger.info("YEAR={}, MONTH={}", year, month);
            }
            Calendar calendar = calendarService.generateTasksCalendar(
                    renovation,
                    requireNonNullElse(year, LocalDate.now().getYear()),
                    requireNonNullElse(month, LocalDate.now().getMonthValue()));
            model.addAttribute("calendar", calendar);
            model.addAttribute("renovation", renovation);
            // Convert strings to integers
            if(dateStr != null) {
                model.addAttribute("highlightedDate", dateStr);
            }


        } catch (DateTimeException exception) {
            logger.error("Generate calendar error: {}", exception.getMessage());
        }

        return "fragments/renovation/individualRenovationTasksCalendarFragment";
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
                                @RequestParam(name = "states", required = false) List<TaskState> states,
                                Model model, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        logger.info("GET /myRenovations/" + id + " - page {}", page);
        User user = UserUtil.getUserFromHttpServletRequest(userService, request);
        List<Renovation> renovations = renovationService.getRenovationByIdAndUser(id, user);
        if (renovations.isEmpty()) {
            return "redirect:/notFound";
        }
        Renovation renovation = renovations.get(0);
        model.addAttribute("renovation", renovation);
        model.addAttribute("states", states);


        String redirect = Pagination.handlePagination(page,
                gotoPage,
                "/myRenovations/" + id,
                (pageable) -> renovationService.getTaskListFiltered(renovation.getId(), states, pageable),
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
        Tag newTag = new Tag(tagName.toLowerCase(), renovation);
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
