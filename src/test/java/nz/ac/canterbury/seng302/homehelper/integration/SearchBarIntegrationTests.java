package nz.ac.canterbury.seng302.homehelper.integration;

import nz.ac.canterbury.seng302.homehelper.controller.renovation.SearchController;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

// ChatGPT showed me these Hamcrest matchers
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;


@SpringBootTest
@AutoConfigureMockMvc
public class SearchBarIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RenovationRepository renovationRepository;

    @Autowired
    private UserRepository userRepository;

    private Renovation renovationOne;
    private Renovation renovationTwo;
    private Renovation renovationThree;

    @BeforeEach
    void setUp() {
        renovationRepository.deleteAll();
        userRepository.deleteAll();
        User user = new User("Test", "user", "user@test.com", "Password123!", "Password123!");
        userRepository.save(user);

        renovationOne = new Renovation("Kitchen", "Floor Walls");
        renovationOne.setUser(user);
        renovationRepository.save(renovationOne);

        renovationTwo = new Renovation("Bedroom", "Ceiling Walls");
        renovationTwo.setUser(user);
        renovationRepository.save(renovationTwo);

        renovationThree = new Renovation("Bathroom", "Tiles Floor Walls");
        renovationThree.setUser(user);
        renovationRepository.save(renovationThree);
    }

    @WithMockUser(username = "2")
    @Test
    void userHasMultipleRenovations_searchExactWordInName_returnTheOnlyMatchedEntry() throws Exception {
        mockMvc.perform(get("/search").param("search", "Bedroom"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("renovations", hasSize(1)))
                .andExpect(model().attribute("renovations", hasItem(
                        hasProperty("name", is("Bedroom"))
                )));
    }

    @WithMockUser(username = "1")
    @Test
    void userHasMultipleRenovations_searchPartialWord_returnEntriesContainingInput() throws Exception {
        mockMvc.perform(get("/search").param("search", "roo"))
                .andExpect(status().isOk())
                // Get renovations "Bedroom" and "Bathroom"
                .andExpect(model().attribute("renovations", hasSize(2)))
                .andExpect(model().attribute("renovations", hasItems(
                        hasProperty("name", is("Bathroom")),
                        hasProperty("name", is("Bedroom"))
                )));
    }

    @WithMockUser(username = "3")
    @Test
    void userHasMultipleRenovations_searchWordThatDoesNotExistInRenovations_returnNoEntriesAndShowErrorMessage() throws Exception {
        mockMvc.perform(get("/search").param("search", "garage"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("searchError", "No renovations match your search"));
    }

    @WithMockUser(username = "4")
    @Test
    void userHasMultipleRenovations_searchWordInDescription_returnEntriesContainingInput() throws Exception {
        mockMvc.perform(get("/search").param("search", "Floor"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(model().attribute("renovations", hasItems(
                        hasProperty("name", is("Bathroom")),
                        hasProperty("name", is("Kitchen"))
                )));

    }

    @WithMockUser(username = "6")
    @Test
    void userHasMultipleRenovations_searchWordWithRandomCapitalization_returnEntriesContainingInputIgnoringCase() throws Exception {
        mockMvc.perform(get("/search").param("search", "kItChEn"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("renovations", hasSize(1)))
                .andExpect(model().attribute("renovations", hasItem(
                        hasProperty("name", is("Kitchen"))
                )));
    }

    @WithMockUser(username = "5")
    @Test
    void userHasMultipleRenovations_searchWordWithBlankSpaceEitherSide_returnEntriesContainingInputIgnoringSpaces() throws Exception {
        mockMvc.perform(get("/search").param("search", "       Kitchen     "))
                .andExpect(status().isOk())
                .andExpect(model().attribute("renovations", hasSize(1)))
                .andExpect(model().attribute("renovations", hasItem(
                        hasProperty("name", is("Kitchen"))
                )));
    }



}
