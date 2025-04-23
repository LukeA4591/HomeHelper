package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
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

    @Autowired
    private UserRepository userRepository;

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
    void showNewRenovationForm_whenUserAuthenticated() throws Exception {
        mockMvc.perform(get("/myRenovations/newRenovation"))
                .andExpect(status().isOk())
                .andExpect(view().name("renovationForm"))
                .andExpect(model().attribute("isNewRenovation", true));
    }

    @Test
    void redirectToLogin_whenUnauthenticated() throws Exception {
        mockMvc.perform(get("/myRenovations/newRenovation"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Transactional
    @Test
    void postNewRenovationForm_allValidInputs() throws Exception {
        //List<User> users = userRepository.findByEmail("user@test.com");
        //User mockUser = users.get(0);

        //mockMvc.perform(post("/myRenovations/newRenovation")
                    //.param("renovationName", "New Renovation")
                //.param("renovationDescription", "Test Description")
                    //.param("roomName[]", "Living Room", "Kitchen")
                    //.with(csrf())
                        //.with(user(String.valueOf(mockUser.getId())).password(mockUser.getPassword()).roles("USER")))
                //.andExpect(status().is3xxRedirection())
                //.andExpect(redirectedUrl("/myRenovations"));
    }
}
