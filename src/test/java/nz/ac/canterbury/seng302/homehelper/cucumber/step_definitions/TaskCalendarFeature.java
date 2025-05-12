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

import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@Transactional
public class TaskCalendarFeature {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RenovationRepository renovationRepository;

    private final User testUser;
    private final Renovation testRenovation;
    private MvcResult result;
    private final TestContext testContext;

    public TaskCalendarFeature(TestContext testContext) {
        this.testContext = testContext;
        testUser = testContext.getUser();
        testRenovation = testContext.getRenovation();
    }

    @When("The user double clicks the date {string} on the task calendar")
    public void the_user_double_clicks_the_date_on_the_task_calendar(String date) throws Exception {
        result = mockMvc.perform(get("/myRenovations/{id}/newTask?taskDueDate={date}", testRenovation.getId(), date)
                    .with(csrf())
                    .with(user(String.valueOf(testUser.getId())).password(testUser.getPassword()).roles("USER")))
                .andReturn();
    }

    @Then("They are directed to a new task form")
    public void they_are_directed_to_a_new_task_form() throws Exception {
        String expectedUrl = "/myRenovations/" + testRenovation.getId() + "/newTask";
        assertEquals(expectedUrl, result.getRequest().getRequestURI());
    }

    @And("The date is prefilled with {string}")
    public void the_date_is_prefilled_with(String date) throws Exception {
        assertEquals(date, Objects.requireNonNull(result.getModelAndView()).getModel().get("taskDueDate"));
    }

}
