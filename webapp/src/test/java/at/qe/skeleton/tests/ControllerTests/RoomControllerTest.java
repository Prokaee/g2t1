package at.qe.skeleton.tests.ControllerTests;

import at.qe.skeleton.dtos.RoomCreateDTO;
import at.qe.skeleton.dtos.RoomDTO;
import at.qe.skeleton.model.Room;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.RoomService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.List;
import java.util.Set;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class RoomControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RoomService roomService;

    @MockitoBean
    private CommonService commonService;

    @MockitoBean
    private at.qe.skeleton.mappers.RoomMapper roomMapper;

    @MockitoBean
    private at.qe.skeleton.mappers.RoomCreateMapper roomCreateMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testGetAllRooms() throws Exception {
        when(roomService.findAll()).thenReturn(List.of(new Room()));
        when(roomMapper.mapTo(any())).thenReturn(new RoomDTO(1L, "Test", null, null, null, null, null, null, null, null, false, null, false, null));
        mockMvc.perform(get("/api/room"))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].id").value(1L))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].name").value("Test"));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testGetRoomByCluster() throws Exception {
        when(roomService.getRoomsByCluster(1L)).thenReturn(Set.of(new Room()));
        when(roomMapper.mapTo(any())).thenReturn(new RoomDTO(1L, "Test", null, null, null, null, null, null, null, null, false, null, false, null));
        mockMvc.perform(get("/api/room/cluster/1")).andExpect(status().isOk()).andExpect(MockMvcResultMatchers.jsonPath("$[0].id").value(1L))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].name").value("Test"));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testGetVisibleRooms() throws Exception {
        when(roomService.getAllVisibleRooms()).thenReturn(Set.of(new Room()));
        when(roomMapper.mapTo(any())).thenReturn(new RoomDTO(1L, "Test", null, null, null, null, null, null, null, null, false, null, false, null));
        mockMvc.perform(get("/api/room/visible")).andExpect(status().isOk()).andExpect(MockMvcResultMatchers.jsonPath("$[0].id").value(1L))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].name").value("Test"));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testGetRoom() throws Exception {
        when(commonService.loadRoom(1L)).thenReturn(new Room());
        when(roomMapper.mapTo(any())).thenReturn(new RoomDTO(1L, "Test", null, null, null, null, null, null, null, null, false, null, false, null));
        mockMvc.perform(get("/api/room/1")).andExpect(status().isOk()).andExpect(MockMvcResultMatchers.jsonPath("$.id").value(1L))
                .andExpect(MockMvcResultMatchers.jsonPath("$.name").value("Test"));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testUpdateRoom() throws Exception {
        RoomDTO dto = new RoomDTO(1L, "Updated", null, null, null, null, null, null, null, null, false, null, false, null);
        when(roomMapper.mapFrom(any())).thenReturn(new Room());
        when(roomService.saveRoom(any())).thenReturn(new Room());
        when(roomMapper.mapTo(any())).thenReturn(dto);
        mockMvc.perform(patch("/api/room/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk()).andExpect(MockMvcResultMatchers.jsonPath("$.id").value(1L))
                .andExpect(MockMvcResultMatchers.jsonPath("$.name").value("Updated"));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testCreateRoom() throws Exception {
        RoomCreateDTO createDTO = new RoomCreateDTO("New Room", 1L, null);
        RoomDTO resultDTO = new RoomDTO(1L, "New Room", null, null, null, null, null, null, null, null, false, null, false, null);
        when(roomCreateMapper.mapFrom(any())).thenReturn(new Room());
        when(roomService.saveRoom(any())).thenReturn(new Room());
        when(roomMapper.mapTo(any())).thenReturn(resultDTO);
        mockMvc.perform(post("/api/room")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isOk()).andExpect(MockMvcResultMatchers.jsonPath("$.id").value(1L))
                .andExpect(MockMvcResultMatchers.jsonPath("$.name").value("New Room"));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testDeleteRoom() throws Exception {
        when(commonService.loadRoom(1L)).thenReturn(new Room());
        doNothing().when(roomService).deleteRoom(any());
        mockMvc.perform(delete("/api/room/1")).andExpect(status().isOk());
    }
}
