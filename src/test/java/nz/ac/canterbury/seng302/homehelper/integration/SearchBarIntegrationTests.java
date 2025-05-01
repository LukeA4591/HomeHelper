package nz.ac.canterbury.seng302.homehelper.integration;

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

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@AutoConfigureMockMvc
public class SearchBarIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RenovationRepository renovationRepository;

    @Autowired
    private UserRepository userRepository;



    @BeforeEach
    void setUp() {
        renovationRepository.deleteAll();
        userRepository.deleteAll();
        User user = new User("Test", "user", "user@test.com", "Password123!", "Password123!");
        user.setId(1L);
        userRepository.save(user);

        Renovation renovationOne = new Renovation("Kitchen", "Floor");
        renovationOne.setUser(user);
        renovationRepository.save(renovationOne);

        Renovation renovationTwo = new Renovation("Bedroom", "Ceiling");
        renovationTwo.setUser(user);
        renovationRepository.save(renovationTwo);

        Renovation renovationThree = new Renovation("Bathroom", "Tiles Floor");
        renovationThree.setUser(user);
        renovationRepository.save(renovationThree);
    }

    @WithMockUser(username = "1")
    @Test
    void userHasMultipleRenovations_searchExactWordInName_returnTheOnlyMatchedEntry() throws Exception {
        mockMvc.perform(get("/myRenovations/search").param("name", "Kitchen"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("renovations", hasSize(1)))
                .andExpect(model().attribute("renovations[0].name", "Kitchen"));
    }

    @WithMockUser(username = "1")
    @Test
    void userHasMultipleRenovations_searchPartialWord_returnEntriesContainingInput() throws Exception {
        mockMvc.perform(get("/myRenovations/search").param("search", "room"))
                .andExpect(status().isOk())
                // Get renovations "Bedroom" and "Bathroom"
                .andExpect(model().attribute("renovations", hasSize(2)))
                .andExpect(model().attribute("renovations[0].name", "Bathroom"))
                .andExpect(model().attribute("renovations[1].name", "Bedroom"));
    }

    @WithMockUser(username = "1")
    @Test
    void userHasMultipleRenovations_searchWordThatDoesNotExistInRenovations_returnNoEntriesAndShowErrorMessage() throws Exception {
        mockMvc.perform(get("/myRenovations/search").param("search", "garage"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("renovationEmptySearchError", "No renovations match your search"));
    }

    @WithMockUser(username = "1")
    @Test
    void userHasMultipleRenovations_searchWordInDescription_returnEntriesContainingInput() throws Exception {
        mockMvc.perform(get("/myRenovations/search").param("search", "Floor"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("renovations[1].name", "Kitchen"))
                .andExpect(model().attribute("renovations[0].name", "Bathroom"));

    }

    @WithMockUser(username = "1")
    @Test
    void userHasMultipleRenovations_searchWordWithRandomCapitalization_returnEntriesContainingInputIgnoringCase() throws Exception {
        mockMvc.perform(get("/myRenovations/search").param("search", "kItChEn"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("renovations", hasSize(1)))
                .andExpect(model().attribute("renovations[0].name", "Kitchen"));
    }

    @WithMockUser(username = "1")
    @Test
    void userHasMultipleRenovations_searchWordWithBlankSpaceEitherSide_returnEntriesContainingInputIgnoringSpaces() throws Exception {
        mockMvc.perform(get("/myRenovations/search").param("search", "       Kitchen     "))
                .andExpect(status().isOk())
                .andExpect(model().attribute("renovations", hasSize(1)))
                .andExpect(model().attribute("renovations[0].name", "Kitchen"));
    }



}
