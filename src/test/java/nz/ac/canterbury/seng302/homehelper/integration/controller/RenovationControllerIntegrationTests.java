package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.Renovation;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@Transactional
@SpringBootTest
@AutoConfigureMockMvc
public class RenovationControllerIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RenovationRepository renovationRepository;

    @Autowired
    private UserRepository userRepository;

    private Renovation renovation;

    @BeforeEach
    void setUpDatabase() {
        renovationRepository.deleteAll();
        User user = new User("Test", "user", "user@test.com", "Password123!", "Password123!");
        userRepository.save(user);
        renovation = new Renovation("TestRenovationName", "TestRenovationDescription");
        renovation.setUser(user);
        renovationRepository.save(renovation);
        User secondUser = new User("Another", "user", "anotherUser@test.com", "Password123!", "Password123!");
        userRepository.save(secondUser);
    }

    @WithMockUser(username = "2")
    @Test
    void getAllUserRenovations_UserAccessOnlyTheirRenovations_HasNoRenovations() throws Exception {
        mockMvc.perform(get("/myRenovations"))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/renovation/myRenovationsPage"))
                .andExpect(model().attribute("pagination", hasProperty("items", hasSize(0))));
    }

    @WithMockUser(username = "2")
    @Test
    void getRenovation_UserAccessUnownedRenovation_RedirectsToNotFoundPage() throws Exception {
        mockMvc.perform(get("/myRenovations/{id}", renovation.getId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/notFound"));
    }

    @WithMockUser(username = "1")
    @Test
    void testGetTaskForm_DefaultValues() throws Exception {
        mockMvc.perform(get("/myRenovations/{id}/newTask", renovation.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/renovation/createEditTaskPage"))
                .andExpect(model().attribute("renovation", renovation));
    }

    @WithMockUser(username = "1")
    @Test
    void showNewRenovationForm_whenUserAuthenticated_whenAccessingNewRenovationForm() throws Exception {
        mockMvc.perform(get("/myRenovations/newRenovation"))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/renovation/createEditRenovationPage"))
                .andExpect(model().attribute("isNewRenovation", true));
    }

    @Test
    void redirectToLogin_whenUnauthenticated_whenAccessingNewRenovationForm() throws Exception {
        mockMvc.perform(get("/myRenovations/newRenovation"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    // ChatGPT assisted heavily in figuring out why this test kept throwing a Renovation Name isn't unique error when it should have been, it came down to @Transactional wrapping the whole class
    @Test
    void postNewRenovationForm_allValidInputs() throws Exception {
        List<User> users = userRepository.findByEmail("user@test.com");
        User mockUser = users.get(0);

        String renovationName = "New Renovation";

        assertTrue(renovationRepository.findByNameandUser(renovationName, mockUser).isEmpty());

        MvcResult mvcResult = mockMvc.perform(post("/myRenovations/newRenovation")
                        .param("name", renovationName)
                        .param("description", "Test Description")
                        .param("roomName[]", "Living Room", "Kitchen")
                        .with(csrf())
                        .with(user(String.valueOf(mockUser.getId())).password(mockUser.getPassword()).roles("USER")))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        Renovation createdRenovation = renovationRepository.findByNameandUser(renovationName, mockUser).get(0);
        assertEquals(mvcResult.getResponse().getRedirectedUrl(), "/myRenovations/" + createdRenovation.getId());
    }

    @Test
    void postNewRenovationForm_allValidInputs2() throws Exception {
        List<User> users = userRepository.findByEmail("user@test.com");
        User mockUser = users.get(0);

        String renovationName = "New Renovation";

        assertTrue(renovationRepository.findByNameandUser(renovationName, mockUser).isEmpty());

        MvcResult mvcResult = mockMvc.perform(post("/myRenovations/newRenovation")
                        .param("name", renovationName)
                        .param("description", "JSkIEpXk0b2jLgDpRuKAjGwCbFnDM0Tjifs^x" +
                                "VHI\\\"<Q=sFMlXim9E/]]HFf^S8j8,%8[>\\\"e7uDxU9s6R%4e&nRImDx&.Z)JNfqAC_y5_Qh.LuG9" +
                                "('Gixd]yy_ZcJ}u/N'uZ`oQrtyr:|Q7`t`6v;AYrG7w_>Gdr)Za}%<CV6`]@{&J\\\\LqcOk1AY~SR(qt0)" +
                                "x6[Rou|--PFR72m:vg49#\\\"l]aH^fI[E`.vI;+^|mD!Vi?_6R52;i]]mwhE;yhY^!:3*#<,~HLRB=xb;" +
                                "Kbg?b&7h^'w11L.XCEuR#@gGfvyTTaV9V;/Z(>4^9YM>?+SeC'ihOS%1}:i'9zf`V4+c$CO(0g[Dm;r/u")
                        .param("roomName[]", " -Living .Room1", ",Kitchen'")
                        .with(csrf())
                        .with(user(String.valueOf(mockUser.getId())).password(mockUser.getPassword()).roles("USER")))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        Renovation createdRenovation = renovationRepository.findByNameandUser(renovationName, mockUser).get(0);
        assertEquals(mvcResult.getResponse().getRedirectedUrl(), "/myRenovations/" + createdRenovation.getId());
    }

    @Test
    void postNewRenovationForm_InvalidInput_RenovationDescriptionTooLong() throws Exception {
        List<User> users = userRepository.findByEmail("user@test.com");
        User mockUser = users.get(0);

        String renovationName = "New Renovation";

        mockMvc.perform(post("/myRenovations/newRenovation")
                        .param("name", renovationName)
                        .param("description", "JSkIEpXk0b2jLgDpRuKAjGwCbFnDM0Tjifs^x" +
                                "VHI\"<Q=sFMlXim9E/]]HFf^S8j8,%8[>\"e7uDxU9s6R%4e&nRImDx&.Z)JNfqAC_y5_Qh.LuG9" +
                                "('Gixd]yy_ZcJ}u/N'uZ`oQrtyr:|Q7`t`6v;AYrG7w_>Gdr)Za}%<CV6`]@{&J\\LqcOk1AY~SR(qt0)" +
                                "x6[Rou|--PFR72m:vg49#\"l]aH^fI[E`.vI;+^|mD!Vi?_6R52;i]]mwhE;yhY^!:3*#<,~HLRB=xb;" +
                                "Kbg?b&7h^'w11L.XCEuR#@gGfvyTTaV9V;/Z(>4^9YM>?+SeC'ihOS%1}:i'9zf`V4+c$CO(0g[Dm;r/u" +
                                "y.:~mBe:B2c77f!BWW~iKi\\o^_$OB><YGo]UEQqcR9\"A1,qK$=zu3\\o,z|A)z-6`I`1{~:dpG{i=" +
                                "0:NRnt83vYs*Wl=N_RE!vp;p/GM~?^@q@u>IAF'8gq\\aW6dXB_^bZ9\\VAimjjGONKmmh(Ri/&{c`9" +
                                "V!ppVY-ja")
                        .param("roomName[]", "Living Room", "Kitchen")
                        .with(csrf())
                        .with(user(String.valueOf(mockUser.getId())).password(mockUser.getPassword()).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/renovation/createEditRenovationPage"))
                .andExpect(model().attribute("renovationDescriptionError", "Renovation record description must be 512 characters or less"));
    }

    @Test
    void postNewRenovationForm_InvalidInput_RenovationNameEmpty() throws Exception {
        List<User> users = userRepository.findByEmail("user@test.com");
        User mockUser = users.get(0);

        String renovationName = "";

        mockMvc.perform(post("/myRenovations/newRenovation")
                        .param("name", renovationName)
                        .param("description", "Description")
                        .param("roomName[]", "Living Room", "Kitchen")
                        .with(csrf())
                        .with(user(String.valueOf(mockUser.getId())).password(mockUser.getPassword()).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/renovation/createEditRenovationPage"))
                .andExpect(model().attribute("renovationNameError", "Renovation record name cannot be empty"));
    }

    @Test
    void postNewRenovationForm_InvalidInput_RenovationNameNotUnique() throws Exception {
        List<User> users = userRepository.findByEmail("user@test.com");
        User mockUser = users.getFirst();

        String renovationName = "TestRenovationName";

        mockMvc.perform(post("/myRenovations/newRenovation")
                        .param("name", renovationName)
                        .param("description", "Description")
                        .param("roomName[]", "Living Room", "Kitchen")
                        .with(csrf())
                        .with(user(String.valueOf(mockUser.getId())).password(mockUser.getPassword()).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/renovation/createEditRenovationPage"))
                .andExpect(model().attribute("renovationNameError", "Renovation record name is not unique"));
    }

    @Test
    void postNewRenovationForm_InvalidInput_RenovationNameTooLong() throws Exception {
        List<User> users = userRepository.findByEmail("user@test.com");
        User mockUser = users.get(0);

        String renovationName = "JSkIEpXk0b2jJSkIEpXk0b2jJSkIEpXk0b2jJSkIEpXk0b2jJSkIEpXk0JSkIEpXw";
        assertTrue(renovationRepository.findByNameandUser(renovationName, mockUser).isEmpty());

        mockMvc.perform(post("/myRenovations/newRenovation")
                        .param("name", renovationName)
                        .param("description", "Description")
                        .param("roomName[]", "Living Room", "Kitchen")
                        .with(csrf())
                        .with(user(String.valueOf(mockUser.getId())).password(mockUser.getPassword()).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/renovation/createEditRenovationPage"))
                .andExpect(model().attribute("renovationNameError", "Renovation record name must be 64 characters or less"));
    }

    @Test
    void showEditRenovationForm_whenUserAuthenticated_andRenovationBelongsToThem() throws Exception {
        List<User> users = userRepository.findByEmail("user@test.com");
        User mockUser = users.get(0);

        Renovation testRenovation = new Renovation("Test Renovation", "Description");
        testRenovation.setUser(mockUser);
        renovationRepository.save(testRenovation);

        Pageable pageable = PageRequest.of(0, 10);
        assertFalse(renovationRepository.findByUserId(mockUser, pageable).isEmpty());

        mockMvc.perform(get("/myRenovations/{id}/editRenovation", testRenovation.getId())
                        .with(csrf())
                        .with(user(String.valueOf(mockUser.getId())).password(mockUser.getPassword()).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/renovation/createEditRenovationPage"))
                .andExpect(model().attribute("isNewRenovation", false))
                .andExpect(model().attribute("renovation", testRenovation));
    }

    @Test
    void showNotFound_whenUserAuthenticated_andRenovationDoesntBelongsToThem() throws Exception {
        List<User> users = userRepository.findByEmail("user@test.com");
        User mockUser = users.get(0);

        Renovation testRenovation = new Renovation("Test Renovation", "Description");
        testRenovation.setUser(mockUser);
        renovationRepository.save(testRenovation);

        Pageable pageable = PageRequest.of(0, 10);
        assertFalse(renovationRepository.findByUserId(mockUser, pageable).isEmpty());

        List<User> otherUsers = userRepository.findByEmail("anotherUser@test.com");
        User anotherMockUser = otherUsers.get(0);

        mockMvc.perform(get("/myRenovations/{id}/editRenovation", testRenovation.getId())
                        .with(csrf())
                        .with(user(String.valueOf(anotherMockUser.getId())).password(anotherMockUser.getPassword()).roles("USER")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/notFound"));
    }

    @Test
    void showLogin_whenUserUnauthenticated_whenAccessingEditRenovationForm() throws Exception {
        List<User> users = userRepository.findByEmail("user@test.com");
        User mockUser = users.get(0);

        Renovation testRenovation = new Renovation("Test Renovation", "Description");
        testRenovation.setUser(mockUser);
        renovationRepository.save(testRenovation);

        Pageable pageable = PageRequest.of(0, 10);
        assertFalse(renovationRepository.findByUserId(mockUser, pageable).isEmpty());

        mockMvc.perform(get("/myRenovations/{id}/editRenovation", testRenovation.getId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void postEditRenovationForm_allValidInputs() throws Exception {
        List<User> users = userRepository.findByEmail("user@test.com");
        User mockUser = users.get(0);

        Renovation testRenovation = new Renovation("Test Renovation", "Description");
        testRenovation.setUser(mockUser);
        renovationRepository.save(testRenovation);

        Pageable pageable = PageRequest.of(0, 10);
        assertFalse(renovationRepository.findByUserId(mockUser, pageable).isEmpty());

        String renovationName = "New Renovation";

        assertTrue(renovationRepository.findByNameandUser(renovationName, mockUser).isEmpty());

        mockMvc.perform(post("/myRenovations/{id}/editRenovation", testRenovation.getId())
                        .param("name", renovationName)
                        .param("description", "Test Description")
                        .param("roomName[]", "Living Room", "Kitchen")
                        .with(csrf())
                        .with(user(String.valueOf(mockUser.getId())).password(mockUser.getPassword()).roles("USER")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations/" + testRenovation.getId()));

        assertFalse(renovationRepository.findByName(renovationName).isEmpty());
    }

    @Test
    void postEditRenovationForm_allValidInputs2() throws Exception {
        List<User> users = userRepository.findByEmail("user@test.com");
        User mockUser = users.get(0);

        Renovation testRenovation = new Renovation("Test Renovation", "Description");
        testRenovation.setUser(mockUser);
        renovationRepository.save(testRenovation);

        Pageable pageable = PageRequest.of(0, 10);
        assertFalse(renovationRepository.findByUserId(mockUser, pageable).isEmpty());

        String renovationName = "my renovation.2-0";

        assertTrue(renovationRepository.findByNameandUser(renovationName, mockUser).isEmpty());

        mockMvc.perform(post("/myRenovations/{id}/editRenovation", testRenovation.getId())
                        .param("name", renovationName)
                        .param("description", "JSkIEpXk0b2jLgDpRuKAjGwCbFnDM0Tjifs^x" +
                                "VHI\\\"<Q=sFMlXim9E/]]HFf^S8j8,%8[>\\\"e7uDxU9s6R%4e&nRImDx&.Z)JNfqAC_y5_Qh.LuG9" +
                                "('Gixd]yy_ZcJ}u/N'uZ`oQrtyr:|Q7`t`6v;AYrG7w_>Gdr)Za}%<CV6`]@{&J\\\\LqcOk1AY~SR(qt0)" +
                                "x6[Rou|--PFR72m:vg49#\\\"l]aH^fI[E`.vI;+^|mD!Vi?_6R52;i]]mwhE;yhY^!:3*#<,~HLRB=xb;" +
                                "Kbg?b&7h^'w11L.XCEuR#@gGfvyTTaV9V;/Z(>4^9YM>?+SeC'ihOS%1}:i'9zf`V4+c$CO(0g[Dm;r/u")
                        .param("roomName[]", " -Living .Room1", ",Kitchen'")
                        .with(csrf())
                        .with(user(String.valueOf(mockUser.getId())).password(mockUser.getPassword()).roles("USER")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations/" + testRenovation.getId()));

        assertFalse(renovationRepository.findByName(renovationName).isEmpty());
    }

    @Test
    void postEditRenovationForm_InvalidInput_RenovationDescriptionTooLong() throws Exception {
        List<User> users = userRepository.findByEmail("user@test.com");
        User mockUser = users.get(0);

        Renovation testRenovation = new Renovation("Test Renovation", "Description");
        testRenovation.setUser(mockUser);
        renovationRepository.save(testRenovation);

        Pageable pageable = PageRequest.of(0, 10);
        assertFalse(renovationRepository.findByUserId(mockUser, pageable).isEmpty());

        mockMvc.perform(post("/myRenovations/{id}/editRenovation", testRenovation.getId())
                        .param("name", testRenovation.getName())
                        .param("description", "JSkIEpXk0b2jLgDpRuKAjGwCbFnDM0Tjifs^x" +
                                "VHI\\\"<Q=sFMlXim9E/]]HFf^S8j8,%8[>\\\"e7uDxU9s6R%4e&nRImDx&.Z)JNfqAC_y5_Qh.LuG9" +
                                "('Gixd]yy_ZcJ}u/N'uZ`oQrtyr:|Q7`t`6v;AYrG7w_>Gdr)Za}%<CV6`]@{&J\\\\LqcOk1AY~SR(qt0)" +
                                "x6[Rou|--PFR72m:vg49#\\\"l]aH^fI[E`.vI;+^|mD!Vi?_6R52;i]]mwhE;yhY^!:3*#<,~HLRB=xb;" +
                                "Kbg?b&7h^'w11L.XCEuR#@gGfvyTTaV9V;/Z(>4^9YM>?+SeC'ihOS%1}:i'9zf`V4+c$CO(0g[Dm;r/u" +
                                "y.:~mBe:B2c77f!BWW~iKi\\\\o^_$OB><YGo]UEQqcR9\\\"A1,qK$=zu3\\\\o,z|A)z-6`I`1{~:dpG{i=" +
                                "0:NRnt83vYs*Wl=N_RE!vp;p/GM~?^@q@u>IAF'8gq\\\\aW6dXB_^bZ9\\\\VAimjjGONKmmh(Ri/&{c`9" +
                                "V!ppVY-ja")
                        .param("roomName[]", "Living Room", "Kitchen")
                        .with(csrf())
                        .with(user(String.valueOf(mockUser.getId())).password(mockUser.getPassword()).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/renovation/createEditRenovationPage"))
                .andExpect(model().attribute("renovationDescriptionError", "Renovation record description must be 512 characters or less"));
    }

    @Test
    void postEditRenovationForm_InvalidInput_RenovationNameEmpty() throws Exception {
        List<User> users = userRepository.findByEmail("user@test.com");
        User mockUser = users.get(0);

        Renovation testRenovation = new Renovation("Test Renovation", "Description");
        testRenovation.setUser(mockUser);
        renovationRepository.save(testRenovation);

        Pageable pageable = PageRequest.of(0, 10);
        assertFalse(renovationRepository.findByUserId(mockUser, pageable).isEmpty());

        mockMvc.perform(post("/myRenovations/{id}/editRenovation", testRenovation.getId())
                        .param("name", "")
                        .param("description", testRenovation.getDescription())
                        .param("roomName[]", "Living Room", "Kitchen")
                        .with(csrf())
                        .with(user(String.valueOf(mockUser.getId())).password(mockUser.getPassword()).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/renovation/createEditRenovationPage"))
                .andExpect(model().attribute("renovationNameError", "Renovation record name cannot be empty"));
    }

    @Test
    void postEditRenovationForm_InvalidInput_RenovationNameNotUnique() throws Exception {
        List<User> users = userRepository.findByEmail("user@test.com");
        User mockUser = users.get(0);

        Renovation testRenovation = new Renovation("Test Renovation", "Description");
        testRenovation.setUser(mockUser);
        renovationRepository.save(testRenovation);

        Renovation anotherTestRenovation = new Renovation("Same Name", "Description");
        anotherTestRenovation.setUser(mockUser);
        renovationRepository.save(anotherTestRenovation);

        Pageable pageable = PageRequest.of(0, 10);
        assertFalse(renovationRepository.findByUserId(mockUser, pageable).isEmpty());

        mockMvc.perform(post("/myRenovations/{id}/editRenovation", testRenovation.getId())
                        .param("name", anotherTestRenovation.getName())
                        .param("description", testRenovation.getDescription())
                        .param("roomName[]", "Living Room", "Kitchen")
                        .with(csrf())
                        .with(user(String.valueOf(mockUser.getId())).password(mockUser.getPassword()).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/renovation/createEditRenovationPage"))
                .andExpect(model().attribute("renovationNameError", "Renovation record name is not unique"));
    }

    @Test
    void postEditRenovationForm_InvalidInput_RenovationNameTooLong() throws Exception {
        List<User> users = userRepository.findByEmail("user@test.com");
        User mockUser = users.get(0);

        Renovation testRenovation = new Renovation("Test Renovation", "Description");
        testRenovation.setUser(mockUser);
        renovationRepository.save(testRenovation);

        Pageable pageable = PageRequest.of(0, 10);
        assertFalse(renovationRepository.findByUserId(mockUser, pageable).isEmpty());

        mockMvc.perform(post("/myRenovations/{id}/editRenovation", testRenovation.getId())
                        .param("name", "JSkIEpXk0b2jJSkIEpXk0b2jJSkIEpXk0b2jJSkIEpXk0b2jJSkIEpXk0JSkIEpXw")
                        .param("description", testRenovation.getDescription())
                        .param("roomName[]", "Living Room", "Kitchen")
                        .with(csrf())
                        .with(user(String.valueOf(mockUser.getId())).password(mockUser.getPassword()).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/renovation/createEditRenovationPage"))
                .andExpect(model().attribute("renovationNameError", "Renovation record name must be 64 characters or less"));
    }

    @Test
    void postVisibilityForm_SetToFalse() throws Exception {
        List<User> users = userRepository.findByEmail("user@test.com");
        User mockUser = users.get(0);

        Renovation testRenovation = new Renovation("Test Renovation", "Description");
        testRenovation.setUser(mockUser);
        renovationRepository.save(testRenovation);

        Pageable pageable = PageRequest.of(0, 10);
        assertFalse(renovationRepository.findByUserId(mockUser, pageable).isEmpty());
        mockMvc.perform(post("/myRenovations/{id}/setVisibility", testRenovation.getId())
                    .param("isPublic", "false")
                    .with(csrf())
                    .with(user(String.valueOf(mockUser.getId())).password(mockUser.getPassword()).roles("USER")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations/" + testRenovation.getId()));

        Optional<Renovation> editedRenovation = renovationRepository.findById(testRenovation.getId());
        assertTrue(editedRenovation.isPresent());
        assertEquals(false, editedRenovation.get().getIsPublic());
    }

    @Test
    void postVisibilityForm_SetToTrue() throws Exception {
        List<User> users = userRepository.findByEmail("user@test.com");
        User mockUser = users.get(0);

        Renovation testRenovation = new Renovation("Test Renovation", "Description");
        testRenovation.setUser(mockUser);
        renovationRepository.save(testRenovation);

        Pageable pageable = PageRequest.of(0, 10);
        assertFalse(renovationRepository.findByUserId(mockUser, pageable).isEmpty());
        mockMvc.perform(post("/myRenovations/{id}/setVisibility", testRenovation.getId())
                        .param("isPublic", "true")
                        .with(csrf())
                        .with(user(String.valueOf(mockUser.getId())).password(mockUser.getPassword()).roles("USER")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations/" + testRenovation.getId()));

        Optional<Renovation> editedRenovation = renovationRepository.findById(testRenovation.getId());
        assertTrue(editedRenovation.isPresent());
        assertEquals(true, editedRenovation.get().getIsPublic());
    }

    @Test
    @WithMockUser(username = "1")
    void getNewTaskForm_withDatePreFilled() throws Exception {
        mockMvc.perform(get("/myRenovations/{id}/newTask?taskDueDate=2025-05-06", renovation.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/renovation/createEditTaskPage"))
                .andExpect(model().attribute("taskDueDate", "2025-05-06"))
                .andExpect(model().attribute("renovation", renovation));
    }
}
