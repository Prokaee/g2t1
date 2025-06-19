package at.qe.skeleton.tests.ControllerTests;

import at.qe.skeleton.dtos.RaspberryPiCreateDTO;
import at.qe.skeleton.dtos.RaspberryPiDTO;
import at.qe.skeleton.mappers.RaspberryPiCreateMapper;
import at.qe.skeleton.mappers.RaspberryPiMapper;
import at.qe.skeleton.model.Cluster;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.RaspberryPiService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class RaspberryPiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RaspberryPiService raspberryPiService;

    @MockitoBean
    private CommonService commonService;

    @MockitoBean
    private RaspberryPiMapper raspberryPiMapper;

    @MockitoBean
    private RaspberryPiCreateMapper raspberryPiCreateMapper;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testGetAllRaspberryPis() throws Exception {
        RaspberryPi pi = new RaspberryPi();
        RaspberryPiDTO dto = new RaspberryPiDTO(1L, 101L, 2L, Set.of());

        Mockito.when(raspberryPiService.findAll()).thenReturn(List.of(pi));
        Mockito.when(raspberryPiMapper.mapTo(pi)).thenReturn(dto);

        mockMvc.perform(get("/api/raspberryPi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testGetRaspberryPisByCluster() throws Exception {
        Cluster cluster = new Cluster();
        RaspberryPi pi = new RaspberryPi();
        RaspberryPiDTO dto = new RaspberryPiDTO(1L, 101L, 2L, Set.of());

        Mockito.when(commonService.loadCluster(2L)).thenReturn(cluster);
        Mockito.when(raspberryPiService.findByCluster(cluster)).thenReturn(Set.of(pi));
        Mockito.when(raspberryPiMapper.mapTo(pi)).thenReturn(dto);

        mockMvc.perform(get("/api/raspberryPi/cluster/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testGetRaspberryPiById() throws Exception {
        RaspberryPi pi = new RaspberryPi();
        RaspberryPiDTO dto = new RaspberryPiDTO(1L, 101L, 2L, Set.of());

        Mockito.when(commonService.loadRaspberryPi(1L)).thenReturn(pi);
        Mockito.when(raspberryPiMapper.mapTo(pi)).thenReturn(dto);

        mockMvc.perform(get("/api/raspberryPi/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testGetVisibleRaspberryPis() throws Exception {
        RaspberryPi pi = new RaspberryPi();
        RaspberryPiDTO dto = new RaspberryPiDTO(1L, 101L, 2L, Set.of());

        Mockito.when(raspberryPiService.getAllVisibleRaspberryPis()).thenReturn(Set.of(pi));
        Mockito.when(raspberryPiMapper.mapTo(pi)).thenReturn(dto);

        mockMvc.perform(get("/api/raspberryPi/visible"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testUpdateRaspberryPi() throws Exception {
        RaspberryPiDTO dto = new RaspberryPiDTO(1L, 101L, 2L, Set.of());
        RaspberryPi pi = new RaspberryPi();

        Mockito.when(raspberryPiMapper.mapFrom(dto)).thenReturn(pi);
        Mockito.when(raspberryPiService.saveRaspberryPi(pi)).thenReturn(pi);
        Mockito.when(raspberryPiMapper.mapTo(pi)).thenReturn(dto);

        mockMvc.perform(patch("/api/raspberryPi/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testCreateRaspberryPi() throws Exception {
        RaspberryPiCreateDTO createDto = new RaspberryPiCreateDTO(2L);
        RaspberryPi pi = new RaspberryPi();
        RaspberryPiDTO dto = new RaspberryPiDTO(1L, 101L, 2L, Set.of());

        Mockito.when(raspberryPiCreateMapper.mapFrom(createDto)).thenReturn(pi);
        Mockito.when(raspberryPiService.saveRaspberryPi(pi)).thenReturn(pi);
        Mockito.when(raspberryPiMapper.mapTo(pi)).thenReturn(dto);

        mockMvc.perform(post("/api/raspberryPi")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testDeleteRaspberryPi() throws Exception {
        RaspberryPi pi = new RaspberryPi();

        Mockito.when(commonService.loadRaspberryPi(1L)).thenReturn(pi);

        mockMvc.perform(delete("/api/raspberryPi/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testSynchronizeRaspberryPi() throws Exception {
        mockMvc.perform(patch("/api/raspberryPi/1/synchronize"))
                .andExpect(status().isOk());

        Mockito.verify(raspberryPiService).synchronizeRaspberryPi(1L);
    }
}
