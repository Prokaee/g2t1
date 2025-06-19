package at.qe.skeleton.tests.ControllerTests;

import at.qe.skeleton.dtos.SpeakerCreateDTO;
import at.qe.skeleton.dtos.SpeakerDTO;
import at.qe.skeleton.model.Speaker;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.SpeakerService;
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


import java.util.Set;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SpeakerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SpeakerService speakerService;

    @MockitoBean
    private CommonService commonService;

    @MockitoBean
    private at.qe.skeleton.mappers.SpeakerMapper speakerMapper;

    @MockitoBean
    private at.qe.skeleton.mappers.SpeakerCreateMapper speakerCreateMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testGetAllSpeakers() throws Exception {
        when(speakerService.findAll()).thenReturn(Set.of(new Speaker()));
        when(speakerMapper.mapTo(any())).thenReturn(new SpeakerDTO(1L, 2L, 3L));
        mockMvc.perform(get("/api/speaker")).andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].id").value(1L));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testGetSpeakersByRoom() throws Exception {
        when(commonService.loadRoom(1L)).thenReturn(null);
        when(speakerService.findSpeakerByRoom(null)).thenReturn(Set.of(new Speaker()));
        when(speakerMapper.mapTo(any())).thenReturn(new SpeakerDTO(1L, 2L, 3L));
        mockMvc.perform(get("/api/speaker/room/1")).andExpect(status().isOk()).andExpect(MockMvcResultMatchers.jsonPath("$[0].id").value(1L));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testGetSpeaker() throws Exception {
        when(commonService.loadSpeaker(1L)).thenReturn(new Speaker());
        when(speakerMapper.mapTo(any())).thenReturn(new SpeakerDTO(1L, 2L, 3L));
        mockMvc.perform(get("/api/speaker/1")).andExpect(status().isOk()).andExpect(MockMvcResultMatchers.jsonPath("$.id").value(1L));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testGetVisibleSpeakers() throws Exception {
        when(speakerService.getAllVisibleSpeakers()).thenReturn(Set.of(new Speaker()));
        when(speakerMapper.mapTo(any())).thenReturn(new SpeakerDTO(1L, 2L, 3L));
        mockMvc.perform(get("/api/speaker/visible")).andExpect(status().isOk()).andExpect(MockMvcResultMatchers.jsonPath("$[0].id").value(1L));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testUpdateSpeaker() throws Exception {
        SpeakerDTO dto = new SpeakerDTO(1L, 2L, 3L);
        when(speakerMapper.mapFrom(dto)).thenReturn(new Speaker());
        when(speakerService.saveSpeaker(any())).thenReturn(new Speaker());
        when(speakerMapper.mapTo(any())).thenReturn(dto);
        mockMvc.perform(patch("/api/speaker/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk()).andExpect(MockMvcResultMatchers.jsonPath("$.id").value(1L));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testCreateSpeaker() throws Exception {
        SpeakerCreateDTO createDTO = new SpeakerCreateDTO(2L, 3L);
        SpeakerDTO resultDTO = new SpeakerDTO(1L, 2L, 3L);
        when(speakerCreateMapper.mapFrom(createDTO)).thenReturn(new Speaker());
        when(speakerService.saveSpeaker(any())).thenReturn(new Speaker());
        when(speakerMapper.mapTo(any())).thenReturn(resultDTO);
        mockMvc.perform(post("/api/speaker")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isOk()).andExpect(MockMvcResultMatchers.jsonPath("$.id").value(1L));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    void testDeleteSpeaker() throws Exception {
        when(commonService.loadSpeaker(1L)).thenReturn(new Speaker());
        doNothing().when(speakerService).deleteSpeaker(any());
        mockMvc.perform(delete("/api/speaker/1")).andExpect(status().isOk());
    }
}
