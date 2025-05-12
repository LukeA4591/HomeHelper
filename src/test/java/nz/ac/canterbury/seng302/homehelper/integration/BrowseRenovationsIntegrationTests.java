package nz.ac.canterbury.seng302.homehelper.integration;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
public class BrowseRenovationsIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RenovationService renovationService;


    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RenovationRepository renovationRepository;

    @BeforeEach
    void setUp() {
        User testUser1 = new User("John", "Smith", "john.smith@gmail.com", "password", "password");
        userRepository.save(testUser1);
        User testUser2 = new User("First", "Last", "t@e.st", "Abc123!!", "Abc123!!");
        userRepository.save(testUser2);
        for (int i = 0; i < 10; i++) {
            Renovation newRenovation = new Renovation("Reno " + i, "Description " + i);
            newRenovation.setPublic(i % 2 == 0);
            newRenovation.setUser(i % 4 == 0 ? testUser1 : testUser2);
            LocalDateTime date = LocalDateTime.now();
            if (i % 3 == 0) {
                date = date.plusDays(i);
            }
            if (i % 5 == 0) {
                date = date.minusYears(i);
            }
            if (i % 2 == 0) {
                date = date.minusMonths(i);
            }
            newRenovation.setCreatedTimestamp(date);
            renovationRepository.save(newRenovation);
        }
    }

    /*Chat GPT helped write this test*/
    @Test
    void testBrowseRenovations_WhenPageVisited_AllRenovationsPublic() throws Exception {
        MvcResult result = mockMvc.perform(get("/browse"))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/renovation/browseRenovationsPage"))
                .andReturn();

        ModelAndView mav = result.getModelAndView();

        List<Renovation> renovations = (List<Renovation>) mav.getModel().get("renovations");
        LocalDateTime lastDate = LocalDateTime.MAX;
        for (Renovation renovation : renovations) {
            assertTrue(renovation.getIsPublic());
            assertTrue(lastDate.isAfter(renovation.getCreatedTimestamp()));
        }
    }
}
