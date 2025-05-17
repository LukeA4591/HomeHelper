package nz.ac.canterbury.seng302.homehelper.controller.renovation;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.calendar.Calendar;
import nz.ac.canterbury.seng302.homehelper.exceptions.UnauthenticatedException;
import nz.ac.canterbury.seng302.homehelper.service.CalendarService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.List;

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

    @Autowired
    public IndividualRenovationController(UserService userService, RenovationService renovationService, CalendarService calendarService) {
        this.userService = userService;
        this.renovationService = renovationService;
        this.calendarService = calendarService;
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
}
