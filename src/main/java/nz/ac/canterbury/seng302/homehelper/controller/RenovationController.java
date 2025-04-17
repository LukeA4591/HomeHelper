package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.exceptions.RenovationDetailsException;
import nz.ac.canterbury.seng302.homehelper.exceptions.TaskDetailsExceptions;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.Query;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Pageable;

import java.security.Principal;
import java.time.LocalDate;
import java.util.*;

import static java.lang.Integer.parseInt;

/**
 * Controller for renovation form
 */
@Controller
public class RenovationController {
    Logger logger = LoggerFactory.getLogger(RenovationController.class);
    private final RenovationService renovationService;
    private final UserService userService;

    @Autowired
    public RenovationController(RenovationService renovationService, UserService userService) {
        this.renovationService = renovationService;
        this.userService = userService;
    }


    /**
     * Gets form to be displayed, includes the ability to display results of previous form when linked to from POST form
     *
     * @param renovationName        previous name entered into form to be displayed
     * @param renovationDescription previous description entered into form to be displayed
     * @param model                 (map-like) representation of name, description for use in thymeleaf
     * @return thymeleaf myRenovations
     */
    @GetMapping("/myRenovations")
    public String getTemplate(@RequestParam(name = "renovationName", defaultValue = "") String renovationName,
                              @RequestParam(name = "renovationDescription", required = false, defaultValue = "") String renovationDescription,
                              Model model, HttpServletRequest request) {
        logger.info("GET /myRenovations");
        Principal userPrincipal = request.getUserPrincipal();
        logger.info("userPrincipal: " + userPrincipal);
        if (userPrincipal != null) {
            long id = Long.parseLong(userPrincipal.getName());
            User user = userService.findUserById(id);
            model.addAttribute("activeLink", "My Renovations");
            model.addAttribute("renovationName", renovationName);
            model.addAttribute("renovationDescription", renovationDescription);
            model.addAttribute("errorMessage", "");
            model.addAttribute("renovations", renovationService.getUserRenovations(user));
            model.addAttribute("roomNames", new ArrayList<>());
            model.addAttribute("renovationId", null);
            return "myRenovations";
        }
        return "redirect:/login";
    }


    /**
     * Posts a form response with name and description of renovation
     *
     * @param renovationName        name of Renovation
     * @param renovationDescription Renovation Description
     * @param model                 (map-like) representation of name, language and isJava boolean for use in thymeleaf,
     *                              with values being set to relevant parameters provided
     * @return thymeleaf ...
     */
    @PostMapping("/myRenovations/newRenovation")
    public String submitRenovation(@RequestParam(name = "renovationName") String renovationName,
                                   @RequestParam(name = "renovationDescription") String renovationDescription,
                                   @RequestParam(name = "roomName[]", required = false) List<String> roomNames,
                                   Model model, HttpServletRequest request) {
        logger.info("POST /myRenovations");
        Principal userPrincipal = request.getUserPrincipal();
        if (userPrincipal != null) {
            long id = Long.parseLong(userPrincipal.getName());
            User user = userService.findUserById(id);
            try {
                Renovation renovation = new Renovation(renovationName.trim().replaceAll("\s\s+", " "), renovationDescription);
                renovation.setUser(user);
                renovationService.addRenovation(renovation);
                List<String> roomErrorMessages = new ArrayList<>();
                //Add placeholder for the input both with the add button (i.e. the unsubmitted room)
                roomErrorMessages.add("");
                for (int i = 1; i < roomNames.size(); i++) {
                    roomErrorMessages.add(renovationService.addRoomToRenovation(renovation.getId(), roomNames.get(i)));
                }
                if (!roomErrorMessages.stream().allMatch(String::isEmpty)) {
                    renovationService.removeRenovation(renovation);
                    model.addAttribute("invalidRenovationRecordDetails", true);
                    model.addAttribute("roomNames", roomNames);
                    model.addAttribute("roomErrorMessages", roomErrorMessages);
                    model.addAttribute("renovationName", renovationName.trim());
                    model.addAttribute("renovationDescription", renovationDescription.trim());
                }
            } catch (RenovationDetailsException e) {
                model.addAttribute("renovationName", renovationName.trim());
                model.addAttribute("renovationDescription", renovationDescription.trim());
                model.addAttribute("roomNames", roomNames);
                if (!e.getNameErrorMessage().isEmpty()) {
                    model.addAttribute("renovationNameError", e.getNameErrorMessage());
                }
                if (!e.getDescriptionErrorMessage().isEmpty()) {
                    model.addAttribute("renovationDescriptionError", e.getDescriptionErrorMessage());
                }
                model.addAttribute("isNewRenovation", true);
                return "renovationForm";
            }
            model.addAttribute("renovations", renovationService.getUserRenovations(user));
            model.addAttribute("activeLink", "My Renovations");
            return "redirect:/myRenovations";
        }
        return "redirect:/login"; // This should theoretically never happen, but in the odd case that it does a user is pushed back to log in
    }

