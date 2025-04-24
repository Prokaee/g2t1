package at.qe.skeleton.tests.ControllerTests;

import at.qe.skeleton.services.CommonService;
import jakarta.persistence.EntityNotFoundException;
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

@SpringBootTest
@AutoConfigureMockMvc
public class ExceptionHandlerControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CommonService commonService;

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testHandleEntityNotFoundException() throws Exception {
        Mockito
                .when(commonService.loadNetwork(Mockito.any()))
                .thenThrow(EntityNotFoundException.class);

        mockMvc
                .perform(MockMvcRequestBuilders.get("/api/network/1"))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testHandleIllegalArgumentException() throws Exception {
        Mockito
                .when(commonService.loadNetwork(Mockito.any()))
                .thenThrow(IllegalArgumentException.class);

        mockMvc
                .perform(MockMvcRequestBuilders.get("/api/network/1"))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testHandleRuntimeException() throws Exception {
        Mockito
                .when(commonService.loadNetwork(Mockito.any()))
                .thenThrow(RuntimeException.class);

        mockMvc
                .perform(MockMvcRequestBuilders.get("/api/network/1"))
                .andExpect(MockMvcResultMatchers.status().isInternalServerError());
    }
}
