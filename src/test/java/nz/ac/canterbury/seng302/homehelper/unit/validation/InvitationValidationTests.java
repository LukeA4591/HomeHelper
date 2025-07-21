package nz.ac.canterbury.seng302.homehelper.unit.validation;

import nz.ac.canterbury.seng302.homehelper.entity.Invitation;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.validation.InviteValidation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;


/**
 * Unit tests for invitation user validation
 */
public class InvitationValidationTests {

    ArrayList<User> users;
    ArrayList<String> userEmails;
    ArrayList<Invitation> invitations;
    User testUserOne, testUserTwo, testUserThree;
    Renovation renovation;

    @BeforeEach
    public void setUp() {
        users = new ArrayList<>();
        userEmails = new ArrayList<>();
        invitations = new ArrayList<>();
        renovation = new Renovation("name", "desc");

        testUserOne = new User("Alice", "test", "test1@test.com", "Password123!", "Password123!");
        testUserOne.setId(1L);
        testUserTwo = new User("Bob", "test", "test2@test.com", "Password123!", "Password123!");
        testUserTwo.setId(2L);
        testUserThree = new User("Eve", "test", "test3@test.com", "Password123!", "Password123!");
        testUserThree.setId(3L);

        userEmails.add(testUserOne.getEmail());
        userEmails.add(testUserTwo.getEmail());
        userEmails.add(testUserThree.getEmail());
        users.add(testUserOne);
        users.add(testUserTwo);
        users.add(testUserThree);
        invitations.add(new Invitation(testUserOne.getEmail(), renovation));
        invitations.add(new Invitation(testUserTwo.getEmail(), renovation));
        invitations.add(new Invitation(testUserThree.getEmail(), renovation));
    }

    @Test
    public void checkDuplicate_userNotInUserList_returnEmptyString() {
        User newUser = new User("New", "User", "new@test.com", "Password123!", "Password123!");
        newUser.setId(4L);
        String result = InviteValidation.checkDuplicates(userEmails, newUser.getEmail());
        assertEquals("", result);
    }

    @Test
    public void checkDuplicate_userInUserList_returnErrorString() {
        String result = InviteValidation.checkDuplicates(userEmails, testUserOne.getEmail());
        assertEquals(testUserOne.getEmail() + InviteValidation.DUPLICATE_INVITE_ERROR, result);
    }

    @Test
    public void checkSelf_userIsNotSelf_returnEmptyString() {
        User newUser = new User("New", "User", "new@test.com", "Password123!", "Password123!");
        newUser.setId(4L);
        String result = InviteValidation.checkSelf(userEmails, newUser);
        assertEquals("", result);
    }

    @Test
    public void checkSelf_userIsSelf_returnErrorString() {
        String result = InviteValidation.checkSelf(userEmails, testUserOne);
        assertEquals(InviteValidation.SELF_INVITE_ERROR, result);
    }

    @Test
    public void checkUserList_listNonEmpty_returnEmptyString() {
        String result = InviteValidation.checkUsers(userEmails);
        assertEquals("", result);
    }

    @Test
    public void checkUserList_listEmpty_returnErrorString() {
        String result = InviteValidation.checkUsers(new ArrayList<>());
        assertEquals(InviteValidation.USER_LIST_EMPTY_ERROR, result);
    }

    @Test
    public void checkMembership_userNotMember_returnEmptyString() {
        User newUser = new User("New", "User", "new@test.com", "Password123!", "Password123!");
        newUser.setId(4L);
        String result = InviteValidation.checkMembership(users, newUser);
        assertEquals("", result);
    }

    @Test
    public void checkMembership_userInUserList_returnErrorString() {
        String result = InviteValidation.checkMembership(users, testUserOne);
        assertEquals(testUserOne.getFname() + " " + testUserOne.getLname() + InviteValidation.ALREADY_MEMBER_ERROR, result);
    }

    @Test
    public void checkEmailInvited_emailNotAMemberOrInvited_returnEmptyString() {
        User newUser = new User("New", "User", "new@test.com", "Password123!", "Password123!");
        newUser.setId(4L);
        String result = InviteValidation.checkEmail(invitations, newUser.getEmail());
        assertEquals("", result);
    }

    @Test
    public void checkEmailInvited_emailInUserList_returnErrorString() {
        String result = InviteValidation.checkEmail(invitations, testUserOne.getEmail());
        assertEquals(InviteValidation.EMAIL_ALREADY_INVITED_FIRST_HALF_ERROR + testUserOne.getEmail()
                + InviteValidation.EMAIL_ALREADY_INVITED_SECOND_HALF_ERROR, result);
    }

}
