package nz.ac.canterbury.seng302.homehelper.end2end.step_definitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;

public class LoginFeature {

    @Given("a user exists with first name {string}, last name {string}, email {string}, password {string}, retype password {string}")
    public void a_user_exists_with_first_name_last_name_email_password_retype_password(String firstName, String lastName, String password, String confirmPassword, String string5) {

    }

    @When("I enter {string} as the {string} on the login form")
    public void i_enter_as_the_on_the_login_form(String string, String string2) {

    }

    @When("I click the Sign In button on the login form")
    public void i_click_the_sign_in_button_on_the_login_form() {

    }

    @When("I am logged in")
    public void i_am_logged_in() {

    }
}
