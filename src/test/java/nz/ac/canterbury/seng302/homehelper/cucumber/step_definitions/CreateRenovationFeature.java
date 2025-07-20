package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.core.internal.com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.cucumber.context.TestContext;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.util.AssertionErrors.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class CreateRenovationFeature {
    @Autowired
    private MockMvc mockMvc;
    private final TestContext testContext;
    private final Map<String, String> formInput;

    public CreateRenovationFeature(TestContext testContext) {
        formInput = new HashMap<>();
        this.testContext = testContext;
    }

    /**
     * Ensures that the database is fully reset between scenario outline examples
     */
    @Before
    public void resetDatabase() {
        testContext.renovationRepository.deleteAll();
        testContext.userRepository.deleteAll();
    }

    @When("I click Create New Renovation Record")
    public void iClickCreateNewRenovationRecord() throws Exception {
        User user = testContext.getUser();
        testContext.setResult(mockMvc.perform(get("/myRenovations/newRenovation")
                        .with(csrf())
                        .with(user(String.valueOf(user.getId())).password(user.getPassword()).roles("USER")))
                .andExpect(status().isOk())
                .andReturn());
    }

    @Then("I see a form to create a new renovation record")
    public void iSeeAFormToCreateARenovationRecord() throws Exception {
        String view = testContext.getResult().getModelAndView().getViewName();
        assertEquals("Incorrect View",view, "pages/renovation/createEditRenovationPage");
    }


    @Given("I input {string} into the renovation record {string} field")
    public void insertRenovationName(String value, String field) {
        formInput.put(field, value);
    }

    @When("I click the Create button")
    public void clickCreateButton() throws Exception {
        User user = testContext.getUser();
        String name = formInput.getOrDefault("name", "");
        String description = formInput.getOrDefault("description", "");

        testContext.setResult(mockMvc.perform(post("/myRenovations/newRenovation")
                        .param("name", name)
                        .param("description", description)
                        .param("roomName[]", "")
                        .with(csrf())
                        .with(user(String.valueOf(user.getId())).password(user.getPassword()).roles("USER")))
                .andExpect(status().is3xxRedirection())
                .andReturn());

        String redirectUrl = testContext.getResult().getResponse().getRedirectedUrl();

        // Parse ID from redirect URL (assuming last segment is the ID)
        String[] parts = redirectUrl.split("/");
        long renovationId = Long.parseLong(parts[parts.length - 1]);

        // Fetch Renovation from repository
        Renovation renovation = testContext.renovationRepository.findById(renovationId).orElse(null);

        // Set Renovation in testContext for later assertions
        assert renovation != null;
        testContext.setRenovation(renovation);
    }

    @Then("A new renovation record is created with name {string} and description {string}")
    public void renovationIsCreated(String name, String description) throws Exception {
        Renovation renovation = testContext.getRenovation();
        assertEquals("Renovation's name should be the same as input", name, renovation.getName());
        assertEquals("Renovation's description should be the same as input", description, renovation.getDescription());
    }

    @Then("The user is redirected to the created renovation page")
    public void userIsRedirectedToTheCreatedRenovationPage() throws Exception {
        Renovation renovation = testContext.getRenovation();
        String expectedUrl = "/myRenovations/" + renovation.getId();
        Assertions.assertEquals(expectedUrl, testContext.getResult().getResponse().getRedirectedUrl());

    }


}
