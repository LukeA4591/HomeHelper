package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationController;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.validation.RenovationValidation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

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

}
