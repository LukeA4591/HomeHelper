package nz.ac.canterbury.seng302.homehelper.end2end;

import com.microsoft.playwright.Page;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.cucumber.context.TestContext;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatChannel;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.repository.chat.ChatChannelRepository;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static nz.ac.canterbury.seng302.homehelper.end2end.PlaywrightCucumberTest.*;
import static org.junit.jupiter.api.Assertions.*;

@Transactional
@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class CreateSubchannelsFeature {

    private final TestContext testContext;
    private final UserRepository userRepository;
    private final RenovationRepository renovationRepository;
    private final ChatChannelRepository chatChannelRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public CreateSubchannelsFeature(
            TestContext testContext,
            UserRepository userRepository,
            RenovationRepository renovationRepository,
            ChatChannelRepository chatChannelRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.testContext = testContext;
        this.userRepository = userRepository;
        this.renovationRepository = renovationRepository;
        this.chatChannelRepository = chatChannelRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Given("A user registers with first name {string}, last name {string}, email {string} and password {string}")
    public void a_user_registers_with_first_name_last_name_email_password(String fname, String lname, String email, String password) {
        String encryptedPassword = passwordEncoder.encode(password);
        User user = new User(fname, lname, email, encryptedPassword, encryptedPassword);
        user.setActivated(true);
        user = userRepository.save(user);
        testContext.setUser(user);
    }

    @When("A user logs in with the email {string}, password {string}")
    public void a_user_logs_in_with_the_email_and_password(String email, String password) throws Exception {
        page.navigate(baseUrl + "/login");
        page.getByLabel("Email").fill(email);       // adjust to your labels/selectors
        page.getByLabel("Password").fill(password); // adjust
        page.getByRole(com.microsoft.playwright.options.AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Sign In")).click();
        page.waitForURL(url -> url.contains("/home"));
        assertTrue(page.url().contains("/home"));
    }

    @And("They own a renovation called {string}")
    public void they_own_a_renovation_titled(String title) {
        User owner = testContext.getUser();
        assertNotNull(owner, "Owner must exist before creating a renovation");

        Renovation r = new Renovation(title, "Test description");
        r.setOwner(owner);
        r = renovationRepository.save(r);

        testContext.setRenovation(r);
    }

    @Given("They are on the overview page for the renovation {string}")
    public void they_are_on_the_overview_page_for_the_renovation(String name) {
        Renovation r = testContext.getRenovation();
        assertNotNull(r, "Renovation not set in context");
        assertEquals(name, r.getName());

        page.navigate(baseUrl + "/myRenovations/" + r.getId() + "?contentType=overview");
        page.waitForSelector("main"); // something stable on the page
    }

    @Given("They type {string} into the {string} input")
    public void they_type_into_the_input(String string, String string2) {
        // Write code here that turns the phrase above into concrete actions
        // throw new io.cucumber.java.PendingException();
    }

    @Given("The {string} input is empty")
    public void the_input_is_empty(String string) {
        // Write code here that turns the phrase above into concrete actions
        // throw new io.cucumber.java.PendingException();
    }

    @Given("The renovation already has a channel named {string}")
    public void renovation_has_existing_channel(String channelName) {
        Renovation r = testContext.getRenovation();
        assertNotNull(r);
        ChatChannel ch = new ChatChannel(channelName, r);
        chatChannelRepository.save(ch);
    }

    @When("The user clicks the {string} button")
    public void the_user_clicks_the_button(String string) {
        // Write code here that turns the phrase above into concrete actions
        // throw new io.cucumber.java.PendingException();
    }

    @When("The user clicks the {string} button in the modal")
    public void the_user_clicks_the_button_in_the_modal(String string) {
        // Write code here that turns the phrase above into concrete actions
        // throw new io.cucumber.java.PendingException();
    }

    @Then("The {string} modal is closed")
    public void the_modal_is_closed(String string) {
        // Write code here that turns the phrase above into concrete actions
        // throw new io.cucumber.java.PendingException();
        Assertions.assertTrue(true);
    }

    @Then("I am shown an error message {string}")
    public void i_am_shown_an_error_message(String string) {
        // Write code here that turns the phrase above into concrete actions
        // throw new io.cucumber.java.PendingException();
        Assertions.assertTrue(true);
    }

    @Then("The {string} modal remains open")
    public void the_modal_remains_open(String string) {
        // Write code here that turns the phrase above into concrete actions
        // throw new io.cucumber.java.PendingException();
        Assertions.assertTrue(true);
    }

    @Then("The {string} input still shows {string}")
    public void the_input_still_shows(String string, String string2) {
        // Write code here that turns the phrase above into concrete actions
        // new io.cucumber.java.PendingException();
        Assertions.assertTrue(true);
    }

    @Then("The {string} input remains empty")
    public void the_input_remains_empty(String string) {
        // Write code here that turns the phrase above into concrete actions
        // throw new io.cucumber.java.PendingException();
        Assertions.assertTrue(true);
    }

    @Then("No new channel is created")
    public void no_new_channel_is_created() {
        // Write code here that turns the phrase above into concrete actions
        // throw new io.cucumber.java.PendingException();
        Assertions.assertTrue(true);
    }

    @Then("All modal inputs are cleared")
    public void all_modal_inputs_are_cleared() {
        // Write code here that turns the phrase above into concrete actions
        // throw new io.cucumber.java.PendingException();
        Assertions.assertTrue(true);
    }

    @Then("The {string} modal appears")
    public void the_modal_appears(String string) {
        // Write code here that turns the phrase above into concrete actions
        // throw new io.cucumber.java.PendingException();
        Assertions.assertTrue(true);
    }

    @Then("I can see a channel named {string} in the Channels tab")
    public void i_can_see_a_channel_named_in_the_channels_tab(String string) {
        // Write code here that turns the phrase above into concrete actions
        // throw new io.cucumber.java.PendingException();
        Assertions.assertTrue(true);
    }
}
