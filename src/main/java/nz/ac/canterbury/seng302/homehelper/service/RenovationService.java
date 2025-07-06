package nz.ac.canterbury.seng302.homehelper.service;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.exceptions.RenovationDetailsException;
import nz.ac.canterbury.seng302.homehelper.exceptions.TaskDetailsExceptions;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static nz.ac.canterbury.seng302.homehelper.validation.RenovationValidation.*;

/**
 * Service class for Renovation, defined by the @link{Service} annotation.
 * This class links automatically with @link{RenovationRepository} and @link{RoomRepository}, see
 * the @link{Autowired} annotation below
 */
@Service
public class RenovationService {
    private final Logger logger = LoggerFactory.getLogger(getClass());
    private final RenovationRepository renovationRepository;
    private final RoomRepository roomRepository;
    private final TaskRepository taskRepository;
    private final LocationService locationService;

    /**
     * Constructs a {@code RenovationService} with the given repositories.
     *
     * @param renovationRepository The repository for handling renovations.
     * @param roomRepository       The repository for handling rooms.
     */
    @Autowired
    public RenovationService(RenovationRepository renovationRepository, RoomRepository roomRepository, TaskRepository taskRepository, LocationService locationService) {
        this.renovationRepository = renovationRepository;
        this.roomRepository = roomRepository;
        this.taskRepository = taskRepository;
        this.locationService = locationService;
    }

    /**
     * Get all renovations from persistence
     *
     * @return all renovations currently saved in persistence
     */
    public List<Renovation> getAllRenovations() {
        return renovationRepository.findAll();
    }

    /**
     * Get all renovations that match a user
     *
     * @param user the user to find the renovations that belong to it
     * @return list of renovations that match the user
     */
    public Page<Renovation> getUserRenovations(User user, Pageable pageable) {
        return renovationRepository.findByUserId(user, pageable);
    }

    /**
     * Gets a list renovation that matches a user and a renovation id
     *
     * @param renovationId the renovation id to look for
     * @param user         the user to look for the renovation with
     * @return list renovation that matches the renovationId and the user
     */
    public List<Renovation> getRenovationByIdAndUser(Long renovationId, User user) {
        return renovationRepository.findByRenovationIdAndUser(renovationId, user);
    }

    /**
     * Gets a list of renovations that contain the search string in either the name or description
     *
     * @param search the string that the user is searching for
     * @param user the user that is searching for renovations
     * @return list renovation that has the string the user is searching for in its name or description
     */
    public Page<Renovation> getRenovationsBySearch(String search, User user, Pageable pageable) {
        return renovationRepository.findBySearchKeywordsIgnoreCase(search, user, pageable);
    }

    /**
     * Gets a list of public renovations that name or description partially match a search string
     * @param search the search term
     * @param pageable to ensure renovations are returned in a page format
     * @return list of public renovations that name or description partially match a search string
     */
    public Page<Renovation> getPublicRenovationsBySearch(String search, Pageable pageable) {
        return renovationRepository.findPublicBySearchKeywordsIgnoreCase(search, pageable);
    }

    /**
     * Adds a new renovation to the database.
     * Performs a data validation check on submitted renovation.
     *
     * @param renovation The renovation to be added.
     * @param user       The user that owns the renovation being added
     */
    public void saveRenovation(Renovation renovation, User user) throws RenovationDetailsException {

        String nameErrors = validateRenovationName(renovationRepository, renovation.getName(), renovation.getId(), user);
        String descriptionErrors = validateRenovationDescription(renovation.getDescription());

        locationService.validateRenovationLocation(renovation.getLocation(), nameErrors, descriptionErrors);
        // LocationService throws RenovationDetailsException if Location data is invalid
        // Otherwise we proceed:
        if (nameErrors.isEmpty() && descriptionErrors.isEmpty()) {
            // fix to prevent spring automatically saving the renovation before we do manually
            // only connect the renovation to the user when we are ready to save
            renovation.setUser(user);
            renovationRepository.save(renovation);
        } else {
            throw new RenovationDetailsException(nameErrors, descriptionErrors);
        }
    }

    /**
     * Clears all rooms from renovation
     *
     * @param renovation renovation to clear rooms from
     */
    @Transactional
    public void clearRoomsFromRenovation(Renovation renovation) {
        renovation.clearRooms();
        renovationRepository.save(renovation);
    }



    /**
     * Returns Renovation by id
     *
     * @param id ID of renovation to be found
     * @return returns renovation else returns Optional.empty()
     */
    public Optional<Renovation> findRenovation(long id) {
        return renovationRepository.findById(id);
    }

    /**
     * Returns Room by id
     *
     * @param id ID of the room to be found
     * @return returns room else returns Optional.empty()
     */
    public Optional<Room> findRoom(long id) {
        return roomRepository.findByRoomId(id);
    }

    /**
     * Removes a renovation from the database.
     *
     * @param renovation The renovation to be removed.
     */
    public void removeRenovation(Renovation renovation) {
        renovationRepository.delete(renovation);
    }

    /**
     * Gets a renovation by its id.
     *
     * @param id The id of the renovation.
     */
    public Optional<Renovation> getRenovation(long id) {
        return renovationRepository.findById(id);
    }

    /**
     * Finds renovation that are marked as public.
     *
     * @return a page of renovations marked as public.
     */
    public Page<Renovation> getPublicRenovations(Pageable pageable) {
        return renovationRepository.findPublic(pageable);
    }

