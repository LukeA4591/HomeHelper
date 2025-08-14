package nz.ac.canterbury.seng302.homehelper.integration.controller.auth;


import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.Invitation;
import nz.ac.canterbury.seng302.homehelper.entity.InvitationStatus;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.InvitationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;


import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class InvitationIntegrationTests {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private RenovationRepository renovationRepository;
    @Autowired
    private InvitationService invitationService;

    private User testRenovationOwner;
    private String testRenovationOwnerPassword;
    private User testInvitationReceiver;
    private String testInvitationReceiverPassword;
    private User testExpiredInvitationReceiver;
    private String testExpiredInvitationReceiverPassword;
    private Renovation renovation;
    private Invitation invitation;
    private Invitation unexpiredPendingInvitation;
    private Invitation expiredInvitation;
    private Invitation acceptedInvitation;
    private Invitation declinedInvitation;

    @BeforeEach
    public void setup() {
        testRenovationOwnerPassword = "Secure_Pass2";
        String encryptedPassword = passwordEncoder.encode(testRenovationOwnerPassword);
        testRenovationOwner = new User("Jane", "Smith", "jane.smith@example.com", encryptedPassword, encryptedPassword);
        testRenovationOwner.setActivated(true);
        userRepository.save(testRenovationOwner);

        testInvitationReceiverPassword = "Secure_Pass2";
        encryptedPassword = passwordEncoder.encode(testInvitationReceiverPassword);
        testInvitationReceiver = new User("James", "Li", "james.li@example.com", encryptedPassword, encryptedPassword);
        testInvitationReceiver.setActivated(true);
        userRepository.save(testInvitationReceiver);

        testExpiredInvitationReceiverPassword = "Secure_Pass2";
        encryptedPassword = passwordEncoder.encode(testExpiredInvitationReceiverPassword);
        testExpiredInvitationReceiver = new User("Corey", "Hines", "corey.h@example.com", encryptedPassword, encryptedPassword);
        testExpiredInvitationReceiver.setActivated(true);
        userRepository.save(testExpiredInvitationReceiver);

        renovation = new Renovation("Test Reno", "Test Description");
        renovation.setOwner(testRenovationOwner);
        renovationRepository.save(renovation);

        invitation = invitationService.createInvite(testInvitationReceiver.getEmail(), renovation);
        invitationService.sendInvitationEmail(invitation);

        unexpiredPendingInvitation = invitationService.createInvite(testInvitationReceiver.getEmail(), renovation);

        expiredInvitation = invitationService.createInvite(testExpiredInvitationReceiver.getEmail(), renovation);
        expiredInvitation.setExpiryDate(LocalDateTime.now().minusMinutes(10));
        expiredInvitation.setInvitationStatus(InvitationStatus.EXPIRED);

        acceptedInvitation = invitationService.createInvite(testInvitationReceiver.getEmail(), renovation);
        acceptedInvitation.setInvitationStatus(InvitationStatus.ACCEPTED);

        declinedInvitation = invitationService.createInvite(testInvitationReceiver.getEmail(), renovation);
        declinedInvitation.setInvitationStatus(InvitationStatus.DECLINED);
    }

    @Test
    public void testInvitationAccepting_WhenAnonymousUserAccesses_OpensLoginPage() throws Exception {
        mockMvc.perform(get("/invitation").param("token", String.valueOf(invitation.getId())))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/login?from=invitation"));
    }

    @Test
    public void testInvitationAccepting_WhenAnonymousUserAccessesInvalidToken_OpensNotFoundPage() throws Exception {
        mockMvc.perform(get("/invitation").param("token", invitation.getId() + "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/notFoundPage"));
    }

    @Test
    public void testInvitationAccepting_WhenRecipientLoginsIn_InvitationIsResolvedAndUserIsMember() throws Exception {
        MockHttpSession session = (MockHttpSession) mockMvc.perform(get("/invitation").param("token", String.valueOf(invitation.getId())))
                .andReturn()
                .getRequest()
                .getSession();
        mockMvc.perform(post("/do_login")
                        .param("email", testInvitationReceiver.getEmail())
                        .param("password", testInvitationReceiverPassword)
                        .with(csrf())
                        .session(session))
                .andExpect(status().is3xxRedirection());
        //TODO: Check if view name is the expected renovation once user permissions are done
        assertNull(session.getAttribute("invitation"));
        assertSame(InvitationStatus.ACCEPTED, invitation.getInvitationStatus());
        assertTrue(renovation.isMember(testInvitationReceiver));
    }

    @Test
    public void testInvitationAccepting_WhenNonRecipientLoginsIn_InvitationIsNotResolvedAndRecipientUserIsNotMember() throws Exception {
        MockHttpSession session = (MockHttpSession) mockMvc.perform(get("/invitation").param("token", String.valueOf(invitation.getId())))
                .andReturn()
                .getRequest()
                .getSession();
        mockMvc.perform(post("/do_login")
                        .param("email", testRenovationOwner.getEmail())
                        .param("password", testRenovationOwnerPassword)
                        .with(csrf())
                        .session(session))
                .andExpect(status().is3xxRedirection());
        assertNull(session.getAttribute("invitation"));
        assertSame(InvitationStatus.PENDING, invitation.getInvitationStatus());
        assertFalse(renovation.isMember(testInvitationReceiver));
    }

    @Test
    public void testInvitationAccepting_WhenRecipientIsAlreadyLoggedIn_InvitationIsResolvedAndRecipientUserIsMember() throws Exception {
        MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/do_login")
                        .param("email", testInvitationReceiver.getEmail())
                        .param("password", testInvitationReceiverPassword)
                        .with(csrf()))
                .andReturn()
                .getRequest()
                .getSession();

        mockMvc.perform(get("/invitation").param("token", String.valueOf(invitation.getId())).session(session));
        assertNull(session.getAttribute("invitation"));
        assertSame(InvitationStatus.ACCEPTED, invitation.getInvitationStatus());
        assertTrue(renovation.isMember(testInvitationReceiver));
    }

    @Test
    public void testInvitationAccepting_WhenNonRecipientIsAlreadyLoggedIn_InvitationIsNotResolvedAndRecipientUserIsNotMember() throws Exception {
        String encryptedPassword = passwordEncoder.encode("Secure_pass123");
        User tempUser = new User("NONAME", "NOPE", "No.Nope@example.com", encryptedPassword, encryptedPassword);
        tempUser.setActivated(true);
        userRepository.save(tempUser);

        MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/do_login")
                        .param("email", tempUser.getEmail())
                        .param("password", "Secure_pass123")
                        .with(csrf()))
                .andReturn()
                .getRequest()
                .getSession();

        mockMvc.perform(get("/invitation").param("token", String.valueOf(invitation.getId())).session(session));
        assertNull(session.getAttribute("invitation"));
        assertSame(InvitationStatus.PENDING, invitation.getInvitationStatus());
        assertFalse(renovation.isMember(testInvitationReceiver));
        assertFalse(renovation.isMember(tempUser));
    }

    @Test
    public void testInvitationAccepting_WhenRecipientLogsInNormally_InvitationIsNotResolvedAndRecipientUserIsNotMember() throws Exception {
        mockMvc.perform(post("/do_login")
                        .param("email", testRenovationOwner.getEmail())
                        .param("password", testRenovationOwnerPassword)
                        .with(csrf()));
        assertSame(InvitationStatus.PENDING, invitation.getInvitationStatus());
        assertFalse(renovation.isMember(testInvitationReceiver));
    }

    @Test
    void invitePending_userAccepts_inviteAcceptedAndUserDirectedToAcceptedPage() throws Exception {
        MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/do_login")
                        .param("email", testInvitationReceiver.getEmail())
                        .param("password", testInvitationReceiverPassword)
                        .with(csrf()))
                .andReturn()
                .getRequest()
                .getSession();

        MvcResult mvcResult = mockMvc.perform(get("/invitation")
                        .param("token", String.valueOf(unexpiredPendingInvitation.getId()))
                        .session(session))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        
        String redirected = mvcResult.getResponse().getRedirectedUrl();
        assertNotEquals("pages/expiredInvalidInvitationPage", redirected);
        assertNotEquals("pages/notFoundPage", redirected);

        assertEquals(InvitationStatus.ACCEPTED, unexpiredPendingInvitation.getInvitationStatus());
    }

    @Test
    void inviteExpired_userAccepts_inviteExpiredAndUserRedirectedToExpiredPage() throws Exception {
        MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/do_login")
                        .param("email", testExpiredInvitationReceiver.getEmail())
                        .param("password", testExpiredInvitationReceiverPassword)
                        .with(csrf()))
                .andReturn()
                .getRequest()
                .getSession();

        mockMvc.perform(get("/invitation")
                        .param("token", expiredInvitation.getId().toString())
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/expiredInvalidInvitationPage"))
                .andExpect(model().attribute("isInviteExpired", true));

        assertEquals(InvitationStatus.EXPIRED, expiredInvitation.getInvitationStatus());
    }

    @Test
    void invitePending_userDeclines_inviteDeclinedAndUserRedirectedToDeclinedPage() throws Exception {
        MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/do_login")
                        .param("email", testInvitationReceiver.getEmail())
                        .param("password", testInvitationReceiverPassword)
                        .with(csrf()))
                .andReturn()
                .getRequest()
                .getSession();

        mockMvc.perform(get("/decline-invitation")
                        .param("token", String.valueOf(unexpiredPendingInvitation.getId()))
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/declinedInvitationPage"));

        assertEquals(InvitationStatus.DECLINED, unexpiredPendingInvitation.getInvitationStatus());
    }

    @Test
    void inviteExpired_userDeclines_inviteExpiredAndUserRedirectedToExpiredPage() throws Exception {
        MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/do_login")
                        .param("email", testExpiredInvitationReceiver.getEmail())
                        .param("password", testExpiredInvitationReceiverPassword)
                        .with(csrf()))
                .andReturn()
                .getRequest()
                .getSession();

        mockMvc.perform(get("/decline-invitation")
                        .param("token", expiredInvitation.getId().toString())
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/expiredInvalidInvitationPage"))
                .andExpect(model().attribute("isInviteExpired", true));

        assertEquals(InvitationStatus.EXPIRED, expiredInvitation.getInvitationStatus());
    }

    @Test
    void inviteAccepted_userAccepts_inviteInvalidAndUserRedirectedToInvalidPage() throws Exception {
        MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/do_login")
                        .param("email", testInvitationReceiver.getEmail())
                        .param("password", testInvitationReceiverPassword)
                        .with(csrf()))
                .andReturn()
                .getRequest()
                .getSession();

        mockMvc.perform(get("/invitation")
                        .param("token", String.valueOf(acceptedInvitation.getId()))
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/expiredInvalidInvitationPage"))
                .andExpect(model().attribute("isInviteExpired", false));
    }

    @Test
    void inviteAccepted_userDeclines_inviteInvalidAndUserRedirectedToInvalidPage() throws Exception {
        MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/do_login")
                        .param("email", testInvitationReceiver.getEmail())
                        .param("password", testInvitationReceiverPassword)
                        .with(csrf()))
                .andReturn()
                .getRequest()
                .getSession();

        mockMvc.perform(get("/decline-invitation")
                        .param("token", String.valueOf(acceptedInvitation.getId()))
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/expiredInvalidInvitationPage"))
                .andExpect(model().attribute("isInviteExpired", false));
    }

    @Test
    void inviteDeclined_userAccepts_inviteInvalidAndUserRedirectedToInvalidPage() throws Exception {
        MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/do_login")
                        .param("email", testInvitationReceiver.getEmail())
                        .param("password", testInvitationReceiverPassword)
                        .with(csrf()))
                .andReturn()
                .getRequest()
                .getSession();

        mockMvc.perform(get("/invitation")
                        .param("token", String.valueOf(declinedInvitation.getId()))
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/expiredInvalidInvitationPage"))
                .andExpect(model().attribute("isInviteExpired", false));
    }

    @Test
    void inviteDeclined_userDeclines_inviteInvalidAndUserRedirectedToInvalidPage() throws Exception {
        MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/do_login")
                        .param("email", testInvitationReceiver.getEmail())
                        .param("password", testInvitationReceiverPassword)
                        .with(csrf()))
                .andReturn()
                .getRequest()
                .getSession();

        mockMvc.perform(get("/decline-invitation")
                        .param("token", String.valueOf(declinedInvitation.getId()))
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/expiredInvalidInvitationPage"))
                .andExpect(model().attribute("isInviteExpired", false));
    }

}