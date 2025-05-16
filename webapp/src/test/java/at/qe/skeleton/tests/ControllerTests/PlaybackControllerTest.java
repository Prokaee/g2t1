package at.qe.skeleton.tests.ControllerTests;

import at.qe.skeleton.services.*;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.HashMap;
import java.util.Map;

@SpringBootTest
@AutoConfigureMockMvc
public class PlaybackControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PlaybackService playbackService;

    @MockitoBean
    private ClusterService clusterService;

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testStartPlaybackDefault() throws Exception {
        Map<Long, String> map = new HashMap<>();
        map.put(1L, "200");
        map.put(2L, "204");
        map.put(3L, "202");

        Mockito
                .when(playbackService.startPlaybackDefault(Mockito.anyLong()))
                .thenReturn(map);



        mockMvc
                .perform(MockMvcRequestBuilders.post("/api/playback/start-default/1"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$['1']").value("200"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['2']").value("204"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['3']").value("202"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testStartPlaybackDefaultMultiStatus() throws Exception {
        Map<Long, String> map = new HashMap<>();
        map.put(1L, "200");
        map.put(2L, "201");
        map.put(3L, "404");
        map.put(4L, "500");

        Mockito
                .when(playbackService.startPlaybackDefault(Mockito.anyLong()))
                .thenReturn(map);

        mockMvc
                .perform(MockMvcRequestBuilders.post("/api/playback/start-default/1"))
                .andExpect(MockMvcResultMatchers.status().isMultiStatus())
                .andExpect(MockMvcResultMatchers.jsonPath("$['1']").value("200"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['2']").value("201"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['3']").value("404"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['4']").value("500"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testStartPlaybackAlternative() throws Exception {
        Map<Long, String> map = new HashMap<>();
        map.put(1L, "200");
        map.put(2L, "204");
        map.put(3L, "202");

        Mockito
                .when(playbackService.startPlaybackAlternative(Mockito.anyLong()))
                .thenReturn(map);

        mockMvc
                .perform(MockMvcRequestBuilders.post("/api/playback/start-alternative/1"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$['1']").value("200"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['2']").value("204"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['3']").value("202"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testStartPlaybackAlternativeMultiStatus() throws Exception {
        Map<Long, String> map = new HashMap<>();
        map.put(1L, "200");
        map.put(2L, "201");
        map.put(3L, "404");
        map.put(4L, "500");

        Mockito
                .when(playbackService.startPlaybackAlternative(Mockito.anyLong()))
                .thenReturn(map);

        mockMvc
                .perform(MockMvcRequestBuilders.post("/api/playback/start-alternative/1"))
                .andExpect(MockMvcResultMatchers.status().isMultiStatus())
                .andExpect(MockMvcResultMatchers.jsonPath("$['1']").value("200"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['2']").value("201"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['3']").value("404"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['4']").value("500"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testStopPlayback() throws Exception {
        Map<Long, String> map = new HashMap<>();
        map.put(1L, "200");
        map.put(2L, "204");
        map.put(3L, "202");

        Mockito
                .when(playbackService.stopPlayback(Mockito.anyLong()))
                .thenReturn(map);

        mockMvc
                .perform(MockMvcRequestBuilders.post("/api/playback/stop/1"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$['1']").value("200"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['2']").value("204"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['3']").value("202"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testStopPlaybackMultiStatus() throws Exception {
        Map<Long, String> map = new HashMap<>();
        map.put(1L, "200");
        map.put(2L, "201");
        map.put(3L, "404");
        map.put(4L, "500");

        Mockito
                .when(playbackService.stopPlayback(Mockito.anyLong()))
                .thenReturn(map);

        mockMvc
                .perform(MockMvcRequestBuilders.post("/api/playback/stop/1"))
                .andExpect(MockMvcResultMatchers.status().isMultiStatus())
                .andExpect(MockMvcResultMatchers.jsonPath("$['1']").value("200"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['2']").value("201"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['3']").value("404"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['4']").value("500"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testSkipPlayback() throws Exception {
        Map<Long, String> map = new HashMap<>();
        map.put(1L, "200");
        map.put(2L, "204");
        map.put(3L, "202");

        Mockito
                .when(playbackService.skipPlayback(Mockito.anyLong()))
                .thenReturn(map);

        mockMvc
                .perform(MockMvcRequestBuilders.post("/api/playback/skip/1"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$['1']").value("200"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['2']").value("204"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['3']").value("202"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testSkipPlaybackMultiStatus() throws Exception {
        Map<Long, String> map = new HashMap<>();
        map.put(1L, "200");
        map.put(2L, "201");
        map.put(3L, "404");
        map.put(4L, "500");

        Mockito
                .when(playbackService.skipPlayback(Mockito.anyLong()))
                .thenReturn(map);

        mockMvc
                .perform(MockMvcRequestBuilders.post("/api/playback/skip/1"))
                .andExpect(MockMvcResultMatchers.status().isMultiStatus())
                .andExpect(MockMvcResultMatchers.jsonPath("$['1']").value("200"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['2']").value("201"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['3']").value("404"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['4']").value("500"));
    }
}
