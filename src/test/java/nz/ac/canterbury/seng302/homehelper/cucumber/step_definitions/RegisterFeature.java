package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.ui.ModelMap;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;
import java.util.Map;

import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@Transactional
@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class RegisterFeature {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    private MvcResult result;

    private Map<String, String> formData;

    @Before
    public void setup() {
        formData = new HashMap<>();
    }

    @Given("a user exists with first name {string}, last name {string}, email {string}, password {string}, retype password {string}")
    public void a_user_exists_with_first_name_last_name_email_password_retype_password(String firstName, String lastName, String email, String password, String retypePassword) {
        User user = new User(firstName, lastName, email, password, retypePassword);
        userRepository.save(user);
    }

    @Given("I am on the registration form")
    public void i_am_on_the_registration_form() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/auth/registerPage"));
    }

    @When("I enter {string} as the {string} on the registration form")
    public void i_enter_as_the_on_the_registration_form(String value, String fieldName) {
        formData.put(fieldToParamName(fieldName), value);
    }

    @When("I click the Sign Up button on the registration form")
    public void i_click_the_sign_up_button_on_the_registration_form() throws Exception {
        result = mockMvc.perform(post("/register")
                        .param("fname", formData.getOrDefault("fname", ""))
                        .param("lname", formData.getOrDefault("lname", ""))
                        .param("email", formData.getOrDefault("email", ""))
                        .param("password", formData.getOrDefault("password", ""))
                        .param("retypePassword", formData.getOrDefault("retypePassword", ""))
                        .with(csrf()))
                .andReturn();
    }

    @Then("I should see an error message for the field {string} {string} on the registration form")
    public void i_should_see_an_error_message_for_the_field_on_the_registration_form(String fieldName, String errorMessage) {
        ModelMap model = requireNonNull(result.getModelAndView()).getModelMap();
        System.out.println(model);
        assertEquals(errorMessage, model.getAttribute(fieldToErrorParam(fieldName)));
    }

    @Then("no account should be created")
    public void no_account_should_be_created() {

    }

    private String fieldToParamName(String field) {
        return switch (field) {
            case "first name" -> "fname";
            case "last name" -> "lname";
            case "email" -> "email";
            case "password" -> "password";
            case "retype password" -> "passwordRetype";
            default -> throw new IllegalArgumentException("Param - Unknown field: " + field);
        };
    }

    private String fieldToErrorParam(String field) {
        return switch (field) {
            case "first name" -> "firstNameError";
            case "last name" -> "lastNameError";
            case "email" -> "emailError";
            case "password" -> "passwordError";
            default -> throw new IllegalArgumentException("Error param - Unknown field: " + field);
        };
    }

//    @Given("I am on the registration form")
//    public void i_am_on_the_registration_form() throws Exception {
//        mockMvc.perform(get("/register"))
//                .andExpect(status().isOk())
//                .andExpect(view().name("pages/auth/registerPage"));
//    }
//
//
//    @When("I click the {string} button")
//    public void i_click_the_button(String string) {
//        // Write code here that turns the phrase above into concrete actions
//        throw new io.cucumber.java.PendingException();
//    }
//
//    @Then("I should see an error message {string}")
//    public void i_should_see_an_error_message(String string) {
//        // Write code here that turns the phrase above into concrete actions
//        throw new io.cucumber.java.PendingException();
//    }
//
//    @When("I click the sign up button")
//    public void i_click_the_sign_up_button() {
//        // Write code here that turns the phrase above into concrete actions
//        throw new io.cucumber.java.PendingException();
//    }
//
//    @Then("I should see an error message for the {string} field {string}")
//    public void i_should_see_an_error_message_for_the_field(String string, String string2) {
//        // Write code here that turns the phrase above into concrete actions
//        throw new io.cucumber.java.PendingException();
//    }
//
//    @Then("no account should be created")
//    public void no_account_should_be_created() {
//        // Write code here that turns the phrase above into concrete actions
//        throw new io.cucumber.java.PendingException();
//    }
//
//    private String fieldToParamName(String field) {
//        return switch (field.toLowerCase()) {
//            case "first name" -> "fname";
//            case "last name" -> "lname";
//            case "email" -> "email";
//            case "password" -> "password";
//            default -> throw new IllegalArgumentException("Unknown field: " + field);
//        };
//    }
}
