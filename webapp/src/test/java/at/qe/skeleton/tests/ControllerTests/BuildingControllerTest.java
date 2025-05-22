package at.qe.skeleton.tests.ControllerTests;

import at.qe.skeleton.dtos.BuildingCreateDTO;
import at.qe.skeleton.dtos.BuildingDTO;
import at.qe.skeleton.mappers.BuildingCreateMapper;
import at.qe.skeleton.mappers.BuildingMapper;
import at.qe.skeleton.model.Building;
import at.qe.skeleton.services.BuildingService;
import at.qe.skeleton.services.CommonService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.List;
import java.util.Set;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class BuildingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BuildingService buildingService;

    @MockitoBean
    private BuildingMapper buildingMapper;

    @MockitoBean
    private BuildingCreateMapper buildingCreateMapper;

    @MockitoBean
    private CommonService commonService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private BuildingDTO sampleDto() {
        return new BuildingDTO(1L, "Building A", null);
    }

    private Building sampleBuilding() {
        Building b = new Building();
        b.setId(1L);
        b.setName("Building A");
        return b;
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    public void testGetAllBuildings() throws Exception {
        Building building = sampleBuilding();
        BuildingDTO dto = sampleDto();

        Mockito.when(buildingService.findAll()).thenReturn(List.of(building));
        Mockito.when(buildingMapper.mapTo(building)).thenReturn(dto);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/building"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(dto.id()))
                .andExpect(jsonPath("$[0].name").value(dto.name()));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    public void testGetBuildingById() throws Exception {
        Building building = sampleBuilding();
        BuildingDTO dto = sampleDto();

        Mockito.when(commonService.loadBuilding(1L)).thenReturn(building);
        Mockito.when(buildingMapper.mapTo(building)).thenReturn(dto);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/building/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(dto.id()))
                .andExpect(jsonPath("$.name").value(dto.name()));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    public void testGetVisibleBuildings() throws Exception {
        Building building = sampleBuilding();
        BuildingDTO dto = sampleDto();

        Mockito.when(buildingService.getAllVisibleBuildings()).thenReturn(Set.of(building));
        Mockito.when(buildingMapper.mapTo(building)).thenReturn(dto);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/building/visible"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(dto.id()))
                .andExpect(jsonPath("$[0].name").value(dto.name()));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    public void testUpdateBuilding() throws Exception {
        BuildingDTO dto = sampleDto();
        Building building = sampleBuilding();

        Mockito.when(buildingMapper.mapFrom(dto)).thenReturn(building);
        Mockito.when(buildingService.save(building)).thenReturn(building);
        Mockito.when(buildingMapper.mapTo(building)).thenReturn(dto);

        mockMvc.perform(MockMvcRequestBuilders.patch("/api/building/1")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(dto.id()))
                .andExpect(jsonPath("$.name").value(dto.name()));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    public void testCreateBuilding() throws Exception {
        BuildingCreateDTO createDTO = new BuildingCreateDTO("Building A");
        Building building = sampleBuilding();
        BuildingDTO dto = sampleDto();

        Mockito.when(buildingCreateMapper.mapFrom(createDTO)).thenReturn(building);
        Mockito.when(buildingService.save(building)).thenReturn(building);
        Mockito.when(buildingMapper.mapTo(building)).thenReturn(dto);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/building")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(dto.id()))
                .andExpect(jsonPath("$.name").value(dto.name()));
    }

    @Test
    @WithMockUser(authorities = "SYSTEM_ADMIN")
    public void testDeleteBuilding() throws Exception {
        Building building = sampleBuilding();

        Mockito.when(commonService.loadBuilding(1L)).thenReturn(building);

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/building/1"))
                .andExpect(status().isOk());
    }
}
