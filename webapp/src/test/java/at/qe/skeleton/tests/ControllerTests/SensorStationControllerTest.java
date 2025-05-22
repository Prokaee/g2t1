package at.qe.skeleton.tests.ControllerTests;

import at.qe.skeleton.dtos.SensorStationCreateDTO;
import at.qe.skeleton.dtos.SensorStationDTO;
import at.qe.skeleton.mappers.SensorStationCreateMapper;
import at.qe.skeleton.mappers.SensorStationMapper;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.model.SensorStation;
import at.qe.skeleton.model.RaspberryPi;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.SensorStationService;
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

import java.util.List;
import java.util.Set;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SensorStationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SensorStationService sensorStationService;

    @MockitoBean
    private CommonService commonService;

    @MockitoBean
    private SensorStationMapper sensorStationMapper;

    @MockitoBean
    private SensorStationCreateMapper sensorStationCreateMapper;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testGetAllSensorStations() throws Exception {
        SensorStation station = new SensorStation();
        SensorStationDTO dto = new SensorStationDTO(1L, 2L, 3L, 4L);

        Mockito.when(sensorStationService.findAll()).thenReturn(List.of(station));
        Mockito.when(sensorStationMapper.mapTo(station)).thenReturn(dto);

        mockMvc.perform(get("/api/sensorStation"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testGetSensorStationsByRoom() throws Exception {
        Room room = new Room();
        SensorStation station = new SensorStation();
        SensorStationDTO dto = new SensorStationDTO(1L, 2L, 3L, 4L);

        Mockito.when(commonService.loadRoom(2L)).thenReturn(room);
        Mockito.when(sensorStationService.findSensorStationsByRoom(room)).thenReturn(Set.of(station));
        Mockito.when(sensorStationMapper.mapTo(station)).thenReturn(dto);

        mockMvc.perform(get("/api/sensorStation/room/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testGetSensorStationsByRaspberryPi() throws Exception {
        RaspberryPi raspberryPi = new RaspberryPi();
        SensorStation station = new SensorStation();
        SensorStationDTO dto = new SensorStationDTO(1L, 2L, 3L, 4L);

        Mockito.when(commonService.loadRaspberryPi(3L)).thenReturn(raspberryPi);
        Mockito.when(sensorStationService.findSensorStationByRaspberryPi(raspberryPi)).thenReturn(Set.of(station));
        Mockito.when(sensorStationMapper.mapTo(station)).thenReturn(dto);

        mockMvc.perform(get("/api/sensorStation/raspberryPi/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testGetSensorStationById() throws Exception {
        SensorStation station = new SensorStation();
        SensorStationDTO dto = new SensorStationDTO(1L, 2L, 3L, 4L);

        Mockito.when(commonService.loadSensorStation(1L)).thenReturn(station);
        Mockito.when(sensorStationMapper.mapTo(station)).thenReturn(dto);

        mockMvc.perform(get("/api/sensorStation/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testCreateSensorStation() throws Exception {
        SensorStationCreateDTO createDto = new SensorStationCreateDTO(2L, 3L);
        SensorStation station = new SensorStation();
        SensorStationDTO dto = new SensorStationDTO(1L, 2L, 3L, 4L);

        Mockito.when(sensorStationCreateMapper.mapFrom(createDto)).thenReturn(station);
        Mockito.when(sensorStationService.saveSensorStation(station)).thenReturn(station);
        Mockito.when(sensorStationMapper.mapTo(station)).thenReturn(dto);

        mockMvc.perform(post("/api/sensorStation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testUpdateSensorStation() throws Exception {
        SensorStationDTO dto = new SensorStationDTO(1L, 2L, 3L, 4L);
        SensorStation station = new SensorStation();

        Mockito.when(sensorStationMapper.mapFrom(dto)).thenReturn(station);
        Mockito.when(sensorStationService.saveSensorStation(station)).thenReturn(station);
        Mockito.when(sensorStationMapper.mapTo(station)).thenReturn(dto);

        mockMvc.perform(patch("/api/sensorStation/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testDeleteSensorStation() throws Exception {
        SensorStation station = new SensorStation();

        Mockito.when(commonService.loadSensorStation(1L)).thenReturn(station);

        mockMvc.perform(delete("/api/sensorStation/1"))
                .andExpect(status().isOk());
    }
}
