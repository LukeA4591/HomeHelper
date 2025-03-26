package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationController;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.validation.RenovationValidation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
public class RenovationControllerIntegrationTests {
    @Autowired
    private RenovationController renovationController;

    private MockMvc mockMvc;
    
    @MockBean
    private RenovationRepository renovationRepository;

    @MockBean
    private TaskRepository taskRepository;

    @Autowired
    private RenovationService renovationService;


    // Set up MockMvc manually
    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationController).build();
    }

    @BeforeEach
    void clearDatabase() {
        renovationRepository.deleteAll();
    }

    @Test
    void testGetTaskForm_DefaultValues() throws Exception {
        Renovation renovation = new Renovation("TestRenovationName", "TestRenovationDescription");
        renovation.setId(1L);
        renovationService.addRenovation(renovation);
        when(renovationRepository.findById(1L)).thenReturn(Optional.of(renovation));

        mockMvc.perform(get("/myRenovations/{id}/newTask", renovation.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("taskForm"))
                .andExpect(model().attribute("renovation", renovation));
    }
    @Test
    void testPostTaskForm_WithValidParameters_ReturnToRenovationView() throws Exception {
        Renovation renovation = new Renovation("TestRenovationName", "TestRenovationDescription");
        renovation.setId(1L);
        renovationService.addRenovation(renovation);
        when(renovationRepository.findById(1L)).thenReturn(Optional.of(renovation));

        mockMvc.perform(post("/myRenovations/{id}/newTask", renovation.getId())
                        .param("taskName", "Name")
                        .param("taskDescription", "Description"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations/" + renovation.getId()));
        mockMvc.perform(get("/myRenovations/{id}", renovation.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("individualRenovation"))
                .andExpect(model().attribute("renovation", renovation))
                .andExpect(model().attribute("tasks", renovation.getTasks()));
    }
    @Test
    void testPostTaskForm_WithInvalidName_errorPop() throws Exception {
        Renovation renovation = new Renovation("TestRenovationName", "TestRenovationDescription");
        renovation.setId(1L);
        renovationService.addRenovation(renovation);
        when(renovationRepository.findById(1L)).thenReturn(Optional.of(renovation));

        mockMvc.perform(post("/myRenovations/{id}/newTask", renovation.getId())
                .param("taskName", "!InvalidTask") // Sending an invalid name
                .param("taskDescription", "Some Description"))

                .andExpect(status().isOk())
                .andExpect(view().name("taskForm"))
                .andExpect(model().attribute("renovation", renovation))
                .andExpect(model().attribute("taskNameError", RenovationValidation.TASK_NAME_INVALID_MESSAGE));
    }
    @Test
    void testPostTaskForm_WithEmptyName_errorPop() throws Exception {
        Renovation renovation = new Renovation("TestRenovationName", "TestRenovationDescription");
        renovation.setId(1L);
        renovationService.addRenovation(renovation);
        when(renovationRepository.findById(1L)).thenReturn(Optional.of(renovation));

        mockMvc.perform(post("/myRenovations/{id}/newTask", renovation.getId())
                        .param("taskName", " ") // Sending an invalid name
                        .param("taskDescription", "Some Description"))

                .andExpect(status().isOk())
                .andExpect(view().name("taskForm"))
                .andExpect(model().attribute("renovation", renovation))
                .andExpect(model().attribute("taskNameError", RenovationValidation.TASK_NAME_INVALID_MESSAGE));
    }
    @Test
    void testPostTaskForm_withEmptyDescription_errorPop() throws Exception {
        Renovation renovation = new Renovation("TestRenovationName", "TestRenovationDescription");
        renovation.setId(1L);
        renovationService.addRenovation(renovation);
        when(renovationRepository.findById(1L)).thenReturn(Optional.of(renovation));

        mockMvc.perform(post("/myRenovations/{id}/newTask", renovation.getId())
                        .param("taskName", "Task Name") // Sending an invalid name
                        .param("taskDescription", " "))

                .andExpect(status().isOk())
                .andExpect(view().name("taskForm"))
                .andExpect(model().attribute("renovation", renovation))
                .andExpect(model().attribute("taskDescriptionError", RenovationValidation.TASK_DESCRIPTION_EMPTY_MESSAGE));
    }
    @Test
    void testPostTaskForm_withLongDescription_errorPop() throws Exception {
        Renovation renovation = new Renovation("TestRenovationName", "TestRenovationDescription");
        renovation.setId(1L);
        renovationService.addRenovation(renovation);
        when(renovationRepository.findById(1L)).thenReturn(Optional.of(renovation));
        String taskDescription = "A".repeat(RenovationValidation.RENOVATION_DESCRIPTION_CHAR_LIMIT + 1);

        mockMvc.perform(post("/myRenovations/{id}/newTask", renovation.getId())
                        .param("taskName", "Task Name") // Sending an invalid name
                        .param("taskDescription", taskDescription))

                .andExpect(status().isOk())
                .andExpect(view().name("taskForm"))
                .andExpect(model().attribute("renovation", renovation))
                .andExpect(model().attribute("taskDescriptionError", RenovationValidation.TASK_DESCRIPTION_TOO_LONG_MESSAGE));
    }


    @Test
    void testPostTaskForm_dueDateInPast_errorPopUp() throws Exception {
        Renovation renovation = new Renovation("TestRenovationName", "TestRenovationDescription");
        renovation.setId(1L);
        renovationService.addRenovation(renovation);
        when(renovationRepository.findById(1L)).thenReturn(Optional.of(renovation));
        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.minusDays(1);

        mockMvc.perform(post("/myRenovations/{id}/newTask", renovation.getId())
                        .param("taskName", "Task Name") // Sending an invalid name
                        .param("taskDescription", "Task Description")
                        .param("taskDueDate", String.valueOf(dueDate)) )
                .andExpect(status().isOk())
                .andExpect(view().name("taskForm"))
                .andExpect(model().attribute("renovation", renovation))
                .andExpect(model().attribute("taskDueDateError", RenovationValidation.TASK_DUE_DATE_IN_PAST_MESSAGE));
    }




  @Test
   void testPostSaveIcon_WithChangedIcon_ReturnToRenovationView() throws Exception {
       Renovation renovation = new Renovation("TestRenovationName", "TestRenovationDescription");
        renovation.setId(1L);
        renovationService.addRenovation(renovation);
        Task task = new Task(renovation, "TestTaskName", "TestTaskDescription", "testIconFileName");
        task.setId(1L);
        when(renovationRepository.findById(1L)).thenReturn(Optional.of(renovation));
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(renovationRepository.findTaskById(1L)).thenReturn(Optional.of(task));
        renovationService.saveTask(renovation.getId(), task);


        mockMvc.perform(post("/myRenovations/{id}/saveIcon", renovation.getId())
                    .param("taskId", "1")
                    .param("selectedIcon", "newFileName"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/myRenovations/" + renovation.getId()));
        mockMvc.perform(get("/myRenovations/{id}", renovation.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("individualRenovation"))
                .andExpect(model().attribute("renovation", renovation))
                .andExpect(model().attribute("tasks", renovation.getTasks()));
    }

    @Test
    void testPostSaveIcon_WithoutChangingIcon_ReturnToRenovationView() throws Exception {
        Renovation renovation = new Renovation("TestRenovationName", "TestRenovationDescription");
        renovation.setId(1L);
        renovationService.addRenovation(renovation);
        Task task = new Task(renovation, "TestTaskName", "TestTaskDescription", "testIconFileName");
        task.setId(1L);
        when(renovationRepository.findById(1L)).thenReturn(Optional.of(renovation));
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(renovationRepository.findTaskById(1L)).thenReturn(Optional.of(task));
        renovationService.saveTask(renovation.getId(), task);


        mockMvc.perform(post("/myRenovations/{id}/saveIcon", renovation.getId())
                        .param("taskId", "1")
                        .param("selectedIcon", "testIconFileName"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations/" + renovation.getId()));
        mockMvc.perform(get("/myRenovations/{id}", renovation.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("individualRenovation"))
                .andExpect(model().attribute("renovation", renovation))
                .andExpect(model().attribute("tasks", renovation.getTasks()));
    }
    @Test
    void testPostEditTask_WithoutChangingDetails_ReturnToRenovationView() throws Exception {
        Renovation renovation = new Renovation("TestRenovationName", "TestRenovationDescription");
        renovation.setId(1L);
        renovationService.addRenovation(renovation);
        when(renovationRepository.findById(1L)).thenReturn(Optional.of(renovation));
        Task task = new Task(renovation, "TestTaskName", "TestTaskDescription", "testIconFileName");
        task.setId(1L);
        renovationService.saveTask(renovation.getId(), task);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        mockMvc.perform(post("/myRenovations/{id}/editTask/{taskId}", renovation.getId(), task.getId())
                        .param("taskName", "TestTaskName") // Sending an invalid name
                        .param("taskDescription", "TestTaskDescription"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations/" + renovation.getId()));
        mockMvc.perform(get("/myRenovations/{id}", renovation.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("individualRenovation"))
                .andExpect(model().attribute("renovation", renovation))
                .andExpect(model().attribute("tasks", renovation.getTasks()));
    }
    @Test
    void testPostEditTask_ChangingNameAndDescription_ReturnToRenovationView() throws Exception {
        Renovation renovation = new Renovation("TestRenovationName", "TestRenovationDescription");
        renovation.setId(1L);
        renovationService.addRenovation(renovation);
        when(renovationRepository.findById(1L)).thenReturn(Optional.of(renovation));
        Task task = new Task(renovation, "TestTaskName", "TestTaskDescription", "testIconFileName");
        task.setId(1L);
        renovationService.saveTask(renovation.getId(), task);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        mockMvc.perform(post("/myRenovations/{id}/editTask/{taskId}", renovation.getId(), task.getId())
                        .param("taskName", "Test2TaskName") // Sending an invalid name
                        .param("taskDescription", "Test2TaskDescription"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations/" + renovation.getId()));
        mockMvc.perform(get("/myRenovations/{id}", renovation.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("individualRenovation"))
                .andExpect(model().attribute("renovation", renovation))
                .andExpect(model().attribute("tasks", renovation.getTasks()));
    }
    @Test
    void testPostEditTask_AddingDueDate_ReturnToRenovationView() throws Exception {
        Renovation renovation = new Renovation("TestRenovationName", "TestRenovationDescription");
        renovation.setId(1L);
        renovationService.addRenovation(renovation);
        when(renovationRepository.findById(1L)).thenReturn(Optional.of(renovation));
        Task task = new Task(renovation, "TestTaskName", "TestTaskDescription", "testIconFileName");
        task.setId(1L);
        renovationService.saveTask(renovation.getId(), task);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        LocalDate dueDate = LocalDate.now();
        dueDate = dueDate.plusDays(1);

        mockMvc.perform(post("/myRenovations/{id}/editTask/{taskId}", renovation.getId(), task.getId())
                        .param("taskName", "Test2TaskName") // Sending an invalid name
                        .param("taskDescription", "Test2TaskDescription")
                        .param("taskDueDate", String.valueOf(dueDate)) )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations/" + renovation.getId()));
        mockMvc.perform(get("/myRenovations/{id}", renovation.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("individualRenovation"))
                .andExpect(model().attribute("renovation", renovation))
                .andExpect(model().attribute("tasks", renovation.getTasks()));
    }
    @Test
    void testPostEditTask_AddingARoom_ReturnToRenovationView() throws Exception {
        Renovation renovation = new Renovation("TestRenovationName", "TestRenovationDescription");
        renovation.setId(1L);
        renovationService.addRenovation(renovation);
        when(renovationRepository.findById(1L)).thenReturn(Optional.of(renovation));
        Task task = new Task(renovation, "TestTaskName", "TestTaskDescription", "testIconFileName");
        task.setId(1L);
        renovationService.saveTask(renovation.getId(), task);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        Room room = new Room(renovation, "Renovation Room");
        room.setId(1L);
        renovation.addRoom(room);

        mockMvc.perform(post("/myRenovations/{id}/editTask/{taskId}", renovation.getId(), task.getId())
                        .param("taskName", "Test2TaskName") // Sending an invalid name
                        .param("taskDescription", "Test2TaskDescription")
                        .param("roomId", String.valueOf(room.getId())) )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations/" + renovation.getId()));
        mockMvc.perform(get("/myRenovations/{id}", renovation.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("individualRenovation"))
                .andExpect(model().attribute("renovation", renovation))
                .andExpect(model().attribute("tasks", renovation.getTasks()));
    }
    @Test
    void testPostEditTask_RemovingARoom_ReturnToRenovationView() throws Exception {
        Renovation renovation = new Renovation("TestRenovationName", "TestRenovationDescription");
        renovation.setId(1L);
        renovationService.addRenovation(renovation);
        when(renovationRepository.findById(1L)).thenReturn(Optional.of(renovation));
        Task task = new Task(renovation, "TestTaskName", "TestTaskDescription", "testIconFileName");
        task.setId(1L);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        Room room = new Room(renovation, "Renovation Room");
        renovation.addRoom(room);
        room.setId(1L);
        task.addRoom(room);
        renovationService.saveTask(renovation.getId(), task);

        mockMvc.perform(post("/myRenovations/{id}/editTask/{taskId}", renovation.getId(), task.getId())
                        .param("taskName", "Test2TaskName") // Sending an invalid name
                        .param("taskDescription", "Test2TaskDescription")
                        .param("roomId", "") )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations/" + renovation.getId()));
        mockMvc.perform(get("/myRenovations/{id}", renovation.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("individualRenovation"))
                .andExpect(model().attribute("renovation", renovation))
                .andExpect(model().attribute("tasks", renovation.getTasks()));
    }
    @Test
    void testPostEditTask_EmptyName_ErrorPopUp() throws Exception {
        Renovation renovation = new Renovation("TestRenovationName", "TestRenovationDescription");
        renovation.setId(1L);
        renovationService.addRenovation(renovation);
        when(renovationRepository.findById(1L)).thenReturn(Optional.of(renovation));
        Task task = new Task(renovation, "TestTaskName", "TestTaskDescription", "testIconFileName");
        task.setId(1L);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        renovationService.saveTask(renovation.getId(), task);

        mockMvc.perform(post("/myRenovations/{id}/editTask/{taskId}", renovation.getId(), task.getId())
                        .param("taskName", " ") // Sending an invalid name
                        .param("taskDescription", "TestRenovationDescription"))
                .andExpect(status().isOk())
                .andExpect(view().name("taskForm"))
                .andExpect(model().attribute("renovation", renovation))
                .andExpect(model().attribute("taskNameError", RenovationValidation.TASK_NAME_INVALID_MESSAGE));

    }
    @Test
    void testPostEditTask_EmptyDescription_ErrorPopUp() throws Exception {
        Renovation renovation = new Renovation("TestRenovationName", "TestRenovationDescription");
        renovation.setId(1L);
        renovationService.addRenovation(renovation);
        when(renovationRepository.findById(1L)).thenReturn(Optional.of(renovation));
        Task task = new Task(renovation, "TestTaskName", "TestTaskDescription", "testIconFileName");
        task.setId(1L);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        renovationService.saveTask(renovation.getId(), task);

        mockMvc.perform(post("/myRenovations/{id}/editTask/{taskId}", renovation.getId(), task.getId())
                        .param("taskName", "TestRenovationName")
                        .param("taskDescription", " "))
                .andExpect(status().isOk())
                .andExpect(view().name("taskForm"))
                .andExpect(model().attribute("renovation", renovation))
                .andExpect(model().attribute("taskDescriptionError", RenovationValidation.TASK_DESCRIPTION_EMPTY_MESSAGE));

    }
    @Test
    void testPostEditTask_descriptionTooLong_ErrorPopUp() throws Exception {
        Renovation renovation = new Renovation("TestRenovationName", "TestRenovationDescription");
        renovation.setId(1L);
        renovationService.addRenovation(renovation);
        when(renovationRepository.findById(1L)).thenReturn(Optional.of(renovation));
        Task task = new Task(renovation, "TestTaskName", "TestTaskDescription", "testIconFileName");
        task.setId(1L);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        renovationService.saveTask(renovation.getId(), task);
        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.minusDays(1);
        String taskDescription = "A".repeat(RenovationValidation.RENOVATION_DESCRIPTION_CHAR_LIMIT + 1);


        mockMvc.perform(post("/myRenovations/{id}/editTask/{taskId}", renovation.getId(), task.getId())
                        .param("taskName", "TestRenovationName")
                        .param("taskDescription", taskDescription)
                        .param("taskDueDate", dueDate.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("taskForm"))
                .andExpect(model().attribute("renovation", renovation))
                .andExpect(model().attribute("taskDueDateError", RenovationValidation.TASK_DUE_DATE_IN_PAST_MESSAGE));

    }

    @Test
    void testPostEditTask_dueDateInPast_ErrorPopUp() throws Exception {
        Renovation renovation = new Renovation("TestRenovationName", "TestRenovationDescription");
        renovation.setId(1L);
        renovationService.addRenovation(renovation);
        when(renovationRepository.findById(1L)).thenReturn(Optional.of(renovation));
        Task task = new Task(renovation, "TestTaskName", "TestTaskDescription", "testIconFileName");
        task.setId(1L);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        renovationService.saveTask(renovation.getId(), task);
        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.minusDays(1);

        mockMvc.perform(post("/myRenovations/{id}/editTask/{taskId}", renovation.getId(), task.getId())
                        .param("taskName", "TestRenovationName") // Sending an invalid name
                        .param("taskDescription", "TestRenovationDescription")
                        .param("taskDueDate", dueDate.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("taskForm"))
                .andExpect(model().attribute("renovation", renovation))
                .andExpect(model().attribute("taskDueDateError", RenovationValidation.TASK_DUE_DATE_IN_PAST_MESSAGE));

    }
}
