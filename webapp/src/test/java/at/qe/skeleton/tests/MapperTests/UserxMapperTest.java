package at.qe.skeleton.tests.MapperTests;


import at.qe.skeleton.dtos.UserxDTO;
import at.qe.skeleton.mappers.UserxMapper;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.model.UserxRole;
import at.qe.skeleton.services.CommonService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.web.WebAppConfiguration;

import java.util.Set;

@SpringBootTest
@WebAppConfiguration
@Sql(scripts = "/extended-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
@Sql(scripts = "/clean-data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class UserxMapperTest {
    @Autowired
    private UserxMapper userxMapper;

    @Autowired
    private CommonService commonService;

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapToDTO() {
        Userx user = commonService.loadUser(1000L);
        UserxDTO dto = userxMapper.mapTo(user);

        Assertions.assertNotNull(dto);
        Assertions.assertEquals(user.getId(), dto.id());
        Assertions.assertEquals(user.getUsername(), dto.username());
        Assertions.assertEquals(user.getFirstName(), dto.firstName());
        Assertions.assertEquals(user.getLastName(), dto.lastName());
        Assertions.assertEquals(user.getEmail(), dto.email());
        Assertions.assertEquals(user.getPhone(), dto.phone());
        Assertions.assertEquals(user.isEnabled(), dto.enabled());
        Assertions.assertEquals(user.getRoles(), dto.roles());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromExistingDTO() {
        Long existingId = 1000L;
        UserxDTO dto = new UserxDTO(
                existingId,
                null,
                null,
                null,
                null,
                "username",
                "firstName",
                "lastName",
                "email@example.com",
                "12345678",
                true,
                Set.of(UserxRole.NET_USER)
        );

        Userx user = userxMapper.mapFrom(dto);

        Assertions.assertNotNull(user);
        Assertions.assertEquals(existingId, user.getId());
        Assertions.assertEquals("firstName", user.getFirstName());
        Assertions.assertEquals("lastName", user.getLastName());
        Assertions.assertEquals("email@example.com", user.getEmail());
        Assertions.assertEquals("12345678", user.getPhone());
        Assertions.assertTrue(user.isEnabled());
        Assertions.assertEquals(Set.of(UserxRole.NET_USER), user.getRoles());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNewDTO() {
        UserxDTO dto = new UserxDTO(
                null,
                null,
                null,
                null,
                null,
                "username",
                "firstName",
                "lastName",
                "email@example.com",
                "12345678",
                true,
                Set.of(UserxRole.NET_USER)
        );

        Assertions.assertThrows(IllegalArgumentException.class, () -> userxMapper.mapFrom(dto));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testMapFromNonExistingDTOException() {
        Long nonExistingId = 9999L;
        UserxDTO dto = new UserxDTO(
                nonExistingId,
                null,
                null,
                null,
                null,
                "username",
                "firstName",
                "lastName",
                "email@example.com",
                "12345678",
                true,
                Set.of(UserxRole.NET_USER)
        );

        Assertions.assertThrows(EntityNotFoundException.class, () -> userxMapper.mapFrom(dto));
    }
}
