package nz.ac.canterbury.seng302.homehelper.integration.controller.renovation;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.RenovationMember;
import nz.ac.canterbury.seng302.homehelper.entity.user.User;
import nz.ac.canterbury.seng302.homehelper.model.renovation.RenovationMemberRole;
import nz.ac.canterbury.seng302.homehelper.service.renovation.InvitationService;
import nz.ac.canterbury.seng302.homehelper.service.renovation.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class RemoveMemberAndInvitationsTest {
    private @Autowired MockMvc mockMvc;
    private @Autowired UserService userService;
    private @Autowired RenovationService renovationService;
    private @Autowired InvitationService invitationService;

    private User renovationOwner;
    private User member;
    private Renovation renovation;

    @BeforeEach
    public void setup() {
        renovationOwner = new User("Jerry", "Joe", "joe@gmail.com", "Abc123!!", "Abc123!!");
        renovationOwner = userService.addUser(renovationOwner);

        member = new User("Bob", "Jones", "bob@gmail.com", "Abc123!!", "Abc123!!");
        member = userService.addUser(member);

        renovation = new Renovation("Kitchen Remodel", "Remodel the kitchen");
        renovation = renovationService.saveRenovation(renovation, renovationOwner);
    }

    @Test
    public void addMember_removeMember_memberIsRemoved() throws Exception {
        renovation.addMember(member, RenovationMemberRole.MEMBER);
        renovationService.saveRenovation(renovation, renovationOwner);
        RenovationMember renovationMember = renovation.getMembers().fin
        mockMvc.perform(post("/renovation/" + renovation.getId() + "/removeMember"));
    }
}
