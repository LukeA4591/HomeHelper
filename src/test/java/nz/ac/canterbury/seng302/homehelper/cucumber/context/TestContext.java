// Got really stuck trying to figure out how to pass a context between Cucumber tests that are using the same step definitions in differe files
// ChatGPT Generated this to be able to pass users/renovations created in different files to other files for cucumber tests

package nz.ac.canterbury.seng302.homehelper.cucumber.context;

import io.cucumber.spring.ScenarioScope;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import org.springframework.stereotype.Component;

@Component
@ScenarioScope
public class TestContext {
    private User user;
    private Renovation renovation;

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
}
