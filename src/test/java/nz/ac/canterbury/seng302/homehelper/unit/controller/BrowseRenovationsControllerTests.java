//package nz.ac.canterbury.seng302.homehelper.unit.controller;
//
//import org.mockito.ArgumentCaptor;
//import org.springframework.ui.Model;
//import nz.ac.canterbury.seng302.homehelper.controller.renovation.BrowseRenovationsController;
//import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
//import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import java.util.Arrays;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.mockito.Mockito.*;
//
//public class BrowseRenovationsControllerTests {
//
//    private RenovationService renovationService;
//    private BrowseRenovationsController controller;
//    private Model model;
//
//    @BeforeEach
//    void setUp() {
//        renovationService = mock(RenovationService.class);
//        controller = new BrowseRenovationsController(renovationService);
//        model = mock(Model.class);
//    }
//
//    @Test
//    void testGetBrowseRenovations() {
//        List<Renovation> mockRenovations = Arrays.asList(new Renovation("Reno 1", "Description 1"),
//                new Renovation("Reno 2", "Description 2"));
//        when(renovationService.getPublicRenovations()).thenReturn(mockRenovations);
//
//        String redirectPage = controller.getBrowseRenovations(model);
//
//        //Capture the renovations list that is sent to the model
//        ArgumentCaptor<List> listCaptor = ArgumentCaptor.forClass(List.class);
//        verify(model).addAttribute(eq("renovations"), listCaptor.capture());
//
//        assertEquals(mockRenovations.size(), listCaptor.getValue().size());
//
//        assertEquals("pages/renovation/browseRenovationsPage", redirectPage);
//        verify(model).addAttribute("activeLink", "Browse Renovations");
//
//
//    }
//}
//
