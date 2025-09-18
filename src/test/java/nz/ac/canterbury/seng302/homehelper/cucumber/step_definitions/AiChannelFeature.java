package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.cucumber.context.TestContext;
import nz.ac.canterbury.seng302.homehelper.entity.chat.ChatChannel;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.user.User;
import nz.ac.canterbury.seng302.homehelper.repository.user.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.renovation.RenoAiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;

import java.io.UnsupportedEncodingException;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Transactional
@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class AiChannelFeature {

    private final TestContext testContext;
    private final Renovation renovation;
    private final User user;
    private MockHttpSession authenticationSession;

    @Autowired
    private RenoAiService renoAiService;

    public AiChannelFeature(TestContext testContext) {
        this.testContext = testContext;
        renovation = testContext.getRenovation();
        user = testContext.getUser();
    }

    @Then("I can see a chat channel named brickAI")
    public void iCanSeeAChatChannelNamedBrickAI() throws UnsupportedEncodingException {
        String content = testContext.getResult().getResponse().getContentAsString();
        Pattern pattern = Pattern.compile(".*brickAI.*", Pattern.CASE_INSENSITIVE);
        System.out.println(content);
        assertTrue(pattern.matcher(content).find());
    }

    @Then("A chat named brickAI is created where {string} and brickAI are the only members")
    public void aChatNamedBrickAIIsCreatedWhereAndBrickAIAreTheOnlyMembers(String email) {
        ChatChannel channel = renoAiService.getAiChannel(renovation, user).orElseThrow(() -> new RuntimeException("No channel found"));
        assertTrue(channel.getMembers().contains(user));
        assertTrue(channel.getMembers().contains(renoAiService.getAiUser()));
        assertEquals(2, channel.getMembers().size());
    }

    @And("An account for BrickAI exists")
    public void anAccountForBrickAIExists() {
        renoAiService.createAiUser();
    }
}
