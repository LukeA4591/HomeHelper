package nz.ac.canterbury.seng302.homehelper.integration.controller.rest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.model.PublicUserDetails;
import nz.ac.canterbury.seng302.homehelper.model.PublicUserDetailsInvitation;
import nz.ac.canterbury.seng302.homehelper.model.RenovationMemberRole;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class InvitationAutoCompleteIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RenovationRepository renovationRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private ObjectMapper objectMapper;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("Corey", "Hines", "corey@gmail.com", "password", "password");
        userRepo.save(user);
    }

    @Test
    void matchingKnownUsers_emptyQueryUserApartOfRenovation_returnsUserWithIsMemberTrue() throws Exception {
        User userA = makeUser("Brendan", "Jerry", "brendanj@gmail.com");
        Renovation renoA = makeRenovation("Office", user);
        renoA.addMember(userA, RenovationMemberRole.MEMBER);

        MvcResult result = mockMvc.perform(get("/invitation/user-matching")
                        .param("renovationId", String.valueOf(renoA.getId()))
                        .with(user(String.valueOf(user.getId()))
                                .password(user.getPassword()).roles("USER")))
                .andExpect(status().isOk())
                .andReturn();
        List<PublicUserDetailsInvitation> members = extractMembersFromResult(result);

        PublicUserDetailsInvitation expectedMember = new PublicUserDetailsInvitation(userA, true, false);
        assertEquals(1, members.size());
        assertTrue(members.contains(expectedMember));
    }

    @Test
    void matchingKnownUsers_emptyQueryUserNotApartOfRenovation_returnsUserWithIsMemberFalse() throws Exception {
        User userA = makeUser("Brendan", "Jerry", "brendanj@gmail.com");
        Renovation renoA = makeRenovation("Office", user);
        renoA.addMember(userA, RenovationMemberRole.MEMBER);

        MvcResult result = mockMvc.perform(get("/invitation/user-matching")
                        .param("renovationId", String.valueOf(renoA.getId()))
                        .with(user(String.valueOf(user.getId()))
                                .password(user.getPassword()).roles("USER")))
                .andExpect(status().isOk())
                .andReturn();
        List<PublicUserDetailsInvitation> members = extractMembersFromResult(result);

        PublicUserDetailsInvitation expectedMember = new PublicUserDetailsInvitation(userA, false, false);
        assertEquals(1, members.size());
        assertTrue(members.contains(expectedMember));
    }

