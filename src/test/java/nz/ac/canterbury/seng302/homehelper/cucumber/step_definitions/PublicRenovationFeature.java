//ChatGPT helped in how to write these as I was really unsure on how to write them myself with mocking, everything I tried wasn't working
package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.cucumber.context.TestContext;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
public class PublicRenovationFeature {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RenovationRepository renovationRepository;

    private final TestContext testContext;

    private User testUser;
    private Renovation testRenovation;
    private MvcResult result;

    public PublicRenovationFeature(TestContext testContext) {
        this.testContext = testContext;
    }

    @Given("A user with the email {string} is logged in")
    public void a_user_with_the_email_is_logged_in(String email) {
        testUser = new User("Test", "user", email, "Password123!", "Password123!");
        userRepository.save(testUser);
        testContext.setUser(testUser);

    }

    @And("They own a renovation titled {string}")
    public void they_own_a_renovation_titled(String title) {
        testRenovation = new Renovation(title, "Test description");
        testRenovation.setUser(testUser);
        renovationRepository.save(testRenovation);
        testContext.setRenovation(testRenovation);
    }

    @And("The renovation visibility is set to {string}")
    public void the_renovation_visibility_is_set_to(String isPublic) {
        testRenovation.setPublic(Boolean.valueOf(isPublic));
        renovationRepository.save(testRenovation);
    }

    @When("The user sets the renovation visibility to {string}")
    public void the_user_sets_the_renovation_visibility_to(String isPublic) throws Exception {
        result = mockMvc.perform(post("/myRenovations/{id}/setVisibility", testRenovation.getId())
                        .param("isPublic", isPublic)
                        .with(csrf())
                        .with(user(String.valueOf(testUser.getId())).password(testUser.getPassword()).roles("USER")))
                .andExpect(status().is3xxRedirection())
                .andReturn();
    }

    @Then("The renovation is set to public")
    public void the_renovation_is_set_to_public() {
        Optional<Renovation> editedRenovation = renovationRepository.findById(testRenovation.getId());
        assertTrue(editedRenovation.isPresent());
        assertTrue(editedRenovation.get().getIsPublic());
    }

    @And("The user is redirected to the individual renovation page")
    public void the_user_is_redirected_to_the_individual_renovation_page() {
        String expectedUrl = "/myRenovations/" + testRenovation.getId();
        assertEquals(expectedUrl, result.getResponse().getRedirectedUrl());
    }

    @Then("The renovation is set to private")
    public void the_renovation_is_set_to_private() {
        Optional<Renovation> editedRenovation = renovationRepository.findById(testRenovation.getId());
        assertTrue(editedRenovation.isPresent());
        assertFalse(editedRenovation.get().getIsPublic());
    }
}
