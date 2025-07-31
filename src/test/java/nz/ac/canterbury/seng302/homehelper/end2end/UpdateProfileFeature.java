package nz.ac.canterbury.seng302.homehelper.end2end;


import io.cucumber.java.en.Given;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class UpdateProfileFeature {
    @Autowired
    private UserRepository userRepository;

    private MockHttpSession authenticationSession;

    @Given("I am signed in with email {string}, password {string}")
    public void SignInAsAUser(String firstName, String lastName, String email, String password, String retypePassword) {
        // create auth session

    }
}