//
//    @Test
//    void matchingKnownUsers_emptyQuery_returnsAllCollaboratedUsers() throws Exception {
//        User userA = makeUser("Brendan", "Jerry", "brendanj@gmail.com");
//        User userB = makeUser("Angel", "Cheeto", "angelcheeto@gmail.com");
//        User userC = makeUser("Bailey", "Bales", "bailey@gmail.com");
//        User userD = makeUser("Greg", "Smith", "smithy@gmail.com");
//        Renovation renoA = makeRenovation("Office", user);
//        Renovation renoB = makeRenovation("House", user);
//        renoA.addMember(userA, RenovationMemberRole.MEMBER);
//        renoA.addMember(userB, RenovationMemberRole.MEMBER);
//        renoB.addMember(userC, RenovationMemberRole.MEMBER);
//        renoB.addMember(userA, RenovationMemberRole.MEMBER);
//
//        String response = mockMvc.perform(get("/invitation/user-matching")
//                        .param("renovationId", String.valueOf(renoA.getId()))
//                        .with(user(String.valueOf(user.getId()))
//                                .password(user.getPassword()).roles("USER")))
//                .andExpect(status().isOk())
//                .andReturn()
//                .getResponse()
//                .getContentAsString();
//
//        // userA, userB are members of the users office renovation
//        // userC is a member of the users house renovation
//        // userD is not apart of the users renovations
//        List<PublicUserDetailsInvitation> expectedUsers = List.of(
//                new PublicUserDetailsInvitation(userA, true, false),
//                new PublicUserDetailsInvitation(userB, true, false),
//                new PublicUserDetailsInvitation(userC, true, false),
//        )
//
//        List<PublicUserDetails> expectedUsers = Stream.of(userA, userB, userC)
//                .map(PublicUserDetails::new)
//                .toList();
//
//        List<PublicUserDetails> users = Arrays.asList(objectMapper.readValue(response, PublicUserDetails[].class));
//        assertEquals(3, users.size());
//        assertTrue(users.containsAll(expectedUsers));
//    }
//
//    @Test
//    void matchingKnownUsers_queryByEmail_returnsMatchingUsers() throws Exception {
//        User userA = makeUser("Brendan", "Jerry", "brendanj@gmail.com");
//        User userB = makeUser("Angel", "Cheeto", "angelcheeto@gmail.com");
//        Renovation renovation = makeRenovation("Office", user);
//        renovation.addMember(userA, RenovationMemberRole.MEMBER);
//        renovation.addMember(userB, RenovationMemberRole.MEMBER);
//
//        String response = mockMvc.perform(get("/invitation/user-matching")
//                        .param("search", "brendanJ@GMAIL")
//                        .with(user(String.valueOf(user.getId()))
//                                .password(user.getPassword()).roles("USER")))
//                .andExpect(status().isOk())
//                .andReturn()
//                .getResponse()
//                .getContentAsString();
//
//        System.out.println(response);
//
//        List<PublicUserDetails> users = Arrays.asList(objectMapper.readValue(response, PublicUserDetails[].class));
//        assertEquals(1, users.size());
//        assertEquals(new PublicUserDetails(userA), users.getFirst());
//    }
//
//    @Test
//    void matchingKnownUsers_queryByName_returnsMatchingUsers() throws Exception {
//        User userA = makeUser("Angel", "Cheeto", "angel@gmail.com");
//        makeRenovation("Kitchen", user).addMember(userA, RenovationMemberRole.MEMBER);
//
//        String response = mockMvc.perform(get("/invitation/user-matching")
//                        .param("search", "angEL cheeTO")
//                        .with(user(String.valueOf(user.getId())).password(user.getPassword()).roles("USER")))
//                .andExpect(status().isOk())
//                .andReturn()
//                .getResponse()
//                .getContentAsString();
//
//        System.out.println(response);
//
//
//        List<PublicUserDetails> users = Arrays.asList(objectMapper.readValue(response, PublicUserDetails[].class));
//        assertEquals(1, users.size());
//        assertEquals(new PublicUserDetails(userA), users.getFirst());
//    }
//
//    @Test
//    void matchingKnownUsers_queryNoMatch_returnsEmptyList() throws Exception {
//        User userA = makeUser("Angel", "Cheeto", "angel@gmail.com");
//        makeRenovation("Kitchen", user).addMember(userA, RenovationMemberRole.MEMBER);
//
//        String response = mockMvc.perform(get("/invitation/user-matching")
//                        .param("search", "unknown-user")
//                        .with(user(String.valueOf(user.getId())).password(user.getPassword()).roles("USER")))
//                .andExpect(status().isOk())
//                .andReturn()
//                .getResponse()
//                .getContentAsString();
//
//        List<PublicUserDetails> users = Arrays.asList(objectMapper.readValue(response, PublicUserDetails[].class));
//        assertEquals(0, users.size());
//    }
//
//    @Test
//    void matchingKnownUsers_renovationWithNoOtherMembers_returnsEmptyList() throws Exception {
//        makeRenovation("SoloProject", user);
//
//        String response = mockMvc.perform(get("/invitation/user-matching")
//                        .with(user(String.valueOf(user.getId())).password(user.getPassword()).roles("USER")))
//                .andExpect(status().isOk())
//                .andReturn()
//                .getResponse()
//                .getContentAsString();
//
//        List<PublicUserDetails> users = Arrays.asList(objectMapper.readValue(response, PublicUserDetails[].class));
//        assertEquals(0, users.size());
//    }
//
//    @Test
//    void matchingKnownUsers_userDoesntOwnRenovation_returnsMembersOnCommonRenovations() throws Exception {
//        User userA = makeUser("Brendan", "Jerry", "brendanj@gmail.com");
//        User userB = makeUser("Angel", "Cheeto", "angelcheeto@gmail.com");
//        User userC = makeUser("Bailey", "Bales", "bailey@gmail.com");
//        User userD = makeUser("Greg", "Smith", "smithy@gmail.com");
//        Renovation renoA = makeRenovation("University Upgrade", user);
//        Renovation renoB = makeRenovation("Man Cave", user);
//        renoA.addMember(userA, RenovationMemberRole.MEMBER);
//        renoA.addMember(userB, RenovationMemberRole.MEMBER);
//        renoB.addMember(userC, RenovationMemberRole.MEMBER);
//        renoB.addMember(userA, RenovationMemberRole.MEMBER);
//
//        String response = mockMvc.perform(get("/invitation/user-matching")
//                        .with(user(String.valueOf(userA.getId())).password(userA.getPassword()).roles("USER")))
//                .andExpect(status().isOk())
//                .andReturn()
//                .getResponse()
//                .getContentAsString();
//
//        List<PublicUserDetails> expectedUsers = Stream.of(user, userB, userC)
//                .map(PublicUserDetails::new)
//                .toList();
//
//        List<PublicUserDetails> users = Arrays.asList(objectMapper.readValue(response, PublicUserDetails[].class));
//        assertEquals(3, users.size());
//        assertTrue(users.containsAll(expectedUsers));
//    }
//
//    @Test
//    void matchingKnownUsers_userDoesntOwnRenovationAndHasEmailSearch_returnsMembersOnCommonRenovations() throws Exception {
//        User userA = makeUser("Brendan", "Jerry", "brendanj@gmail.com");
//        User userB = makeUser("Angel", "Cheeto", "angelcheeto@gmail.com");
//        User userC = makeUser("Bailey", "Bales", "bailey@gmail.com");
//        User userD = makeUser("Greg", "Smith", "smithy@gmail.com");
//        Renovation renoA = makeRenovation("Golf course", user);
//        Renovation renoB = makeRenovation("Suspicious Warehouse", user);
//        renoA.addMember(userA, RenovationMemberRole.MEMBER);
//        renoA.addMember(userB, RenovationMemberRole.MEMBER);
//        renoB.addMember(userC, RenovationMemberRole.MEMBER);
//        renoB.addMember(userA, RenovationMemberRole.MEMBER);
//
//        String response = mockMvc.perform(get("/invitation/user-matching")
//                        .with(user(String.valueOf(userA.getId())).password(userA.getPassword()).roles("USER"))
//                        .param("search", "corey@gmail.com"))
//                .andExpect(status().isOk())
//                .andReturn()
//                .getResponse()
//                .getContentAsString();
//
//        List<PublicUserDetails> expectedUsers = Stream.of(user)
//                .map(PublicUserDetails::new)
//                .toList();
//
//        List<PublicUserDetails> users = Arrays.asList(objectMapper.readValue(response, PublicUserDetails[].class));
//        assertEquals(1, users.size());
//        assertTrue(users.containsAll(expectedUsers));
//    }
//
//    @Test
//    void matchingKnownUsers_userDoesntOwnRenovationAndHasNameSearch_returnsMembersOnCommonRenovations() throws Exception {
//        User userA = makeUser("Brendan", "Jerry", "brendanj@gmail.com");
//        User userB = makeUser("Angel", "Cheeto", "angelcheeto@gmail.com");
//        User userC = makeUser("Bailey", "Bales", "bailey@gmail.com");
//        User userD = makeUser("Greg", "Smith", "smithy@gmail.com");
//        Renovation renoA = makeRenovation("Witches hut", user);
//        Renovation renoB = makeRenovation("Minecraft dirt hut", user);
//        renoA.addMember(userA, RenovationMemberRole.MEMBER);
//        renoA.addMember(userB, RenovationMemberRole.MEMBER);
//        renoB.addMember(userC, RenovationMemberRole.MEMBER);
//        renoB.addMember(userA, RenovationMemberRole.MEMBER);
//
//        String response = mockMvc.perform(get("/invitation/user-matching")
//                        .with(user(String.valueOf(userA.getId())).password(userA.getPassword()).roles("USER"))
//                        .param("search", "coRey Hi"))
//                .andExpect(status().isOk())
//                .andReturn()
//                .getResponse()
//                .getContentAsString();
//
//        List<PublicUserDetails> expectedUsers = Stream.of(user)
//                .map(PublicUserDetails::new)
//                .toList();
//
//        List<PublicUserDetails> users = Arrays.asList(objectMapper.readValue(response, PublicUserDetails[].class));
//        assertEquals(1, users.size());
//        assertTrue(users.containsAll(expectedUsers));
//    }

    Renovation makeRenovation(String name, User user) {
        Renovation reno = new Renovation(name, "");
        reno.setOwner(user);
        renovationRepo.save(reno);
        return reno;
    }

    User makeUser(String fName, String lName, String email) {
        User user = new User(fName, lName, email, "password", "password");
        userRepo.save(user);
        return user;
    }

    List<PublicUserDetailsInvitation> extractMembersFromResult(MvcResult result) throws Exception {
        String content = result.getResponse().getContentAsString();
        JsonNode arrayNode = objectMapper.readTree(content);
        List<PublicUserDetailsInvitation> list = new ArrayList<>();
        for (JsonNode node : arrayNode) {
            long id = node.get("id").asLong();
            String firstName = node.get("firstName").asText();
            String lastName = node.get("lastName").asText();
            String email = node.get("email").asText();
            boolean isMember = node.get("member").asBoolean();     // or "isMember" depending on JSON
            boolean isInvited = node.get("invited").asBoolean();   // or "isInvited"
            list.add(new PublicUserDetailsInvitation(id, firstName, lastName, email, isMember, isInvited));
        }
        return list;
    }
}