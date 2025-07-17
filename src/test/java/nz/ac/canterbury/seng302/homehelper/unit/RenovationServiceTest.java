package nz.ac.canterbury.seng302.homehelper.unit;

import nz.ac.canterbury.seng302.homehelper.exceptions.TaskDetailsExceptions;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.validation.RenovationValidation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class RenovationServiceTest {

    @Mock
    private RenovationRepository renovationRepository;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private RenovationService renovationService;

    private Renovation renovation;

    private Room room;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        renovation = new Renovation("Kitchen Renovation", "Renovating the kitchen");
        renovation.setId(1L);
        room = new Room(renovation, "Renovation Room");
        renovation.addRoom(room);

        // Set up mock behavior for renovationRepository
        when(renovationRepository.findById(1L)).thenReturn(java.util.Optional.of(renovation));
    }

    @Test
    void testSaveTask() {
        Task task = new Task(renovation, "Task Name", "Description", "image");
        renovationService.saveTask(1L, task, null);
        verify(renovationRepository, times(1)).save(renovation);
    }

    @Test
    void testSaveTaskWithRoom() {
        Task task = new Task(renovation, "Task Name", "Description", "image");
        task.addRoom(room);
        renovationService.saveTask(1L, task, null);
        verify(renovationRepository, times(1)).save(renovation);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "   ",
            "@Invalid",
            "John!",
            "#Room",
            "Mary_Jane",
            "Jean*Luc",
            "123@abc",
            "---",
            "...",
            "' -",
            "John\nDoe"
    })
    void testSaveTask_InvalidNames_ThrowsTaskDetailsException(String invalidName) {
        Task task = new Task(renovation, invalidName, "Valid description", "image");

        TaskDetailsExceptions exception = assertThrows(TaskDetailsExceptions.class, () -> {
            renovationService.saveTask(1L, task, null);
        });
        verify(renovationRepository, times(0)).save(renovation);
        assertEquals(RenovationValidation.TASK_NAME_INVALID_MESSAGE,
                exception.getNameErrorMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "   " })
    void testSaveTask_InvalidDescription_ThrowsTaskDetailsExceptions(String invalidDescription) {
        Task task = new Task(renovation, "Valid Name", invalidDescription, "image");

        TaskDetailsExceptions exception = assertThrows(TaskDetailsExceptions.class, () -> {
            renovationService.saveTask(1L, task, null);
        });
        verify(renovationRepository, times(0)).save(renovation);
        assertEquals("Task description cannot be empty", exception.getDescriptionErrorMessage());
    }

    @Test
    void testSaveTask_NullDescription_ThrowsTaskDetailsExceptions() {
        Task task = new Task(renovation, "Valid Name", null, "image");

        TaskDetailsExceptions exception = assertThrows(TaskDetailsExceptions.class, () -> {
            renovationService.saveTask(1L, task, null);
        });
        verify(renovationRepository, times(0)).save(renovation);
        assertEquals("Task description cannot be empty", exception.getDescriptionErrorMessage());
    }

    @Test
    void testSaveTask_TooLongDescription_ThrowsTaskDetailsExceptions() {
        String longDescription = "a".repeat(513);
        Task task = new Task(renovation, "Valid Name", longDescription, "image");

        TaskDetailsExceptions exception = assertThrows(TaskDetailsExceptions.class, () -> {
            renovationService.saveTask(1L, task, null);
        });
        verify(renovationRepository, times(0)).save(renovation);
        assertEquals("Task description must be 512 characters or less", exception.getDescriptionErrorMessage());
    }

    @Test
    void testSaveTask_512CharDesc_TaskSaved() {
        String longDescription = "a".repeat(512);
        Task task = new Task(renovation, "Valid Name", longDescription, "image");
        renovationService.saveTask(1L, task, null);
        verify(renovationRepository, times(1)).save(renovation);
    }


}
