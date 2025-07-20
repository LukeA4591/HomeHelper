package nz.ac.canterbury.seng302.homehelper.integration;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.Invitation;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.InvitationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

@SpringBootTest
@Transactional
@AutoConfigureMockMvc
public class InvitationIntegrationTests {

    @Autowired
    private InvitationRepository invitationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RenovationRepository renovationRepository;

    private Invitation invitation;
    private Invitation invitation2;
    private Invitation invitation3;
    private User inviter;
    private User invitee;
    private User testUser;
    private Renovation renovation;
    private Renovation renovation2;

    @BeforeEach
    public void setup() {
        invitationRepository.deleteAll();
        userRepository.deleteAll();
        renovationRepository.deleteAll();

        inviter = new User("test", "inviter", "test1@test.com", "Password123!", "Password123!");
        invitee = new User("test", "invitee", "test2@test.com", "Password123!", "Password123!");
        testUser = new User("test", "uninvolved", "test3@test.com", "Password123!", "Password123!");
        userRepository.save(inviter);
        userRepository.save(invitee);
        userRepository.save(testUser);

        renovation = new Renovation("Kitchen Remodel", "Remodel the kitchen");
        renovation.setOwner(inviter);
        renovationRepository.save(renovation);

        renovation2 = new Renovation("Bathroom Sink", "Get a new bathroom sink");
        renovation2.setOwner(testUser);
        renovationRepository.save(renovation2);

        invitation = new Invitation(invitee, renovation);
        invitationRepository.save(invitation);
    }

    @Test
    public void searchForInvitation_correctUserInput_invitationIsFound() throws Exception {
        Optional<Invitation> result = invitationRepository.findByRenovationAndUser(renovation, invitee);
        assertEquals(Optional.of(invitation), result);
    }

    @Test
    public void searchForInvitation_unrelatedUserInput_invitationIsNotFound() throws Exception {
        Optional<Invitation> result = invitationRepository.findByRenovationAndUser(renovation, testUser);
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void searchForInvitation_unrelatedRenovationInput_invitationIsNotFound() throws Exception {
        Optional<Invitation> result = invitationRepository.findByRenovationAndUser(renovation2, invitee);
        assertEquals(Optional.empty(), result);
    }

    @Test
    void searchForInvitation_userHasTwoInvitations_correctInvitationIsFound() throws Exception {
        invitation2 = new Invitation(invitee, renovation2);
        invitationRepository.save(invitation2);

        Optional<Invitation> result = invitationRepository.findByRenovationAndUser(renovation2, invitee);
        assertEquals(Optional.of(invitation2), result);
    }

    @Test
    void searchForInvitation_renovationHasTwoInvitedUsers_correctInvitationIsFound() throws Exception {
        invitation3 = new Invitation(testUser, renovation);
        invitationRepository.save(invitation3);

        Optional<Invitation> result = invitationRepository.findByRenovationAndUser(renovation, testUser);
        assertEquals(Optional.of(invitation3), result);
    }

    @Test
    void searchInvitesByReno_NoResults() {
        Renovation newReno = new Renovation("Name", "Desc");
        newReno.setOwner(inviter);
        renovationRepository.save(newReno);
        assertTrue(invitationRepository.findByRenovation(newReno).isEmpty());
    }

    @Test
    void searchInvitesByReno_OneRegisteredResult() {
        assertEquals(invitee, invitationRepository.findByRenovation(renovation).getFirst().getUser());
    }

    @Test
    void searchInvitesByReno_TwoRegisteredResults() {
        invitation2 = new Invitation(testUser, renovation);
        invitationRepository.save(invitation2);

        List<Invitation> result = invitationRepository.findByRenovation(renovation);
        assertEquals(2, result.size());
        assertTrue(result.contains(invitation) && result.contains(invitation2));
    }

}
