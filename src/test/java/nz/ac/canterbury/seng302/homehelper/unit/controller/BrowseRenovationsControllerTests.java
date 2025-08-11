package nz.ac.canterbury.seng302.homehelper.unit.controller;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.controller.renovation.BrowseRenovationsController;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.model.Pagination;
import nz.ac.canterbury.seng302.homehelper.service.CalendarService;
import nz.ac.canterbury.seng302.homehelper.service.MemberService;
import nz.ac.canterbury.seng302.homehelper.service.PaginationService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.ui.Model;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BrowseRenovationsControllerTests {
    @Mock
    private RenovationService renovationService;

    @Mock
    private PaginationService paginationService;

    @Mock
    private MemberService memberService;

    @Mock
    private CalendarService calendarService;

    @InjectMocks
    private BrowseRenovationsController controller;

    @Mock
    private Model model;

    @Mock
    private HttpServletRequest request;

    @Mock
    private Pagination<Renovation> pagination;

    @Mock
    private Function<Pageable, Page<Renovation>> pageSupplier;

    @SuppressWarnings("unchecked")
    @Test
    void testGetBrowseRenovations() {
        when(paginationService.paginate(
                eq(1),
                eq(null),
                (Function<Pageable, Page<Renovation>>) any(Function.class),
                eq(request))
        ).thenReturn(pagination);

        String result = controller.getBrowseRenovations(1, null, "", null, false, model, request);

        assertEquals("pages/renovation/browseRenovationsPage", result);
        verify(model).addAttribute("activeLink", "Browse Renovations");
    }

    @Test
    void testBrowseRenovation_invalidId_ThenThrowResourceNotFoundException() {
        assertThrows(NoResourceFoundException.class, () -> controller.getBrowseRenovation(-1,
                "calendar",
                1,
                null,
                List.of(),
                request,
                model));
    }

    @Test
    void testBrowseRenovation_invalidIdDoesNotExist_ThenThrowResourceNotFoundException() {
        when(renovationService.getRenovation(10)).thenReturn(Optional.empty());
        assertThrows(NoResourceFoundException.class, () -> controller.getBrowseRenovation(10,
                "calendar",
                1,
                null,
                List.of(),
                request,
                model));
    }

    @Test
    void testBrowseRenovation_validIdNotPublicDoesNotBelongToRequestingUser_ThenRedirectToMyRenovationsPage() {
        Renovation renovation = mock(Renovation.class);
        User user = mock(User.class);
        User user2 = mock(User.class);
        when(renovation.getOwner()).thenReturn(user2);
        when(renovation.getIsPublic()).thenReturn(false);
        when(renovationService.getRenovation(10)).thenReturn(Optional.of(renovation));

        try (MockedStatic<UserUtil> userUtil = Mockito.mockStatic(UserUtil.class)) {
            userUtil.when(() -> UserUtil.getUserFromHttpServletRequest(any(), any()))
                    .thenReturn(user);

            assertThrows(NoResourceFoundException.class, () -> controller.getBrowseRenovation(10,
                    "calendar",
                    1,
                    null,
                    List.of(),
                    request,
                    model));
        }
    }

    @Test
    void testBrowseRenovation_validIdNotPublicBelongsToRequestingUser_ThenRedirectToMyRenovationsPage() throws NoResourceFoundException {
        Renovation renovation = mock(Renovation.class);
        User user = mock(User.class);
        when(renovation.getOwner()).thenReturn(user);
        when(memberService.checkMembership(user, renovation)).thenReturn(true);
        when(renovationService.getRenovation(10)).thenReturn(Optional.of(renovation));

        try (MockedStatic<UserUtil> userUtil = Mockito.mockStatic(UserUtil.class)) {
            userUtil.when(() -> UserUtil.getUserFromHttpServletRequest(any(), any()))
                    .thenReturn(user);

            assertEquals("pages/renovation/individualPublicRenovationPage", controller.getBrowseRenovation(10,
                    "calendar",
                    1,
                    null,
                    List.of(),
                    request,
                    model));
        }
    }

    @SuppressWarnings("unchecked")
    @Test
    void testBrowseRenovation_validIdAndPublicAndPaginateSuccess_ThenPaginationIsAddedToModel() throws NoResourceFoundException {
        Renovation renovation = mock(Renovation.class);
        when(renovation.getIsPublic()).thenReturn(true);
        User user = mock(User.class);
        when(renovation.getOwner()).thenReturn(user);
        when(renovationService.getRenovation(10)).thenReturn(Optional.of(renovation));
        when(paginationService.paginate(
                eq(1),
                eq(null),
                (Function<Pageable, Page<Renovation>>) any(Function.class),
                eq(request))
        ).thenReturn(pagination);

        assertEquals("pages/renovation/individualPublicRenovationPage", controller.getBrowseRenovation(10,
                "calendar",
                1,
                null,
                List.of(),
                request,
                model));
        verify(model, times(1)).addAttribute(eq("pagination"), eq(pagination));
    }
}
