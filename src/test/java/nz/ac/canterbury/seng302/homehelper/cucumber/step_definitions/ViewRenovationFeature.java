package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.context.TestContext;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ModelMap;

import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class ViewRenovationFeature {

    @Autowired
    private MockMvc mockMvc;
    private final TestContext testContext;

    public ViewRenovationFeature(TestContext testContext) {
        this.testContext = testContext;
    }

    @Given("There exists a renovation with name {string} and description {string}")
    public void createExistingRenvoation(String name, String description){
        Renovation renovation = new Renovation(name, description);
        renovation.setOwner(testContext.getUser());
        testContext.renovationRepository.save(renovation);
        testContext.setRenovation(renovation);
    }

    @When("I click on the renovation")
    public void clickOnRenovation() throws Exception {
        Renovation renovation = testContext.getRenovation();
        User user = testContext.getUser();
        testContext.setResult(mockMvc.perform(get("/myRenovations/" + renovation.getId())
                .with(csrf())
                .with(user(String.valueOf(user.getId())).password(user.getPassword()).roles("USER")))
                .andExpect(status().isOk())
                .andReturn());
    }
    @Then("I can see the renovation record information with name {string} and description {string}")
    public void canSeeRenovationRecordInformation(String name, String description) throws Exception {
        ModelMap model = requireNonNull(testContext.getResult().getModelAndView()).getModelMap();
        Renovation renovation = (Renovation) model.getAttribute("renovation");
        assertNotNull(renovation, "Expected 'renovation' attribute in model but it was null");
        assertEquals(name, renovation.getName());
        assertEquals(description, renovation.getDescription());
    }
}
