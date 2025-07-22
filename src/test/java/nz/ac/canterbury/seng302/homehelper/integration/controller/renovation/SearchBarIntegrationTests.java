package nz.ac.canterbury.seng302.homehelper.integration.controller.renovation;

import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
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
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// ChatGPT showed me these Hamcrest matchers


@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class SearchBarIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RenovationRepository renovationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockHttpSession authenticationSession;

    @BeforeEach
    void setUpDatabase() throws Exception {
        renovationRepository.deleteAll();
        userRepository.deleteAll();

        String plaintextPassword = "Password123!";
        String encryptedPassword = (passwordEncoder.encode(plaintextPassword));
        User user = new User("Test", "user", "user@test.com", encryptedPassword, encryptedPassword);
        user.setActivated(true);
        userRepository.save(user);

        Renovation renovationOne = new Renovation("Kitchen", "Floor Walls");
        renovationOne.setOwner(user);
        renovationRepository.save(renovationOne);

        Renovation renovationTwo = new Renovation("Bedroom", "Ceiling Walls");
        renovationTwo.setOwner(user);
        renovationRepository.save(renovationTwo);

        Renovation renovationThree = new Renovation("Bathroom", "Tiles Floor Walls");
        renovationThree.setOwner(user);
        renovationRepository.save(renovationThree);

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
    void userHasMultipleRenovations_searchExactWordInName_returnTheOnlyMatchedEntry() throws Exception {
        mockMvc.perform(get("/myRenovations").param("search", "Bedroom").session(authenticationSession))
                .andExpect(status().isOk())
                .andExpect(model().attribute("pagination", hasProperty("items", hasSize(1))))
                .andExpect(model().attribute("pagination", hasProperty("items",
                        hasItem(hasProperty("name", is("Bedroom"))))));
    }

    @Test
    void userHasMultipleRenovations_searchPartialWord_returnEntriesContainingInput() throws Exception {
        mockMvc.perform(get("/myRenovations").param("search", "roo").session(authenticationSession))
                .andExpect(status().isOk())
                // Get renovations "Bedroom" and "Bathroom"
                .andExpect(model().attribute("pagination", hasProperty("items", hasSize(2))))
                .andExpect(model().attribute("pagination", hasProperty("items",
                        hasItems(
                                hasProperty("name", is("Bathroom")),
                                hasProperty("name", is("Bedroom"))
                        ))));
    }

    @Test
    void userHasMultipleRenovations_searchWordThatDoesNotExistInRenovations_returnNoEntriesAndShowErrorMessage() throws Exception {
        mockMvc.perform(get("/myRenovations").param("search", "garage").session(authenticationSession))
                .andExpect(status().isOk())
                .andExpect(model().attribute("searchError", "No renovations match your search"));
    }

    @Test
    void userHasMultipleRenovations_searchWordInDescription_returnEntriesContainingInput() throws Exception {
        mockMvc.perform(get("/myRenovations")
                        .param("search", "Floor")
                        .session(authenticationSession))
                .andExpect(status().isOk())
                .andExpect(model().attribute("pagination", hasProperty("items",
                        hasItems(
                                hasProperty("name", is("Bathroom")),
                                hasProperty("name", is("Kitchen"))
                        )
                )));
    }

    @Test
    void userHasMultipleRenovations_searchWordWithRandomCapitalization_returnEntriesContainingInputIgnoringCase() throws Exception {
        mockMvc.perform(get("/myRenovations").param("search", "kItChEn").session(authenticationSession))
                .andExpect(status().isOk())
                .andExpect(model().attribute("pagination", hasProperty("items", hasSize(1))))
                .andExpect(model().attribute("pagination", hasProperty("items",
                        hasItem(hasProperty("name", is("Kitchen"))))));
    }

    @Test
    void userHasMultipleRenovations_searchWordWithBlankSpaceEitherSide_returnEntriesContainingInputIgnoringSpaces() throws Exception {
        mockMvc.perform(get("/myRenovations").param("search", "       Kitchen     ").session(authenticationSession))
                .andExpect(status().isOk())
                .andExpect(model().attribute("pagination", hasProperty("items", hasSize(1))))
                .andExpect(model().attribute("pagination", hasProperty("items",
                        hasItem(hasProperty("name", is("Kitchen"))))));
    }


}
