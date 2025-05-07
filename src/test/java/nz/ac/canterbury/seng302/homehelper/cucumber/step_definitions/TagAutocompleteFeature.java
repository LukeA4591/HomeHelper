package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;

@Component
public class TagAutocompleteFeature {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RenovationRepository renovationRepository;

    @Autowired
    private TagRepository tagRepository;

    private User testUser;
    private Renovation testRenovation;
    private MvcResult result;
    private String searchInput;

    @Given("They are viewing the renovation page for {string}")
    public void they_are_viewing_the_renovation_page_for(String string) throws Exception {
        testRenovation = renovationRepository.findByUserId(testUser).get(0);
        result = mockMvc.perform(get("/myRenovations/" + testRenovation.getId())
                        .with(user(String.valueOf(testUser.getId())).password(testUser.getPassword()).roles("USER")))
                .andReturn();

        assertEquals(200, result.getResponse().getStatus());
    }

    @Given("The following tags exist in the system:")
    public void the_following_tags_exist_in_the_system(io.cucumber.datatable.DataTable dataTable) {
        // Write code here that turns the phrase above into concrete actions
        // For automatic transformation, change DataTable to one of
        // E, List<E>, List<List<E>>, List<Map<K,V>>, Map<K,V> or
        // Map<K, List<V>>. E,K,V must be a String, Integer, Float,
        // Double, Byte, Short, Long, BigInteger or BigDecimal.
        //
        // For other transformations you can register a DataTableType.
        throw new io.cucumber.java.PendingException();
    }

    @When("The user inputs {string} into the tag search bar")
    public void the_user_inputs_into_the_tag_search_bar(String string) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("The user sees autocomplete suggestions containing {string}")
    public void the_user_sees_autocomplete_suggestions_containing(String string) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Given("They have typed {string} into the tag search bar")
    public void they_have_typed_into_the_tag_search_bar(String string) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Given("Autocomplete suggestions are visible")
    public void autocomplete_suggestions_are_visible() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }
    @When("They click on the {string} suggestion")
    public void they_click_on_the_suggestion(String string) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("The tag {string} is added to the renovation record")
    public void the_tag_is_added_to_the_renovation_record(String string) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("The tag search bar is cleared")
    public void the_tag_search_bar_is_cleared() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("They see the message {string}")
    public void they_see_the_message(String string) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Given("The message {string} is visible")
    public void the_message_is_visible(String message) {
        assertEquals("No matching tags", message);
    }

    @When("The user creates the new tag")
    public void the_user_creates_the_new_tag() {
        Tag newTag = new Tag(searchInput.toLowerCase(), testRenovation);
        tagRepository.save(newTag);
    }

    @Then("The tag input field is cleared")
    public void the_tag_input_field_is_cleared() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }
    @Then("The tag {string} is added to the autocomplete list for future usage")
    public void the_tag_is_added_to_the_autocomplete_list_for_future_usage(String string) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

}
