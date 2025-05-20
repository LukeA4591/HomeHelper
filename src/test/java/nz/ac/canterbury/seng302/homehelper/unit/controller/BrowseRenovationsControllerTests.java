package nz.ac.canterbury.seng302.homehelper.unit.controller;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.controller.renovation.BrowseRenovationsController;
import nz.ac.canterbury.seng302.homehelper.entity.Pagination;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.exceptions.PaginationException;
import nz.ac.canterbury.seng302.homehelper.exceptions.UnauthenticatedException;
import nz.ac.canterbury.seng302.homehelper.service.CalendarService;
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
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;
import java.util.Optional;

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
    private CalendarService calendarService;

    @InjectMocks
    private BrowseRenovationsController controller;

    @Mock
    private Model model;

    @Mock
    private HttpServletRequest request;

    @Mock
    private RedirectAttributes redirectAttributes;

    @SuppressWarnings("rawtypes") // use this while static method Pagination.handlePagination exists
    @Test
    void testGetBrowseRenovations() {
        // pagination is currently a static utility, ideally it should be a service so it can be injected and mocked easily.
        try (MockedStatic<Pagination> mockedPagination = mockStatic(Pagination.class)) {
            mockedPagination.when(() -> Pagination.handlePagination(
                    anyInt(), any(), eq("/browse"),
                    any(), eq(model), eq(redirectAttributes), anyMap()
            )).thenReturn(null);

            MockHttpServletRequest request = new MockHttpServletRequest();

            String result = controller.getBrowseRenovations(1, null, "", null,  model, redirectAttributes, request);
            assertEquals("pages/renovation/browseRenovationsPage", result);
            verify(model).addAttribute("activeLink", "Browse Renovations");
        }
    }

    @SuppressWarnings("rawtypes") // use this while static method Pagination.handlePagination exists
    @Test
    void testRedirectFromPagination() {
        // pagination is currently a static utility, ideally it should be a service so it can be injected and mocked easily.
        try (MockedStatic<Pagination> mockedPagination = Mockito.mockStatic(Pagination.class)) {
            mockedPagination.when(() -> Pagination.handlePagination(
                    anyInt(), any(), eq("/browse"),
                    any(), eq(model), eq(redirectAttributes), anyMap()
            )).thenReturn("redirect:/somePage");

            MockHttpServletRequest request = new MockHttpServletRequest();

            String result = controller.getBrowseRenovations(1, "2", "", null, model, redirectAttributes, request);
            assertEquals("redirect:/somePage", result);
        }
    }

    @Test
    void testBrowseRenovation_invalidId_ThenThrowResourceNotFoundException() {
        assertThrows(NoResourceFoundException.class, () -> controller.getBrowseRenovation(-1,
                "calendar",
                1,
                null,
                null,
                null,
                List.of(),
                request,
                model,
                redirectAttributes));
    }

    @Test
    void testBrowseRenovation_invalidIdDoesNotExist_ThenThrowResourceNotFoundException() {
        when(renovationService.getRenovation(10)).thenReturn(Optional.empty());
        assertThrows(NoResourceFoundException.class, () -> controller.getBrowseRenovation(10,
                "calendar",
                1,
                null,
                null,
                null,
                List.of(),
                request,
                model,
                redirectAttributes));
    }

    @Test
    void testBrowseRenovation_validIdNotPublicDoesNotBelongToRequestingUser_ThenRedirectToMyRenovationsPage() {
        Renovation renovation = mock(Renovation.class);
        User user = mock(User.class);
        User user2 = mock(User.class);
        when(renovation.getUser()).thenReturn(user2);
        when(renovationService.getRenovation(10)).thenReturn(Optional.of(renovation));

        try (MockedStatic<UserUtil> userUtil = Mockito.mockStatic(UserUtil.class)) {
            userUtil.when(() -> UserUtil.getUserFromHttpServletRequest(any(), any()))
                    .thenReturn(user);

            assertThrows(NoResourceFoundException.class, () -> controller.getBrowseRenovation(10,
                    "calendar",
                    1,
                    null,
                    null,
                    null,
                    List.of(),
                    request,
                    model,
                    redirectAttributes));
        }
    }

    @Test
    void testBrowseRenovation_validIdNotPublicBelongsToRequestingUser_ThenRedirectToMyRenovationsPage() throws NoResourceFoundException {
        Renovation renovation = mock(Renovation.class);
        User user = mock(User.class);
        when(renovation.getUser()).thenReturn(user);
        when(renovationService.getRenovation(10)).thenReturn(Optional.of(renovation));

        try (MockedStatic<UserUtil> userUtil = Mockito.mockStatic(UserUtil.class)) {
            userUtil.when(() -> UserUtil.getUserFromHttpServletRequest(any(), any()))
                    .thenReturn(user);

            assertEquals("redirect:/myRenovations/10", controller.getBrowseRenovation(10,
                    "calendar",
                    1,
                    null,
                    null,
                    null,
                    List.of(),
                    request,
                    model,
                    redirectAttributes));
        }
    }

    @Test
    void testBrowseRenovation_validIdAndPublicAndPaginateSuccess_ThenPaginationIsAddedToModel() throws NoResourceFoundException {
        Renovation renovation = mock(Renovation.class);
        Pagination<Object> pagination = mock(Pagination.class);
        when(renovation.getIsPublic()).thenReturn(true);
        when(renovationService.getRenovation(10)).thenReturn(Optional.of(renovation));
        when(paginationService.paginate(eq(1), eq(null), eq("/browse/10"), any())).thenReturn(pagination);

        assertEquals("pages/renovation/individualPublicRenovationPage", controller.getBrowseRenovation(10,
                "calendar",
                1,
                null,
                null,
                null,
                List.of(),
                request,
                model,
                redirectAttributes));
        verify(model, times(1)).addAttribute(eq("pagination"), eq(pagination));
    }
}
