package nz.ac.canterbury.seng302.homehelper.integration;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class TaskIntegrationTests {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private RenovationRepository renovationRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private TaskRepository taskRepository;

    private MockHttpSession authenticationSession;
    private Renovation renovation;
    private long renovationId;
    private long taskId;

    @BeforeEach
    void setUpDatabase() throws Exception {

        renovationRepository.deleteAll();
        userRepository.deleteAll();

        String plaintextPassword = "Password123!";
        String encryptedPassword = (passwordEncoder.encode(plaintextPassword));
        User user = new User("Test", "user", "user@test.com", encryptedPassword, encryptedPassword);
        user.setActivated(true);
        userRepository.save(user);

        renovation = new Renovation("TestRenovationName", "TestRenovationDescription");
        Task task = new Task(renovation, "Task Name", "Task Dscription", "/test/filename");

        renovation.addTask(task);
        renovation.setUser(user);
        renovationRepository.save(renovation);

        renovationId = renovation.getId();
        taskId = task.getId();

        MvcResult result = mockMvc.perform(post("/do_login")
                        .param("email", "user@test.com")
                        .param("password", "Password123!")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        authenticationSession = (MockHttpSession) result.getRequest().getSession(false);
        assertNotNull(authenticationSession);
        assertFalse(authenticationSession.isInvalid());
    }

    @Test
    void submitTaskForm_ValidDetails_CreatesNewTask() throws Exception {
        int numTasksBefore = renovation.getTasks().size();
        mockMvc.perform(post("/myRenovations/{id}/newTask", renovationId).session(authenticationSession).with(csrf())
                        .param("taskName", "Test Task 2")
                        .param("taskDescription", "Test Description")
                        .param("taskDueDate", "")
                        .param("dateInvalid", "")
                        .param("state", "In_Progress"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations/" + renovationId));

        assertThat(renovation.getTasks().size()).isEqualTo(numTasksBefore + 1);

        Task findTask = renovation.getTasks().stream().filter(t -> "Test Task 2".equals(t.getName())).findFirst()
                .orElseThrow(() -> new IllegalStateException("Task 'Test Task 2' not found"));

        assertEquals("Test Task 2", findTask.getName());
        assertEquals("Test Description", findTask.getDescription());
        assertEquals(Task.State.IN_PROGRESS, findTask.getState());
    }

    @Test
    void submitEditTaskForm_ValidDetails_UpdatesExistingTask() throws Exception {
        int numTasksBefore = renovation.getTasks().size();
        mockMvc.perform(post("/myRenovations/{id}/editTask/{taskId}", renovationId, taskId).session(authenticationSession).with(csrf())
                        .param("taskName", "New Name")
                        .param("taskDescription", "New Description")
                        .param("taskDueDate", "2026-07-01")
                        .param("dateInvalid", "")
                        .param("state", "Blocked")
                        .param("pageNumber", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations/" + renovationId + "?page=2"));

        assertThat(renovation.getTasks().size()).isEqualTo(numTasksBefore);

        Task findTask = renovation.getTasks().stream().filter(t -> taskId == t.getId()).findFirst()
                .orElseThrow(() -> new IllegalStateException("Task " + taskId + " not found"));

        assertEquals("New Name", findTask.getName());
        assertEquals("New Description", findTask.getDescription());
        assertEquals(Task.State.BLOCKED, findTask.getState());
        assertEquals(LocalDate.of(2026, 7, 1), findTask.getDueDate());
    }

    @Test
    void getTaskForm_WhenCreateTaskClicked_ThenLoadsCreateTaskPage() throws Exception {
        mockMvc.perform(get("/myRenovations/{id}/newTask", renovationId).session(authenticationSession))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/renovation/createEditTaskPage"))
                .andExpect(model().attributeExists("renovation", "isNewTask", "formTitle", "buttonName", "taskState"))
                .andExpect(model().attribute("isNewTask", true))
                .andExpect(model().attribute("taskState", Task.State.NOT_STARTED));
    }

    @Test
    void getEditTaskForm_WhenEditClicked_ThenLoadsEditTaskPage() throws Exception {
        mockMvc.perform(get("/myRenovations/{id}/editTask/{taskId}", renovationId, taskId).session(authenticationSession))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/renovation/createEditTaskPage"))
                .andExpect(model().attributeExists("task", "taskName", "taskDescription", "roomIds", "isNewTask", "pageNumber", "taskState"))
                .andExpect(model().attribute("isNewTask", false));
    }


}
