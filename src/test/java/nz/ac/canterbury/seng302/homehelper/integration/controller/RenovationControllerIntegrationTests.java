package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.validation.RenovationValidation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class RenovationControllerIntegrationTests {

    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private RenovationRepository renovationRepository;

    @SpyBean
    private TaskRepository taskRepository;

    @MockBean
    private RoomRepository roomRepository;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RenovationService renovationService;

    private Renovation renovation;

    @BeforeEach
    void setUpDatabase() {
        User user = new User("Test", "user", "user@test.com", "Password123!", "Password123!");
        userRepository.save(user);
        renovation = new Renovation("TestRenovationName", "TestRenovationDescription");
        renovation.setUser(user);
        renovationRepository.save(renovation);
        User secondUser = new User("Another", "user", "anotherUser@test.com", "Password123!", "Password123!");
        userRepository.save(secondUser);
    }

    @WithMockUser(username = "2")
    @Test
    void getAllUserRenovations_UserAccessOnlyTheirRenovations_HasNoRenovations() throws Exception {
        mockMvc.perform(get("/myRenovations"))
                .andExpect(status().isOk())
                .andExpect(view().name("myRenovations"))
                .andExpect(model().attribute("renovations", List.of()));
    }

    @WithMockUser(username = "2")
    @Test
    void getRenovation_UserAccessUnownedRenovation_RedirectsToNotFoundPage() throws Exception {
        mockMvc.perform(get("/myRenovations/{id}", renovation.getId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/notFound"));
    }

    @WithMockUser(username = "1")
    @Test
    void testGetTaskForm_DefaultValues() throws Exception {
        mockMvc.perform(get("/myRenovations/{id}/newTask", renovation.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("taskForm"))
                .andExpect(model().attribute("renovation", renovation));
    }

    @WithMockUser(username = "1")
    @Test
    void testPostTaskForm_WithValidParameters_ReturnToRenovationView() throws Exception {
        mockMvc.perform(post("/myRenovations/{id}/newTask", renovation.getId()).with(csrf())
                        .param("taskName", "Name")
                        .param("taskDescription", "Description"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations/" + renovation.getId()));
        Optional<Task> optionalTask = taskRepository.findByNameAndRenovation("Name", renovation.getId());
        assertTrue(optionalTask.isPresent());
        Task task = optionalTask.get();
        assertEquals("Name", task.getName());
        assertEquals("Description", task.getDescription());
    }

    @WithMockUser(username = "1")
    @Test
    void testPostTaskForm_WithInvalidName_errorPop() throws Exception {
        mockMvc.perform(post("/myRenovations/{id}/newTask", renovation.getId()).with(csrf())
                .param("taskName", "!InvalidTask") // Sending an invalid name
                .param("taskDescription", "Some Description"))

                .andExpect(status().isOk())
                .andExpect(view().name("taskForm"))
                .andExpect(model().attribute("renovation", renovation))
                .andExpect(model().attribute("taskNameError", RenovationValidation.TASK_NAME_INVALID_MESSAGE));
        verify(taskRepository, never()).save(any());
    }

    @WithMockUser(username = "1")
    @Test
    void testPostTaskForm_WithEmptyName_errorPop() throws Exception {
        mockMvc.perform(post("/myRenovations/{id}/newTask", renovation.getId()).with(csrf())
                        .param("taskName", " ") // Sending an invalid name
                        .param("taskDescription", "Some Description"))

                .andExpect(status().isOk())
                .andExpect(view().name("taskForm"))
                .andExpect(model().attribute("renovation", renovation))
                .andExpect(model().attribute("taskNameError", RenovationValidation.TASK_NAME_INVALID_MESSAGE));
        verify(taskRepository, never()).save(any());
    }

    @WithMockUser(username = "1")
    @Test
    void testPostTaskForm_withEmptyDescription_errorPop() throws Exception {
        mockMvc.perform(post("/myRenovations/{id}/newTask", renovation.getId()).with(csrf())
                        .param("taskName", "Task Name") // Sending an invalid name
                        .param("taskDescription", " "))

                .andExpect(status().isOk())
                .andExpect(view().name("taskForm"))
                .andExpect(model().attribute("renovation", renovation))
                .andExpect(model().attribute("taskDescriptionError", RenovationValidation.TASK_DESCRIPTION_EMPTY_MESSAGE));
        verify(taskRepository, never()).save(any());
    }

    @WithMockUser(username = "1")
    @Test
    void testPostTaskForm_withLongDescription_errorPop() throws Exception {
        String taskDescription = "A".repeat(RenovationValidation.RENOVATION_DESCRIPTION_CHAR_LIMIT + 1);

        mockMvc.perform(post("/myRenovations/{id}/newTask", renovation.getId()).with(csrf())
                        .param("taskName", "Task Name") // Sending an invalid name
                        .param("taskDescription", taskDescription))

                .andExpect(status().isOk())
                .andExpect(view().name("taskForm"))
                .andExpect(model().attribute("renovation", renovation))
                .andExpect(model().attribute("taskDescriptionError", RenovationValidation.TASK_DESCRIPTION_TOO_LONG_MESSAGE));
        verify(taskRepository, never()).save(any());
    }

    @WithMockUser(username = "1")
    @Test
    void testPostTaskForm_dueDateInPast_errorPopUp() throws Exception {
        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.minusDays(1);

        mockMvc.perform(post("/myRenovations/{id}/newTask", renovation.getId()).with(csrf())
                        .param("taskName", "Task Name") // Sending an invalid name
                        .param("taskDescription", "Task Description")
                        .param("taskDueDate", String.valueOf(dueDate)) )
                .andExpect(status().isOk())
                .andExpect(view().name("taskForm"))
                .andExpect(model().attribute("renovation", renovation))
                .andExpect(model().attribute("taskDueDateError", RenovationValidation.TASK_DUE_DATE_IN_PAST_MESSAGE));
        verify(taskRepository, never()).save(any());
    }

  @WithMockUser(username = "1")
  @Test
   void testPostSaveIcon_WithChangedIcon_ReturnToRenovationView() throws Exception {
        Task task = new Task(renovation, "TestTaskName", "TestTaskDescription", "testIconFileName");
        renovationService.saveTask(renovation.getId(), task);

        mockMvc.perform(post("/myRenovations/{id}/saveIcon", renovation.getId()).with(csrf())
                    .param("taskId", task.getId() + "")
                    .param("selectedIcon", "newFileName"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/myRenovations/" + renovation.getId()));
      Optional<Task> optionalTask = taskRepository.findByNameAndRenovation("TestTaskName", renovation.getId());
      assertTrue(optionalTask.isPresent());
      Task updatedTask = optionalTask.get();
      assertEquals("newFileName", updatedTask.getIconFileName());
    }

    @WithMockUser(username = "1")
    @Test
    void testPostSaveIcon_WithoutChangingIcon_ReturnToRenovationView() throws Exception {
        Task task = new Task(renovation, "TestTaskName", "TestTaskDescription", "testIconFileName");
        renovationService.saveTask(renovation.getId(), task);

        mockMvc.perform(post("/myRenovations/{id}/saveIcon", renovation.getId()).with(csrf())
                        .param("taskId", task.getId() + "")
                        .param("selectedIcon", "testIconFileName"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations/" + renovation.getId()));
        Optional<Task> optionalTask = taskRepository.findByNameAndRenovation("TestTaskName", renovation.getId());
        assertTrue(optionalTask.isPresent());
        Task updatedTask = optionalTask.get();
        assertEquals("testIconFileName", updatedTask.getIconFileName());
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
