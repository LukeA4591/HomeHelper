package nz.ac.canterbury.seng302.homehelper.unit.controller.advice;

import nz.ac.canterbury.seng302.homehelper.controller.auth.MapboxController;
import nz.ac.canterbury.seng302.homehelper.service.MapboxService;
import nz.ac.canterbury.seng302.homehelper.service.chat.ChatChannelService;
import nz.ac.canterbury.seng302.homehelper.service.renovation.RenovationService;
import nz.ac.canterbury.seng302.homehelper.service.user.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;
import nz.ac.canterbury.seng302.homehelper.config.AppConfig;

import java.util.Map;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MapboxController.class)
@AutoConfigureMockMvc(addFilters = false)
public class MapboxControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RestTemplate restTemplate;

    @MockBean
    private MapboxService mapboxService;

    // These MockBeans appear unused but the tests fail without them.
    @MockBean
    private AppConfig appConfig;

    @MockBean
    private UserService userService;

    @MockBean
    private RenovationService renovationService;

    @MockBean
    private ChatChannelService chatChannelService;

    @Test
    public void testAutocompleteEndpointReturnsSuggestions() throws Exception {
        String query = "Christchurch";
        String mockResponse = "{\"suggestions\": [\"Christchurch Central\", \"Christchurch East\"]}";

        when(restTemplate.getForObject(anyString(), eq(Map.class)))
                .thenReturn(Map.of("status", "success", "lat", -43.5321, "lon", 172.6362));

        when(mapboxService.autocomplete(eq(query), eq(-43.5321), eq(172.6362)))
                .thenReturn(mockResponse);
        // Currently not returning anything
        // Problem relates to the ip addressing, but unsure how to fix at this time
        mockMvc.perform(get("/autocomplete")
                        .param("query", query)
                        .header("X-Test-IP", "8.8.8.8")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().json(mockResponse));
    }

    @Test
    public void testAutocompleteFallsBackWhenIpApiReturnsFailureStatus() throws Exception {
        String query = "Christchurch";
        String mockResponse = "{\"suggestions\": [\"Fallback\"]}";

        when(restTemplate.getForObject(anyString(), eq(Map.class)))
                .thenReturn(Map.of("status", "fail")); // e.g., blocked, bad IP

        when(mapboxService.autocomplete(eq(query), eq(-43.5321), eq(172.6362)))
                .thenReturn(mockResponse);

        mockMvc.perform(get("/autocomplete")
                        .param("query", query)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().json(mockResponse));
    }

}

