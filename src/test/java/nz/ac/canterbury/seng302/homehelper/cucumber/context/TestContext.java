// Got really stuck trying to figure out how to pass a context between Cucumber tests that are using the same step definitions in differe files
// ChatGPT Generated this to be able to pass users/renovations created in different files to other files for cucumber tests

package nz.ac.canterbury.seng302.homehelper.cucumber.context;

import io.cucumber.spring.ScenarioScope;
import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@Component
public class TestContext {
    private User user;
    private Renovation renovation;


    private MvcResult result;

    @Autowired
    public UserRepository userRepository;

    @Autowired
    public RenovationRepository renovationRepository;

    @Autowired
    public TagRepository tagRepository;



    @PostConstruct
    public void init() {
        if (userRepository == null) {
            System.out.println("UserRepository is not injected properly");
        } else {
            System.out.println("UserRepository injected successfully");
        }
    }

    /**
     * Gets the user set for a test context
     * @return a user
     */
    public User getUser() {
        return user;
    }

    /**
     * Sets a user for a test context
     * @param user the user for the test context
     */
    public void setUser(User user) {
        this.user = user;
    }

    /**
     * Gets the renovation set for a test context
     * @return a renovation
     */
    public Renovation getRenovation() {
        return renovation;
    }

    /**
     * Sets a renovation for a test context
     * @param renovation the renovation for the test context
     */
    public void setRenovation(Renovation renovation) {
        this.renovation = renovation;
    }

    public MvcResult getResult() {
        return result;
    }

    public void setResult(MvcResult result) {
        this.result = result;
    }

}
