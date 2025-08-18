package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.en.Given;
import nz.ac.canterbury.seng302.homehelper.cucumber.context.TestContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;


@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class CreateSubchannelsFeature {

    @Autowired
    private MockMvc mockMvc;

    private final TestContext testContext;

    @Autowired
    public CreateSubchannelsFeature(TestContext testContext) { this.testContext = testContext; }

    @Given("And Their are multiple members")

    @Given()

}
