package at.qe.skeleton.tests.ControllerTests;

import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.services.*;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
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
    @MockitoBean
    private CommonService commonService;

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testStartPlaybackDefault() throws Exception {
        Map<Long, String> map = new HashMap<>();
        map.put(1L, "200");
        map.put(2L, "204");
        map.put(3L, "202");

        RaspberryPi raspberryPi1 = new RaspberryPi();
        raspberryPi1.setId(1L);
        raspberryPi1.setGenerateId(111L);

        RaspberryPi raspberryPi2 = new RaspberryPi();
        raspberryPi2.setId(2L);
        raspberryPi2.setGenerateId(222L);

        RaspberryPi raspberryPi3 = new RaspberryPi();
        raspberryPi3.setId(3L);
        raspberryPi3.setGenerateId(333L);

        Mockito
                .when(playbackService.startPlaybackDefault(Mockito.anyLong()))
                .thenReturn(map);
        Mockito
                .when(commonService.loadRaspberryPi(1L))
                .thenReturn(raspberryPi1);
        Mockito
                .when(commonService.loadRaspberryPi(2L))
                .thenReturn(raspberryPi2);
        Mockito
                .when(commonService.loadRaspberryPi(3L))
                .thenReturn(raspberryPi3);

        mockMvc
                .perform(MockMvcRequestBuilders.post("/api/playback/start-default/1"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$['111']").value("200"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['222']").value("204"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['333']").value("202"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testStartPlaybackDefaultMultiStatus() throws Exception {
        Map<Long, String> map = new HashMap<>();
        map.put(1L, "200");
        map.put(2L, "201");
        map.put(3L, "404");
        map.put(4L, "500");

        RaspberryPi raspberryPi1 = new RaspberryPi();
        raspberryPi1.setId(1L);
        raspberryPi1.setGenerateId(111L);

        RaspberryPi raspberryPi2 = new RaspberryPi();
        raspberryPi2.setId(2L);
        raspberryPi2.setGenerateId(222L);

        RaspberryPi raspberryPi3 = new RaspberryPi();
        raspberryPi3.setId(3L);
        raspberryPi3.setGenerateId(333L);

        RaspberryPi raspberryPi4 = new RaspberryPi();
        raspberryPi4.setId(4L);
        raspberryPi4.setGenerateId(444L);

        Mockito
                .when(playbackService.startPlaybackDefault(Mockito.anyLong()))
                .thenReturn(map);
        Mockito
                .when(commonService.loadRaspberryPi(1L))
                .thenReturn(raspberryPi1);
        Mockito
                .when(commonService.loadRaspberryPi(2L))
                .thenReturn(raspberryPi2);
        Mockito
                .when(commonService.loadRaspberryPi(3L))
                .thenReturn(raspberryPi3);
        Mockito
                .when(commonService.loadRaspberryPi(4L))
                .thenReturn(raspberryPi4);

        mockMvc
                .perform(MockMvcRequestBuilders.post("/api/playback/start-default/1"))
                .andExpect(MockMvcResultMatchers.status().isMultiStatus())
                .andExpect(MockMvcResultMatchers.jsonPath("$['111']").value("200"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['222']").value("201"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['333']").value("404"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['444']").value("500"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testStartPlaybackAlternative() throws Exception {
        Map<Long, String> map = new HashMap<>();
        map.put(1L, "200");
        map.put(2L, "204");
        map.put(3L, "202");

        RaspberryPi raspberryPi1 = new RaspberryPi();
        raspberryPi1.setId(1L);
        raspberryPi1.setGenerateId(111L);

        RaspberryPi raspberryPi2 = new RaspberryPi();
        raspberryPi2.setId(2L);
        raspberryPi2.setGenerateId(222L);

        RaspberryPi raspberryPi3 = new RaspberryPi();
        raspberryPi3.setId(3L);
        raspberryPi3.setGenerateId(333L);

        Mockito
                .when(playbackService.startPlaybackAlternative(Mockito.anyLong()))
                .thenReturn(map);
        Mockito
                .when(commonService.loadRaspberryPi(1L))
                .thenReturn(raspberryPi1);
        Mockito
                .when(commonService.loadRaspberryPi(2L))
                .thenReturn(raspberryPi2);
        Mockito
                .when(commonService.loadRaspberryPi(3L))
                .thenReturn(raspberryPi3);

        mockMvc
                .perform(MockMvcRequestBuilders.post("/api/playback/start-alternative/1"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$['111']").value("200"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['222']").value("204"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['333']").value("202"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testStartPlaybackAlternativeMultiStatus() throws Exception {
        Map<Long, String> map = new HashMap<>();
        map.put(1L, "200");
        map.put(2L, "201");
        map.put(3L, "404");
        map.put(4L, "500");

        RaspberryPi raspberryPi1 = new RaspberryPi();
        raspberryPi1.setId(1L);
        raspberryPi1.setGenerateId(111L);

        RaspberryPi raspberryPi2 = new RaspberryPi();
        raspberryPi2.setId(2L);
        raspberryPi2.setGenerateId(222L);

        RaspberryPi raspberryPi3 = new RaspberryPi();
        raspberryPi3.setId(3L);
        raspberryPi3.setGenerateId(333L);

        RaspberryPi raspberryPi4 = new RaspberryPi();
        raspberryPi4.setId(4L);
        raspberryPi4.setGenerateId(444L);

        Mockito
                .when(playbackService.startPlaybackAlternative(Mockito.anyLong()))
                .thenReturn(map);
        Mockito
                .when(commonService.loadRaspberryPi(1L))
                .thenReturn(raspberryPi1);
        Mockito
                .when(commonService.loadRaspberryPi(2L))
                .thenReturn(raspberryPi2);
        Mockito
                .when(commonService.loadRaspberryPi(3L))
                .thenReturn(raspberryPi3);
        Mockito
                .when(commonService.loadRaspberryPi(4L))
                .thenReturn(raspberryPi4);

        mockMvc
                .perform(MockMvcRequestBuilders.post("/api/playback/start-alternative/1"))
                .andExpect(MockMvcResultMatchers.status().isMultiStatus())
                .andExpect(MockMvcResultMatchers.jsonPath("$['111']").value("200"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['222']").value("201"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['333']").value("404"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['444']").value("500"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testStopPlayback() throws Exception {
        Map<Long, String> map = new HashMap<>();
        map.put(1L, "200");
        map.put(2L, "204");
        map.put(3L, "202");

        RaspberryPi raspberryPi1 = new RaspberryPi();
        raspberryPi1.setId(1L);
        raspberryPi1.setGenerateId(111L);

        RaspberryPi raspberryPi2 = new RaspberryPi();
        raspberryPi2.setId(2L);
        raspberryPi2.setGenerateId(222L);

        RaspberryPi raspberryPi3 = new RaspberryPi();
        raspberryPi3.setId(3L);
        raspberryPi3.setGenerateId(333L);

        Mockito
                .when(playbackService.stopPlayback(Mockito.anyLong()))
                .thenReturn(map);

        Mockito
                .when(commonService.loadRaspberryPi(1L))
                .thenReturn(raspberryPi1);
        Mockito
                .when(commonService.loadRaspberryPi(2L))
                .thenReturn(raspberryPi2);
        Mockito
                .when(commonService.loadRaspberryPi(3L))
                .thenReturn(raspberryPi3);

        mockMvc
                .perform(MockMvcRequestBuilders.post("/api/playback/stop/1"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$['111']").value("200"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['222']").value("204"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['333']").value("202"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testStopPlaybackMultiStatus() throws Exception {
        Map<Long, String> map = new HashMap<>();
        map.put(1L, "200");
        map.put(2L, "201");
        map.put(3L, "404");
        map.put(4L, "500");

        RaspberryPi raspberryPi1 = new RaspberryPi();
        raspberryPi1.setId(1L);
        raspberryPi1.setGenerateId(111L);

        RaspberryPi raspberryPi2 = new RaspberryPi();
        raspberryPi2.setId(2L);
        raspberryPi2.setGenerateId(222L);

        RaspberryPi raspberryPi3 = new RaspberryPi();
        raspberryPi3.setId(3L);
        raspberryPi3.setGenerateId(333L);

        RaspberryPi raspberryPi4 = new RaspberryPi();
        raspberryPi4.setId(4L);
        raspberryPi4.setGenerateId(444L);

        Mockito
                .when(playbackService.stopPlayback(Mockito.anyLong()))
                .thenReturn(map);
        Mockito
                .when(commonService.loadRaspberryPi(1L))
                .thenReturn(raspberryPi1);
        Mockito
                .when(commonService.loadRaspberryPi(2L))
                .thenReturn(raspberryPi2);
        Mockito
                .when(commonService.loadRaspberryPi(3L))
                .thenReturn(raspberryPi3);
        Mockito
                .when(commonService.loadRaspberryPi(4L))
                .thenReturn(raspberryPi4);

        mockMvc
                .perform(MockMvcRequestBuilders.post("/api/playback/stop/1"))
                .andExpect(MockMvcResultMatchers.status().isMultiStatus())
                .andExpect(MockMvcResultMatchers.jsonPath("$['111']").value("200"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['222']").value("201"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['333']").value("404"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['444']").value("500"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testSkipPlayback() throws Exception {
        Map<Long, String> map = new HashMap<>();
        map.put(1L, "200");
        map.put(2L, "204");
        map.put(3L, "202");

        RaspberryPi raspberryPi1 = new RaspberryPi();
        raspberryPi1.setId(1L);
        raspberryPi1.setGenerateId(111L);

        RaspberryPi raspberryPi2 = new RaspberryPi();
        raspberryPi2.setId(2L);
        raspberryPi2.setGenerateId(222L);

        RaspberryPi raspberryPi3 = new RaspberryPi();
        raspberryPi3.setId(3L);
        raspberryPi3.setGenerateId(333L);

        Mockito
                .when(playbackService.skipPlayback(Mockito.anyLong()))
                .thenReturn(map);
        Mockito
                .when(commonService.loadRaspberryPi(1L))
                .thenReturn(raspberryPi1);
        Mockito
                .when(commonService.loadRaspberryPi(2L))
                .thenReturn(raspberryPi2);
        Mockito
                .when(commonService.loadRaspberryPi(3L))
                .thenReturn(raspberryPi3);

        mockMvc
                .perform(MockMvcRequestBuilders.post("/api/playback/skip/1"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$['111']").value("200"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['222']").value("204"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['333']").value("202"));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testSkipPlaybackMultiStatus() throws Exception {
        Map<Long, String> map = new HashMap<>();
        map.put(1L, "200");
        map.put(2L, "201");
        map.put(3L, "404");
        map.put(4L, "500");

        RaspberryPi raspberryPi1 = new RaspberryPi();
        raspberryPi1.setId(1L);
        raspberryPi1.setGenerateId(111L);

        RaspberryPi raspberryPi2 = new RaspberryPi();
        raspberryPi2.setId(2L);
        raspberryPi2.setGenerateId(222L);

        RaspberryPi raspberryPi3 = new RaspberryPi();
        raspberryPi3.setId(3L);
        raspberryPi3.setGenerateId(333L);

        RaspberryPi raspberryPi4 = new RaspberryPi();
        raspberryPi4.setId(4L);
        raspberryPi4.setGenerateId(444L);

        Mockito
                .when(playbackService.skipPlayback(Mockito.anyLong()))
                .thenReturn(map);
        Mockito
                .when(commonService.loadRaspberryPi(1L))
                .thenReturn(raspberryPi1);
        Mockito
                .when(commonService.loadRaspberryPi(2L))
                .thenReturn(raspberryPi2);
        Mockito
                .when(commonService.loadRaspberryPi(3L))
                .thenReturn(raspberryPi3);
        Mockito
                .when(commonService.loadRaspberryPi(4L))
                .thenReturn(raspberryPi4);

        mockMvc
                .perform(MockMvcRequestBuilders.post("/api/playback/skip/1"))
                .andExpect(MockMvcResultMatchers.status().isMultiStatus())
                .andExpect(MockMvcResultMatchers.jsonPath("$['111']").value("200"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['222']").value("201"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['333']").value("404"))
                .andExpect(MockMvcResultMatchers.jsonPath("$['444']").value("500"));
    }
}
