package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.entity.calendar.Calendar;
import nz.ac.canterbury.seng302.homehelper.exceptions.RenovationDetailsException;
import nz.ac.canterbury.seng302.homehelper.exceptions.TagException;
import nz.ac.canterbury.seng302.homehelper.exceptions.TaskDetailsExceptions;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.service.CalendarService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
import java.util.*;

/**
 * Controller for renovation form
 */
@Controller
public class RenovationController {
    private final RenovationService renovationService;
    private final UserService userService;
    private final TagService tagService;
    private final RenovationRepository renovationRepository;
    private final CalendarService calendarService;

    Logger logger = LoggerFactory.getLogger(RenovationController.class);

    @Autowired
    public RenovationController(RenovationService renovationService, UserService userService, TagService tagService, RenovationRepository renovationRepository, CalendarService calendarService) {
        this.renovationService = renovationService;
        this.userService = userService;
        this.tagService = tagService;
        this.renovationRepository = renovationRepository;
        this.calendarService = calendarService;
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
                model.addAttribute("isNewRenovation", true);
                return "pages/renovation/createEditRenovationPage";
            }
        }
        return "redirect:/login"; // This should theoretically never happen, but in the odd case that it does a user is pushed back to log in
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
}