    public Optional<Renovation> getPublicRenovation(long id) {
        return renovationRepository.findPublicById(id);
    }

    /**
     * Adds a room to a specified renovation. If the room does not exist, it is created and saved before being added
     * to the renovation.
     *
     * @param renovationId The ID of the renovation to which the room should be added.
     * @param roomName     The name of the room to be added.
     */
    @Transactional
    public String addRoomToRenovation(long renovationId, String roomName) {

        Renovation renovation = renovationRepository.findById(renovationId).orElseThrow();
        String errors = validateRoomName(roomName.trim());
        if (errors.isEmpty()) {
            Room room = new Room(renovation, roomName.trim());
            //This cascades to add the room to the room table as required so we do not need manual entry
            renovation.addRoom(room);
        }
        return errors;

    }

    /**
     * Removes a room from a specified renovation.
     *
     * @param renovationId The ID of the renovation from which the room should be removed.
     * @param roomId       The id of the room to be removed.
     */
    @Transactional
    public void removeRoomFromRenovation(long renovationId, long roomId) {
        Renovation renovation = renovationRepository.findById(renovationId).orElseThrow();
        Room room = roomRepository.findById(roomId).orElseThrow();

        renovation.removeRoom(room);
        roomRepository.delete(room);
    }

    /**
     * Saves a task
     *
     * @param renovationId The ID of the renovation to which the task should be saved.
     * @param dueDate      the string of the dueDate
     * @param task         The task to be saved.
     */
    @Transactional
    public void saveTask(long renovationId, Task task, String dueDate) {
        String nameErrors = validateTaskName(task.getName());
        String descriptionErrors = validateTaskDescription(task.getDescription());
        String dueDateErrors = "";
        if (dueDate != null && !dueDate.isEmpty()) {
            dueDateErrors = validateTaskDueDate(dueDate);
        }
        if (nameErrors.isEmpty() && descriptionErrors.isEmpty() && dueDateErrors.isEmpty()) {
            Renovation renovation = renovationRepository.findById(renovationId).orElseThrow();
            if (dueDate != null && !dueDate.isEmpty()) {
                task.setDueDate(LocalDate.parse(dueDate));
            }
            renovation.addTask(task);
            renovationRepository.save(renovation);
        } else {
            throw new TaskDetailsExceptions(nameErrors, descriptionErrors, dueDateErrors);
        }
    }

    /**
     * @param renoId   the id of the renovation
     * @param pageable the amount you want on a page
     * @return the tasks which will fit on the page
     */
    public Page<Task> getTaskListFiltered(long renoId, List<TaskState> states, Pageable pageable) {
        if (states == null || states.isEmpty()) {
            return taskRepository.findByRenovationId(renoId, pageable);
        } else {
            return taskRepository.findByRenovationIdAndStateIn(renoId, states, pageable);
        }
    }

    /**
     * Gets a task
     *
     * @param taskId to be found
     */
    public Task getTask(long taskId) {
        return taskRepository.findTaskById(taskId).orElseThrow();
    }

    public List<Task> getTasksByDateRange(LocalDate startDate, LocalDate endDate, Long renovationId)
    {return taskRepository.findTasksByDateRange(startDate, endDate, renovationId);}

    /**
     * Add error messages to model if there are problems with the create/edit Renovation forms.
     * @param location              Location object
     * @param model                 Model object
     * @param e                     RenovationDetailsException containing error messages
     */
    public void populateErrors(@ModelAttribute("location") Location location, Model model, RenovationDetailsException e) {
        if (!e.getNameErrorMessage().isEmpty()) {
            model.addAttribute("renovationNameError", e.getNameErrorMessage());
        }
        if (!e.getDescriptionErrorMessage().isEmpty()) {
            model.addAttribute("renovationDescriptionError", e.getDescriptionErrorMessage());
        }
        locationService.populateLocationErrors(location, model, e);
    }

    public Page<Renovation> findPublicRenovations(String query, List<String> tags, Pageable pageable) {
        String normalisedQuery = normaliseQuery(query);
        List<String> normalisedSearchTags = normaliseTags(tags);
        Page<Renovation> renovations = renovationRepository.findPublic(normalisedQuery, normalisedSearchTags, pageable);
        logger.info("Query '{}'", normalisedQuery);
        logger.info("Tags '[{}]'", String.join(",", normalisedSearchTags));
        logger.info("Found {} matching public renovations", renovations.getNumberOfElements());
        renovations.forEach(renovation -> logger.info(" - {}", renovation.toString()));
        return renovations;
    }

    public Page<Renovation> findUsersRenovations(User user, String query, List<String> tags, Pageable pageable) {
        String normalisedQuery = normaliseQuery(query);
        List<String> normalisedSearchTags = normaliseTags(tags);
        Page<Renovation> renovations = renovationRepository.findByUser(user, normalisedQuery, normalisedSearchTags, pageable);
        logger.info("Found {} matching public renovations for specific user:", renovations.getNumberOfElements());
        renovations.forEach(renovation -> logger.info(" - {}", renovation.toString()));
        return renovations;
    }

    private String normaliseQuery(String query) {
        return query == null ? "" : query.trim().toLowerCase();
    }

    private List<String> normaliseTags(List<String> tags) {
        return tags == null ? List.of() : tags
                .stream()
                .map(tag -> tag.trim().toLowerCase())
                .toList();
    }
}
