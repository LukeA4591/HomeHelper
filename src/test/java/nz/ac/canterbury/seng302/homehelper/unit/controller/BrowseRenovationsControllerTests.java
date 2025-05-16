package nz.ac.canterbury.seng302.homehelper.unit.controller;

import nz.ac.canterbury.seng302.homehelper.controller.renovation.BrowseRenovationsController;
import nz.ac.canterbury.seng302.homehelper.entity.Pagination;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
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
}

