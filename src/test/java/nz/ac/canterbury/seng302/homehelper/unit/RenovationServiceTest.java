package nz.ac.canterbury.seng302.homehelper.unit;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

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
}
