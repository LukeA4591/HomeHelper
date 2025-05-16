package nz.ac.canterbury.seng302.homehelper.integration;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.Pagination;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class BrowseRenovationsIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RenovationService renovationService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RenovationRepository renovationRepository;

    @MockBean
    private EmailService emailService;

    private User testUser1;
    private User testUser2;

    @BeforeEach
    void setUp() {
        testUser1 = new User("John", "Smith", "john.smith@gmail.com", "password", "password");
        userRepository.save(testUser1);
        testUser2 = new User("First", "Last", "t@e.st", "Abc123!!", "Abc123!!");
        userRepository.save(testUser2);
    }

    @Test
    void testBrowseRenovations_WhenNoRenovations_EmptyList() throws Exception {
        MvcResult result = mockMvc.perform(get("/browse"))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/renovation/browseRenovationsPage"))
                .andReturn();

        Map<String, Object> model = Objects.requireNonNull(result.getModelAndView()).getModel();
        Pagination<Renovation> pagination = (Pagination<Renovation>) model.get("pagination");
        assertTrue(pagination.getItems().isEmpty());
        assertEquals(0, pagination.getNumberOfPages());
    }

    /*Chat GPT helped write this test*/
    @Test
    void testBrowseRenovations_WhenPageVisited_AllRenovationsPublic() throws Exception {
        List<Renovation> createdRenovations = List.of(
                createRenovation(testUser1, "Renovation 1", "Description 1", true, LocalDateTime.of(2025, 1, 5, 5, 1)),
                createRenovation(testUser2, "Renovation 2", "Description 2", false, LocalDateTime.of(2025, 2, 10, 10, 30)),
                createRenovation(testUser1, "Renovation 3", "Description 3", true, LocalDateTime.of(2025, 3, 15, 8, 45)),
                createRenovation(testUser2, "Renovation 4", "Description 4", false, LocalDateTime.of(2025, 4, 20, 15, 20)),
                createRenovation(testUser1, "Renovation 5", "Description 5", true, LocalDateTime.of(2025, 5, 25, 11, 10)),
                createRenovation(testUser2, "Renovation 6", "Description 6", false, LocalDateTime.of(2025, 6, 30, 14, 55))
        );
        List<Renovation> publicRenovations = createdRenovations.stream()
                .filter(Renovation::getIsPublic)
                .toList();


        MvcResult result = mockMvc.perform(get("/browse"))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/renovation/browseRenovationsPage"))
                .andReturn();

        Map<String, Object> model = Objects.requireNonNull(result.getModelAndView()).getModel();
        Pagination<Renovation> pagination = (Pagination<Renovation>) model.get("pagination");
        assertEquals(1, pagination.getNumberOfPages()); // make sure there is 1 page
        assertEquals(1, pagination.getCurrentPage()); // make sure we are on first page
        assertEquals(3, pagination.getItems().size()); // make sure there are 3 items
        assertTrue(pagination.getItems().containsAll(publicRenovations));

        // check they are ordered properly
        LocalDateTime lastDate = LocalDateTime.MAX;
        for (Renovation renovation : pagination.getItems()) {
            assertTrue(renovation.getIsPublic());
            assertTrue(lastDate.isAfter(renovation.getCreatedTimestamp()));
            lastDate = renovation.getCreatedTimestamp();
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3})
    void testBrowseRenovations_WhenLessThanEqualToThreePublicRenovations_ShowOnePage(int numItems) throws Exception {
        // create renovations
        List<Renovation> renovations = IntStream.range(0, numItems)
                .mapToObj(i -> createRenovation(testUser1, "Renovation " + i, "Description " + i, true, LocalDateTime.now()))
                .toList();

        MvcResult result = mockMvc.perform(get("/browse"))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/renovation/browseRenovationsPage"))
                .andReturn();

        Map<String, Object> model = Objects.requireNonNull(result.getModelAndView()).getModel();
        Pagination<Renovation> pagination = (Pagination<Renovation>) model.get("pagination");
        assertEquals(1, pagination.getNumberOfPages()); // make sure there is 1 page
        assertEquals(1, pagination.getCurrentPage()); // make sure we are on first page
        assertEquals(numItems, pagination.getItems().size()); // make sure there are 3 items
        assertTrue(pagination.getItems().containsAll(renovations)); // make sure items are correct
    }

    @ParameterizedTest
    @CsvSource({
            "4, 2",
            "6, 2",
            "7, 3",
            "9, 3"
    })
    void testBrowseRenovations_WhenSixPublicRenovations_ShowTwoPage(int numItems, int expectedNumPages) throws Exception {
        // create renovations
        List<Renovation> renovations = IntStream.range(0, numItems)
                .mapToObj(i -> createRenovation(testUser1, "Renovation " + i, "Description " + i, true, LocalDateTime.now()))
                .toList();

        MvcResult result = mockMvc.perform(get("/browse"))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/renovation/browseRenovationsPage"))
                .andReturn();

        Map<String, Object> model = Objects.requireNonNull(result.getModelAndView()).getModel();
        Pagination<Renovation> pagination = (Pagination<Renovation>) model.get("pagination");
        assertEquals(expectedNumPages, pagination.getNumberOfPages()); // make sure there is "expectedNumPages" pages
        assertEquals(1, pagination.getCurrentPage()); // make sure we are on first page
        assertEquals(3, pagination.getItems().size()); // make sure there are 3 items
    }

    private Renovation createRenovation(User user, String name, String description, boolean isPublic, LocalDateTime date) {
        Renovation renovation = new Renovation(name, description);
        renovation.setUser(user);
        renovation.setPublic(isPublic);
        renovation.setCreatedTimestamp(date);
        return renovationRepository.save(renovation);
    }

    @Test
    void browseRenovation_ValidIdOfPublicRenovation_ReturnRenovationPage() throws Exception {
        Renovation renovation = createRenovation(testUser1, "Renovation " + 1, "Description 1", true, LocalDateTime.now());
        mockMvc.perform(get("/browse/" + renovation.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/renovation/individualPublicRenovationPage"));
    }

    @Test
    void browseRenovation_ValidIdOfPrivateRenovation_ReturnNotFoundPage() throws Exception {
        Renovation renovation = createRenovation(testUser1, "Renovation " + 2, "Description 2", false, LocalDateTime.now());
        mockMvc.perform(get("/browse/" + renovation.getId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/notFound"));
    }

    @Test
    void browseRenovation_InvalidId_ReturnNotFoundPage() throws Exception {
        Renovation renovation = createRenovation(testUser1, "Renovation " + 2, "Description 2", false, LocalDateTime.now());
        mockMvc.perform(get("/browse/" + renovation.getId() + 1))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/notFound"));
    }
}
