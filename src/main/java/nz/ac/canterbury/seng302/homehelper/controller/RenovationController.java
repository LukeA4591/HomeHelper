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
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.time.LocalDate;
import java.util.*;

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
    this.userService = userService;}


    /**
     * Gets form to be displayed, includes the ability to display results of previous form when linked to from POST form
     * @param renovationName previous name entered into form to be displayed
     * @param renovationDescription previous description entered into form to be displayed
     * @param model (map-like) representation of name, description for use in thymeleaf
     * @return thymeleaf myRenovations
     */
    @GetMapping("/myRenovations")
    public String getTemplate( @RequestParam(name = "renovationName", defaultValue = "") String renovationName,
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
     * @param renovationName name of Renovation
     * @param renovationDescription Renovation Description
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf,
     *              with values being set to relevant parameters provided
     * @return thymeleaf ...
     */
    @PostMapping("/myRenovations")
    public String submitRenovation( @RequestParam(name="renovationName") String renovationName,
                                    @RequestParam(name = "renovationDescription") String renovationDescription,
                                    @RequestParam(name = "roomName[]", required = false ) List<String> roomNames,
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
                } else {
                    roomNames.forEach(roomName -> renovationService.addRoomToRenovation(renovation.getId(), roomName));

                }
            } catch (RenovationDetailsException e) {
                reloadOnError(e, renovationName, renovationDescription, roomNames, new ArrayList<>(), model);
                model.addAttribute("renovationName", renovationName.trim());
                model.addAttribute("renovationDescription", renovationDescription.trim());
            }
            model.addAttribute("renovations", renovationService.getUserRenovations(user));
            model.addAttribute("activeLink", "My Renovations");
            return "myRenovations";
        }
        return "redirect:/login"; // This should theoretically never happen, but in the odd case that it does a user is pushed back to log in
    }

    @GetMapping("/myRenovations/{id}")
    public String getRenovation(@PathVariable(name = "id") long id, Model model, HttpServletRequest request) {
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
            model.addAttribute("tasks", renovation.getTasks());
            return "individualRenovation";
        }
        return "redirect:/login";
    }

    @PostMapping("/myRenovations/{id}")
    public String submitRenovationEdits(@PathVariable(name = "id") long id,
                                        @RequestParam(name="renovationName") String renovationName,
                                        @RequestParam(name = "renovationDescription") String renovationDescription,
                                        @RequestParam(name = "roomName[]", required = false ) List<String> roomNames,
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
                renovation.clearRooms();
                model.addAttribute("invalidRenovationRecordDetails", true);
                model.addAttribute("roomNames", roomNames);
                model.addAttribute("roomErrorMessages", roomErrorMessages);
                model.addAttribute("renovationName", renovationName.trim());
                model.addAttribute("renovationDescription", renovationDescription.trim());
            } else {
                model.addAttribute("roomNames", roomNames);
                model.addAttribute("roomErrorMessages", roomErrorMessages);

            }

        } catch (RenovationDetailsException e) {
            reloadOnError(e, renovationName, renovationDescription, roomNames, renovation.getTasks(), model);
            model.addAttribute("renovation", renovation);
        }

        return "individualRenovation";

    }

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


    @PostMapping("/delete")
    public String deleteRenovation(@RequestParam(name="renovationInstance") String id, Model model) {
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
     */
    @PostMapping("/myRenovations/{id}/newTask")
    public String submitTaskForm(@PathVariable(name = "id") long id,
                                 @RequestParam(name = "taskName") String name,
                                 @RequestParam(name = "taskDescription") String description,
                                 @RequestParam(name = "taskDueDate", required = false ) LocalDate dueDate,
                                 @RequestParam(name = "roomId", required = false ) List<Long> roomIds,
                            Model model) {
        Renovation renovation = renovationService.getRenovation(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatusCode.valueOf(404),
                        "Renovation with the provided ID was not found"));
        try {
            Task task = new Task(renovation, name.trim(), description.trim(),"house.png");
            if (dueDate != null) {
                task.setDueDate(dueDate);
            }
            // ChatGPT was used to understand how the passing of the roomIds work with checkboxes, but it did not code this
            if(roomIds != null) {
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
            model.addAttribute("taskNameError", e.getNameErrorMessage());
            model.addAttribute("taskDescriptionError", e.getDescriptionErrorMessage());
            model.addAttribute("taskDueDateError", e.getDueDateErrorMessage());
            model.addAttribute("isNewTask", true);
            model.addAttribute("formTitle", "Add Task");
            model.addAttribute("buttonName", "Create");
            return "taskForm";
        }

    }

    /**
     * Gets the submitted icon change and redirects back to the renovation view
     * @return thymeleaf individual renovation
     */
    @PostMapping("/myRenovations/{id}/saveIcon")
    public String submitTaskIcon(@PathVariable(name = "id") long id,
                                 @RequestParam(name = "taskId") long taskId,
                                 @RequestParam(name="selectedIcon") String imageFilename) {
        Task task = renovationService.getTask(taskId);
        if(imageFilename != null) {
            task.setIconFileName(imageFilename);
            renovationService.saveTask(id, task);
        }
        return "redirect:/myRenovations/" + id;

    }

    /**
     * When a renovation is not found a user is redirected to this page
     */
    @GetMapping("/notFound")
    public String notFound() {
        logger.info("GET /notFound");

        return "notFoundPage";
    }

    /**
     * Gets task form to display, inserts into to model task details
     * @return returns taskForm.html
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
        model.addAttribute("taskDescription",task.getDescription().trim());
        model.addAttribute("taskDueDate", task.getDueDate());

        model.addAttribute("isNewTask", false);
        model.addAttribute("formTitle", "Edit Task");
        model.addAttribute("buttonName", "Submit");
        return "taskForm";
    }

    /**
     * Posts details from task form, edits a task.
     */
    @PostMapping("/myRenovations/{id}/editTask/{taskId}")
    public String submitEditTaskForm(@PathVariable(name = "id") long id,
                                     @PathVariable(name = "taskId") long taskId,
                                     @RequestParam(name = "taskName") String name,
                                     @RequestParam(name = "taskDescription") String description,
                                     @RequestParam(name = "taskDueDate", required = false ) LocalDate dueDate,
                                     @RequestParam(name = "roomId", required = false ) List<Long> roomIds,
                                     Model model) {

        Renovation renovation = renovationService.getRenovation(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatusCode.valueOf(404),
                        "Renovation with the provided ID was not found"));
        try {
            Task task = renovationService.getTask(taskId);
            task.setDueDate(dueDate);
            task.setName(name);
            task.setDescription(description);
            if(roomIds != null) {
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
            model.addAttribute("taskName", name.trim());
            model.addAttribute("taskDescription", description.trim());
            model.addAttribute("taskDueDate", dueDate);
            model.addAttribute("taskNameError", e.getNameErrorMessage());
            model.addAttribute("taskDescriptionError", e.getDescriptionErrorMessage());
            model.addAttribute("taskDueDateError", e.getDueDateErrorMessage());
            model.addAttribute("isNewTask", true);
            model.addAttribute("formTitle", "Add Task");
            model.addAttribute("buttonName", "Create");
            return "taskForm";
        }
    }
}
