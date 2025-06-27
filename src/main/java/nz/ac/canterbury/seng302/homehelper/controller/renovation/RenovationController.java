package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.Location;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.exceptions.RenovationDetailsException;
import nz.ac.canterbury.seng302.homehelper.model.NewPagination;
import nz.ac.canterbury.seng302.homehelper.service.NewPaginationService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * Controller for renovation form
 */
@Controller
public class RenovationController {
    private final Logger logger = LoggerFactory.getLogger(RenovationController.class);
    private final RenovationService renovationService;
    private final NewPaginationService paginationService;
    private final UserService userService;


    @Autowired
    public RenovationController(RenovationService renovationService, NewPaginationService paginationService, UserService userService) {
        this.renovationService = renovationService;
        this.paginationService = paginationService;
        this.userService = userService;
    }

    /**
     * Gets form to be displayed, includes the ability to display results of previous form when linked to from POST form
     * Also can limit displayed renovations based on search
     *
     * @param search   search string
     * @param page     current page number
     * @param gotoPage page to navigate to next
     * @param model    (map-like) representation of name, description for use in thymeleaf
     * @param request  the request sent by the browser to get the authenticated user from
     * @return thymeleaf myRenovations
     */
    @GetMapping("/myRenovations")
    public String getTemplate(
            @RequestParam(name = "search", required = false, defaultValue = "") String search,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "gotoPage", required = false) String gotoPage,
            Model model,
            HttpServletRequest request
    ) {
        logger.info("GET /myRenovations");
        model.addAttribute("activeLink", "My Renovations");

        // do we need to be able to search by tags here?
        User user = UserUtil.getUserFromHttpServletRequest(userService, request);
        Function<Pageable, Page<Renovation>> pageSupplier = pageable ->
                renovationService.findUsersRenovations(user, search, List.of(), pageable);
        NewPagination<Renovation> pagination = paginationService.paginate(page, gotoPage, pageSupplier, request);
        model.addAttribute("pagination", pagination);

        if (pagination.getItems().isEmpty()) {
            model.addAttribute("searchError", "No renovations match your search");
        }

        String normalizedSearch = search.trim();
        if (!normalizedSearch.isEmpty()) {
            model.addAttribute("searchUrl", "&search=" + normalizedSearch);
            model.addAttribute("search", normalizedSearch);
        }
        return "pages/renovation/myRenovationsPage";
    }

    /**
     * Posts a form response with name and description of renovation
     *
     * @param location Renovation Location
     * @param model    (map-like) representation of name, language and isJava boolean for use in thymeleaf,
     *                 with values being set to relevant parameters provided
     * @param request  the request sent by the browser to get the authenticated user from
     * @return thymeleaf ...
     */
    @PostMapping("/myRenovations/newRenovation")
    public String submitRenovation(@ModelAttribute("renovation") Renovation renovation,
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
                model.addAttribute("renovation", renovation);
                model.addAttribute("roomNames", roomNames);
                model.addAttribute("isNewRenovation", true);

                // Add error messages to model:
                renovationService.populateErrors(location, model, e);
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
            model.addAttribute("renovation", new Renovation("", ""));
            model.addAttribute("location", new Location());
            model.addAttribute("location", new Location());
            return "pages/renovation/createEditRenovationPage";
        }
        return "redirect:/login";
    }


}
