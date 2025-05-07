package nz.ac.canterbury.seng302.homehelper.integration;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
@SpringBootTest
@AutoConfigureMockMvc
public class TagAutocompleteIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TagService tagService;

    @Autowired
    private RenovationRepository renovationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User user;

    @BeforeEach
    void setUpDatabase() throws Exception {
        renovationRepository.deleteAll();
        userRepository.deleteAll();

        String plaintextPassword = "Password123!";
        String encryptedPassword = (passwordEncoder.encode(plaintextPassword));
        user = new User("Test", "user", "user@test.com", encryptedPassword, encryptedPassword);
        user.setActivated(true);
        userRepository.save(user);

        Renovation renovationOne = new Renovation("Kitchen", "Floor Walls Island");
        renovationOne.setUser(user);
        renovationRepository.save(renovationOne);

        Renovation renovationTwo = new Renovation("Bedroom", "Ceiling Walls");
        renovationTwo.setUser(user);
        renovationRepository.save(renovationTwo);

        Renovation renovationThree = new Renovation("Bathroom", "Tiles Floor Walls");
        renovationThree.setUser(user);
        renovationRepository.save(renovationThree);

        tagService.save(new Tag("New", renovationOne));
        tagService.save(new Tag("Fix", renovationOne));
        tagService.save(new Tag("Table", renovationOne));

        tagService.save(new Tag("New", renovationTwo));
        tagService.save(new Tag("Fix", renovationTwo));
        tagService.save(new Tag("Ceiling", renovationTwo));

        tagService.save(new Tag("Old", renovationThree));
        tagService.save(new Tag("Fix", renovationThree));
        tagService.save(new Tag("Flooring", renovationThree));
    }

    @Test
    public void userHasMultipleRenovationsWithTags_userSearchesForExactTag_returnCorrespondingTag() throws Exception {
        mockMvc.perform(get("/myRenovations/{id}").param("tagSearch", "Table")
                .with(csrf())
                .with(user(String.valueOf(user.getId())).password(user.getPassword()).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(model().attribute("searchedTags", hasSize(1)))
                .andExpect(model().attribute("searchedTags", hasItems(
                        hasProperty("tag", is("Table"))
                )));
    }

    @Test
    public void userHasMultipleRenovationsWithTags_userSearchesForPartialTag_returnTagsThatMatch() throws Exception {
        mockMvc.perform(get("/myRenovations/{id}").param("tagSearch", "Ne")
                        .with(csrf())
                        .with(user(String.valueOf(user.getId())).password(user.getPassword()).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(model().attribute("searchedTags", hasSize(1)))
                .andExpect(model().attribute("searchedTags", hasItems(
                        hasProperty("tag", is("New"))
                )));
    }

    @Test
    public void userHasMultipleRenovationsWithTags_userSelectsTagAndSearchesIt_returnRenovationsWithRelevantTag() throws Exception {
        mockMvc.perform(get("/myRenovations/{id}").param("tagSearch", "New")
                        .with(csrf())
                        .with(user(String.valueOf(user.getId())).password(user.getPassword()).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(model().attribute("searchedTags", hasSize(1)))
                .andExpect(model().attribute("searchedTags", hasItems(
                        hasProperty("tag", is("New"))
                )));
    }

    @Test
    public void userHasMultipleRenovationsWithTags_userLooksForTagThatDoesntExist_showNoMatchesMessage() throws Exception {
        mockMvc.perform(get("/myRenovations/{id}").param("tagSearch", "NonExistentTag")
                        .with(csrf())
                        .with(user(String.valueOf(user.getId())).password(user.getPassword()).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(model().attribute("searchedTags", hasSize(0)))
                .andExpect(model().attribute("tagSearchErrorMessage", "No matching tags"));
    }

    @Test
    public void userLooksForTagThatDoesntExist_userAddsTag_tagIsAddedToRenovation() throws Exception {
        Renovation renovation = renovationRepository.findAll().get(0);
        tagService.save(new Tag("BrandNew", renovation));

        mockMvc.perform(get("/myRenovations/{id}").param("tagSearch", "BrandNew")
                        .with(csrf())
                        .with(user(String.valueOf(user.getId())).password(user.getPassword()).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(model().attribute("renovation.tags", hasSize(4)))
                .andExpect(model().attribute("renovation.tags", hasItems(
                        hasProperty("tag", is("BrandNew"))
                )));
    }


}
