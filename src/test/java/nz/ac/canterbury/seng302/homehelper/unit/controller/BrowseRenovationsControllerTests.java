package nz.ac.canterbury.seng302.homehelper.unit.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.controller.renovation.BrowseRenovationsController;
import nz.ac.canterbury.seng302.homehelper.entity.Pagination;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.utility.UserUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BrowseRenovationsControllerTests {
    @Mock
    private RenovationService renovationService;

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

            String result = controller.getBrowseRenovations(1, null, model, redirectAttributes);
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

            String result = controller.getBrowseRenovations(1, "2", model, redirectAttributes);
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
                request,
                model,
                redirectAttributes));
    }

    @Test
    void testBrowseRenovation_invalidIdDoesNotExist_ThenThrowResourceNotFoundException() {
        when(renovationService.getPublicRenovation(10)).thenReturn(Optional.empty());
        assertThrows(NoResourceFoundException.class, () -> controller.getBrowseRenovation(10,
                "calendar",
                1,
                null,
                null,
                null,
                request,
                model,
                redirectAttributes));
    }
}
