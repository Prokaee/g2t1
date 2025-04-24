package at.qe.skeleton.tests.ControllerTests;

import at.qe.skeleton.dtos.EcoModeSettingsDTO;
import at.qe.skeleton.dtos.NightModeSettingsDTO;
import at.qe.skeleton.dtos.TimedPlaybackDTO;
import at.qe.skeleton.services.ClusterService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.time.Duration;
import java.time.LocalTime;

@SpringBootTest
@AutoConfigureMockMvc
public class ClusterSettingsControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ClusterService clusterService;

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testConfigureNightMode() throws Exception {
        LocalTime startTime = LocalTime.of(0, 0, 0);
        LocalTime endTime = LocalTime.of(6, 0, 0);
        NightModeSettingsDTO nightModeSettingsDTO = new NightModeSettingsDTO(
                startTime, endTime
        );

        String json = objectMapper.writeValueAsString(nightModeSettingsDTO);

        mockMvc
                .perform(MockMvcRequestBuilders.patch("/api/cluster-settings/night-mode/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isNoContent());

        Mockito
                .verify(clusterService).configureNightMode(1L, startTime, endTime);
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testConfigureEcoMode() throws Exception {
        Duration duration = Duration.ofMinutes(5);
        EcoModeSettingsDTO ecoModeSettingsDTO = new EcoModeSettingsDTO(
                duration
        );
        String json = objectMapper.writeValueAsString(ecoModeSettingsDTO);

        mockMvc
                .perform(MockMvcRequestBuilders.patch("/api/cluster-settings/eco-mode/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isNoContent());

        Mockito
                .verify(clusterService).configureEcoMode(1L, duration);
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testConfigureTimedPlayback() throws Exception {
        LocalTime start = LocalTime.of(12, 30, 0);
        TimedPlaybackDTO timedPlaybackDTO = new TimedPlaybackDTO(
                start
        );
        String json = objectMapper.writeValueAsString(timedPlaybackDTO);

        mockMvc
                .perform(MockMvcRequestBuilders.patch("/api/cluster-settings/timed-playback/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isNoContent());

        Mockito
                .verify(clusterService).configureTimedPlayback(1L, start);
    }
}