    /**
     * Gets an individual renovation to be shown if the user owns the renovation
     *
     * @param id      the id of the renovation
     * @param model   the representation of the renovation
     * @param request the request sent to the server
     * @return , there are three different returns, one to return to the not found page if a user doesn't own the renovation or said renovation doesn't exist,
     * the individual renovation page if the user owns the renovation, and it exists, a redirect to the login page if the user isn't logged in
     */
    @GetMapping("/myRenovations/{id}")
    public String getRenovation(@PathVariable(name = "id") long id,
                                @RequestParam(name = "page", defaultValue = "1") int page,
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
            List<String> roomNames = new ArrayList<>();
            roomNames.add("");
            roomNames.addAll(renovation.getRooms().stream().map(Room::getName).toList());
            model.addAttribute("roomNames", roomNames);
            model.addAttribute("roomErrorMessages", new ArrayList<>(Collections.nCopies(roomNames.size(), "")));
            model.addAttribute("page", page);
            model.addAttribute("tasks", renovation.getTasks());
            return "individualRenovation";
        }
        return "redirect:/login";
    }

    /**
     * creates task container and number of tasks to display on screen.
     *
     * @param id       renovation id
     * @param page     page number
     * @param size     page size
     * @param gotoPage go to page
     * @param model    model
     * @return renovation task fragment
     */
    @GetMapping("/myRenovations/{id}/tasks")
    public String getRenovationTasks(@PathVariable(name = "id") long id,
                                     @RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     @RequestParam(required = false) String gotoPage,
                                     Model model) {
        logger.info("GET /myRenovations/{id}/tasks {} {} {} {} ", id, page, size, gotoPage);

        Renovation renovation = renovationService.getRenovation(id).orElseThrow();
        int zeroBasedPage = Math.max(0, page - 1);
        Pageable pageable = PageRequest.of(zeroBasedPage, size);
        Page<Task> tasks = renovationService.getTaskList(id, pageable);
        if (tasks.getTotalPages() < page) {
            int zeroBasedTotalPage = Math.max(0, tasks.getTotalPages() - 1);
            model.addAttribute("page", tasks.getTotalPages());
            pageable = PageRequest.of(zeroBasedTotalPage, size);
            tasks = renovationService.getTaskList(id, pageable);
        } else {
            model.addAttribute("page", page);
        }

        if (gotoPage != null) {
            try {
                int newPageNumber = Integer.parseInt(gotoPage);
                if (newPageNumber < 1 || newPageNumber > tasks.getTotalPages()) {
                    model.addAttribute("pageError", "The page number is outside the range of available pages.");
                } else {
                    pageable = PageRequest.of(newPageNumber - 1, size);
                    tasks = renovationService.getTaskList(id, pageable);
                    model.addAttribute("page", newPageNumber);
                }
            } catch (NumberFormatException e) {
                model.addAttribute("pageError", "The page number is outside the range of available pages.");
            }
        }

        model.addAttribute("tasks", tasks);
        model.addAttribute("numberOfPages", tasks.getTotalPages());
        model.addAttribute("renovation", renovation);
        return "fragments/renovationTasksFragment :: tasksContainer";
    }



    /**
     * A controller to reload the page as it currently is when there is an error with the input
     *
     * @param e                     the exception to the edited details
     * @param renovationName        the name of the renovation
     * @param renovationDescription the description of the renovation
     * @param roomNames             a list of the names of the rooms
     * @param tasks                 the tasks that belong to the renovation
     * @param model                 the model to of the renovation to show
     */
    private void reloadOnError(RenovationDetailsException e, String renovationName, String renovationDescription, List<String> roomNames, List<Task> tasks, Model model) {
        model.addAttribute("invalidRenovationRecordDetails", true);
        model.addAttribute("roomNames", roomNames); //to reload room names
        model.addAttribute("roomErrorMessages", new ArrayList<>(Collections.nCopies(roomNames.size(), "")));
        if (!e.getNameErrorMessage().isEmpty()) {
            logger.warn("Form submission error: {}", e.getNameErrorMessage());
            model.addAttribute("nameErrorMessage", e.getNameErrorMessage());
        }
        if (!e.getDescriptionErrorMessage().isEmpty()) {
            logger.warn("Form submission error: {}", e.getDescriptionErrorMessage());
            model.addAttribute("descriptionErrorMessage", e.getDescriptionErrorMessage());
        }
        model.addAttribute("renovationName", renovationName.trim());
        model.addAttribute("renovationDescription", renovationDescription.trim());
        model.addAttribute("tasks", tasks);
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
     * Gets form to be displayed
     *
     * @return thymeleaf taskForm
     */
    @GetMapping("/myRenovations/{id}/newTask")
    public String getTaskForm(@PathVariable(name = "id") long id, Model model) {
        Renovation renovation = renovationService.getRenovation(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatusCode.valueOf(404),
                        "Renovation with the provided ID was not found"));
        model.addAttribute("renovation", renovation);
        model.addAttribute("isNewTask", true);
        model.addAttribute("formTitle", "Add Task");
        model.addAttribute("buttonName", "Create");

        return "taskForm";
    }

    /**
     * Gets fields from form to save task to renovation
     *
     * @param id          the id of the renovation
     * @param name        the name of the task
     * @param description the description of the task
     * @param dueDate     the due date of the task
     * @param roomIds     the ids of the rooms the task is associated with
     * @param model       a model of the renovation to return as well as the task
     * @return a redirection to the individual renovation the task is associated with if creation is successful, or the task form with the errors on the task form visiable
     */
    @PostMapping("/myRenovations/{id}/newTask")
    public String submitTaskForm(@PathVariable(name = "id") long id,
                                 @RequestParam(name = "taskName") String name,
                                 @RequestParam(name = "taskDescription") String description,
                                 @RequestParam(name = "taskDueDate", required = false) LocalDate dueDate,
                                 @RequestParam(name = "roomId", required = false) List<Long> roomIds,
                                 Model model) {
        Renovation renovation = renovationService.getRenovation(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatusCode.valueOf(404),
                        "Renovation with the provided ID was not found"));
        try {
            Task task = new Task(renovation, name.trim(), description.trim(), "house.png");
            if (dueDate != null) {
                task.setDueDate(dueDate);
            }
            // ChatGPT was used to understand how the passing of the roomIds work with checkboxes, but it did not code this
            if (roomIds != null) {
                for (long roomId : roomIds) {
                    Room room = renovationService.findRoom(roomId)
                            .orElseThrow(() -> new ResponseStatusException(HttpStatusCode.valueOf(404)));
                    task.addRoom(room);
                }
            }
            renovationService.saveTask(id, task);
            return "redirect:/myRenovations/{id}";
        } catch (TaskDetailsExceptions e) {
            model.addAttribute("renovation", renovation);
            model.addAttribute("taskName", name.trim());
            model.addAttribute("taskDescription", description.trim());
            model.addAttribute("taskDueDate", dueDate);
            if (!e.getNameErrorMessage().isEmpty())
                model.addAttribute("taskNameError", e.getNameErrorMessage());
            if (!e.getDescriptionErrorMessage().isEmpty())
                model.addAttribute("taskDescriptionError", e.getDescriptionErrorMessage());
            if (!e.getDueDateErrorMessage().isEmpty())
                model.addAttribute("taskDueDateError", e.getDueDateErrorMessage());
            model.addAttribute("isNewTask", true);
            return "taskForm";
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
            renovationService.saveTask(id, task);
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

        return "notFoundPage";
    }

    /**
     * Gets task form to display, inserts into to model task details
     *
     * @param renovationId the id of the renovation this task is associated with
     * @param taskId       the id of the task that is being edited
     * @param model        the model of what to display on the edit form
     * @return the task form
     */
    @GetMapping("/myRenovations/{id}/editTask/{taskId}")
    public String getEditTaskForm(@PathVariable(name = "id") long renovationId,
                                  @PathVariable(name = "taskId") long taskId,
                                  Model model) {
        Renovation renovation = renovationService.getRenovation(renovationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatusCode.valueOf(404),
                        "Renovation with the provided ID was not found"));
        model.addAttribute("renovation", renovation);
        Task task = renovationService.getTask(taskId);
        model.addAttribute("task", task);
        model.addAttribute("taskName", task.getName().trim());
        model.addAttribute("taskDescription", task.getDescription().trim());
        model.addAttribute("taskDueDate", task.getDueDate());
        model.addAttribute("isNewTask", false);
        return "taskForm";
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
     * @param model       the model of the task information to display if there is an error in the form
     * @return if there are no errors in the form redirect to the individual renovation, or the task form with errors preventing submission
     */
    @PostMapping("/myRenovations/{id}/editTask/{taskId}")
    public String submitEditTaskForm(@PathVariable(name = "id") long id,
                                     @PathVariable(name = "taskId") long taskId,
                                     @RequestParam(name = "taskName") String name,
                                     @RequestParam(name = "taskDescription") String description,
                                     @RequestParam(name = "taskDueDate", required = false) LocalDate dueDate,
                                     @RequestParam(name = "roomId", required = false) List<Long> roomIds,
                                     Model model) {

        Renovation renovation = renovationService.getRenovation(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatusCode.valueOf(404),
                        "Renovation with the provided ID was not found"));
        Task task = renovationService.getTask(taskId);
        try {
            task.setDueDate(dueDate);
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
            renovationService.saveTask(id, task);
            return "redirect:/myRenovations/{id}";
        } catch (TaskDetailsExceptions e) {
            model.addAttribute("renovation", renovation);
            model.addAttribute("task", task);
            model.addAttribute("taskName", name.trim());
            model.addAttribute("taskDescription", description.trim());
            model.addAttribute("taskDueDate", dueDate);
            if (!e.getNameErrorMessage().isEmpty())
                model.addAttribute("taskNameError", e.getNameErrorMessage());
            if (!e.getDescriptionErrorMessage().isEmpty())
                model.addAttribute("taskDescriptionError", e.getDescriptionErrorMessage());
            if (!e.getDueDateErrorMessage().isEmpty())
                model.addAttribute("taskDueDateError", e.getDueDateErrorMessage());
            model.addAttribute("isNewTask", false);
            return "taskForm";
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
            return "renovationForm";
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
        ;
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
            List<String> roomNames = new ArrayList<>();
            roomNames.add("");
            roomNames.addAll(renovation.getRooms().stream().map(Room::getName).toList());
            model.addAttribute("roomNames", roomNames);
            model.addAttribute("isNewRenovation", false);
            return "renovationForm";
        }
        return "redirect:/login";
    }

    @PostMapping("myRenovations/{id}/editRenovation")
    public String submitEditRenovation(@PathVariable(name = "id") long id,
                                       @RequestParam(name = "renovationName") String renovationName,
                                       @RequestParam(name = "renovationDescription") String renovationDescription,
                                       @RequestParam(name = "roomName[]", required = false) List<String> roomNames,
                                       Model model) {
        Renovation renovation = renovationService.getRenovation(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatusCode.valueOf(404),
                "Renovation with the provided ID was not found"));
        try {
            renovationService.updateRenovation(renovation, renovationName.trim(), renovationDescription.trim());
            model.addAttribute("renovation", renovation);
            model.addAttribute("renovationId", id);
            model.addAttribute("renovationName", renovation.getName());
            model.addAttribute("renovationDescription", renovation.getDescription());
            model.addAttribute("tasks", renovation.getTasks());
            renovationService.clearRoomsFromRenovation(renovation);
            List<String> roomErrorMessages = new ArrayList<>();
            //Add placeholder for the input both with the add button (i.e. the unsubmitted room)
            roomErrorMessages.add("");
            for (int i = 1; i < roomNames.size(); i++) {
                roomErrorMessages.add(renovationService.addRoomToRenovation(renovation.getId(), roomNames.get(i)));
            }
            if (!roomErrorMessages.stream().allMatch(String::isEmpty)) {
                renovationService.removeRenovation(renovation);
                model.addAttribute("invalidRenovationRecordDetails", true);
                model.addAttribute("roomNames", roomNames);
                model.addAttribute("roomErrorMessages", roomErrorMessages);
                model.addAttribute("renovationName", renovationName.trim());
                model.addAttribute("renovationDescription", renovationDescription.trim());
            }
        } catch (RenovationDetailsException e) {
            model.addAttribute("renovation", renovation);
            model.addAttribute("renovationName", renovationName.trim());
            model.addAttribute("renovationDescription", renovationDescription.trim());
            model.addAttribute("roomNames", roomNames);
            if (!e.getNameErrorMessage().isEmpty()) {
                model.addAttribute("renovationNameError", e.getNameErrorMessage());
            }
            if (!e.getDescriptionErrorMessage().isEmpty()) {
                model.addAttribute("renovationDescriptionError", e.getDescriptionErrorMessage());
            }
            model.addAttribute("isNewRenovation", false);
            return "renovationForm";
        }
        return "redirect:/myRenovations/" + id;
    }
}
