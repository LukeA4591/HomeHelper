package nz.ac.canterbury.seng302.homehelper.unit.service.renovation;

import nz.ac.canterbury.seng302.homehelper.entity.renovation.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.renovation.RenovationMember;
import nz.ac.canterbury.seng302.homehelper.entity.user.User;
import nz.ac.canterbury.seng302.homehelper.service.renovation.RenovationMemberService;
import nz.ac.canterbury.seng302.homehelper.service.renovation.RenovationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MembershipServiceTests {

    @Mock
    RenovationService renovationService;

    @InjectMocks
    RenovationMemberService renovationMemberService;

    @Mock
    Renovation renovation;

    private User userWithId(long id) {
        User u = mock(User.class);
        when(u.getId()).thenReturn(id);
        return u;
    }

    private RenovationMember rmWithUser(User u) {
        RenovationMember rm = mock(RenovationMember.class);
        when(rm.getUser()).thenReturn(u);
        return rm;
    }

    @Test
    void checkMembership_userIsMember_returnsTrue() throws NoResourceFoundException {
        User current = userWithId(1L);

        RenovationMember m1 = rmWithUser(userWithId(2L));
        RenovationMember m2 = rmWithUser(userWithId(1L));

        when(renovationService.getRenovationMembers(renovation))
                .thenReturn(List.of(m1, m2));

        boolean result = renovationMemberService.checkMembership(current, renovation);

        assertTrue(result);
        verify(renovationService, times(1)).getRenovationMembers(renovation);
    }

    @Test
    void checkMembership_userNotMember_throwsNoResourceFoundExc() {
        User current = userWithId(99L);
        RenovationMember m1 = rmWithUser(userWithId(1L));
        RenovationMember m2 = rmWithUser(userWithId(2L));

        when(renovationService.getRenovationMembers(renovation))
                .thenReturn(List.of(m1, m2));

        assertThrows(NoResourceFoundException.class,
                () -> renovationMemberService.checkMembership(current, renovation));

        verify(renovationService, times(1)).getRenovationMembers(renovation);
    }
}
