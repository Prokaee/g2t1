package at.qe.skeleton.tests.ServiceTests;

import at.qe.skeleton.services.SongService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.web.WebAppConfiguration;

import java.util.Set;

@SpringBootTest
@WebAppConfiguration
public class SongServiceTest {
    @Autowired
    private SongService songService;

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testGetAllSongs() {
        Assertions.assertDoesNotThrow(() -> songService.getAllSongs());
        Assertions.assertEquals(Set.of(), songService.getAllSongs());
    }
}
