package nz.ac.canterbury.seng302.homehelper.end2end;


import com.microsoft.playwright.Page;
import io.cucumber.java.en.Given;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;

import static nz.ac.canterbury.seng302.homehelper.end2end.PlaywrightCucumberTest.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class UpdateProfileFeature {
    @Autowired
    private UserRepository userRepository;


    @Given("I am signed in with email {string}, password {string}")
    public void SignInAsAUser(String email, String password) {
        Page tempPage = browserContext.newPage();

        // Navigate to the login page
        tempPage.navigate(baseUrl + "/login");

        // Fill in the login form
        tempPage.fill("input[name=email]", email);
        tempPage.fill("input[name=password]", password);

        // Submit the form
        tempPage.click("button[type=submit]");

        // Wait for successful login (adjust this to match your redirect or an element that appears)
        tempPage.waitForURL("**/home");

    }
}
