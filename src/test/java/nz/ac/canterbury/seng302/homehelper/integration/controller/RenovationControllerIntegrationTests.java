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
}
