package at.qe.skeleton.tests.ControllerTests;

import at.qe.skeleton.mappers.EntityNotificationMapper;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.model.UserxRole;
import at.qe.skeleton.monitors.notifications.Inbox;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.notificationServices.EntityNotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.time.LocalDateTime;
import java.util.Set;

@SpringBootTest
@AutoConfigureMockMvc
public class EntityNotificationControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private EntityNotificationService entityNotificationService;

    @MockitoBean
    private EntityNotificationMapper entityNotificationMapper;

    @MockitoBean
    private CommonService commonService;

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testFetchNewNotifications() throws Exception {
        Mockito
                .when(entityNotificationService.fetchNewInboxes())
                .thenReturn(Set.of());

        mockMvc
                .perform(MockMvcRequestBuilders.get("/api/notification/all-inboxes"))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testFetchNotificationsFromInterval() throws Exception {
        LocalDateTime from = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2024, 12, 31, 23, 59);

        Mockito
                .when(entityNotificationService.fetchInboxesBetween(from, to))
                .thenReturn(Set.of());

        mockMvc
                .perform(MockMvcRequestBuilders
                        .get("/api/notification/all-inboxes/{from}/{to}", from, to))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/notification/network-inbox",
            "/api/notification/network-administration-inbox",
            "/api/notification/personal-inbox"
    })
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testFetchNewNotificationsFromNetworkInbox_SysAdmin(String url) throws Exception {
        Userx mockUser = new Userx();
        mockUser.setRoles(Set.of(UserxRole.SYSTEM_ADMIN));
        mockUser.setLastCheckedNotifications(LocalDateTime.now().minusDays(1));

        Mockito.when(commonService.getAuthenticatedUser()).thenReturn(mockUser);
        Mockito.when(entityNotificationService.findAllNewByInbox(Mockito.eq(Inbox.NETWORK), Mockito.any()))
                .thenReturn(Set.of());

        mockMvc
                .perform(MockMvcRequestBuilders.get(url))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/notification/network-inbox",
            "/api/notification/network-administration-inbox",
            "/api/notification/personal-inbox"
    })
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testFetchNewNotificationsFromNetworkInbox_Unauthorized() throws Exception {
        Mockito.when(commonService.getAuthenticatedUser()).thenReturn(null);
        Mockito.when(entityNotificationService.findAllNewByInbox(Mockito.eq(Inbox.NETWORK), Mockito.any()))
                .thenReturn(Set.of());

        mockMvc
                .perform(MockMvcRequestBuilders.get("/api/notification/network-inbox"))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/notification/network-inbox",
            "/api/notification/network-administration-inbox",
            "/api/notification/personal-inbox"
    })
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testFetchNewNotificationsFromNetworkInbox_Forbidden() throws Exception {
        Userx mockUser = new Userx();
        mockUser.setRoles(Set.of());
        mockUser.setLastCheckedNotifications(LocalDateTime.now().minusDays(1));

        Mockito.when(commonService.getAuthenticatedUser()).thenReturn(mockUser);
        Mockito.when(entityNotificationService.findAllNewByInbox(Mockito.eq(Inbox.NETWORK), Mockito.any()))
                .thenReturn(Set.of());

        mockMvc
                .perform(MockMvcRequestBuilders.get("/api/notification/network-inbox"))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/notification/network-inbox",
            "/api/notification/network-administration-inbox",
            "/api/notification/personal-inbox"
    })
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testFetchNewNotificationsFromNetworkInbox_badRequest() throws Exception {
        Userx mockUser = new Userx();
        mockUser.setRoles(Set.of(UserxRole.SYSTEM_ADMIN));
        mockUser.setLastCheckedNotifications(null);

        Mockito.when(commonService.getAuthenticatedUser()).thenReturn(mockUser);
        Mockito.when(entityNotificationService.findAllNewByInbox(Mockito.eq(Inbox.NETWORK), Mockito.any()))
                .thenReturn(Set.of());

        mockMvc
                .perform(MockMvcRequestBuilders.get("/api/notification/network-inbox"))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/notification/network-inbox",
            "/api/notification/network-administration-inbox",
            "/api/notification/personal-inbox"
    })
    @WithMockUser(username = "admin", authorities = {"NET_USER"})
    public void testFetchNewNotificationsFromNetworkInbox_NetUser() throws Exception {
        Userx mockUser = new Userx();
        mockUser.setRoles(Set.of(UserxRole.NET_USER));
        mockUser.setLastCheckedNotifications(LocalDateTime.now().minusDays(1));

        Mockito.when(commonService.getAuthenticatedUser()).thenReturn(mockUser);
        Mockito.when(entityNotificationService.findAllNewByInbox(Mockito.eq(Inbox.NETWORK), Mockito.any()))
                .thenReturn(Set.of());

        mockMvc
                .perform(MockMvcRequestBuilders.get("/api/notification/network-inbox"))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/notification/network-inbox/{from}/{to}",
            "/api/notification/network-administration-inbox/{from}/{to}",
            "/api/notification/personal-inbox/{from}/{to}"
    })
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testFetchNotificationsFromInboxesAndInterval_SysAdmin(String url) throws Exception {
        Userx mockUser = new Userx();
        mockUser.setRoles(Set.of(UserxRole.SYSTEM_ADMIN));
        mockUser.setLastCheckedNotifications(LocalDateTime.now().minusDays(1));

        Mockito.when(commonService.getAuthenticatedUser()).thenReturn(mockUser);
        Mockito.when(entityNotificationService.findAllNewByInbox(Mockito.eq(Inbox.NETWORK), Mockito.any()))
                .thenReturn(Set.of());

        LocalDateTime from = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2024, 12, 31, 23, 59);

        Mockito
                .when(entityNotificationService.fetchInboxesBetween(from, to))
                .thenReturn(Set.of());

        mockMvc
                .perform(MockMvcRequestBuilders
                        .get(url, from, to))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/notification/network-inbox/{from}/{to}",
            "/api/notification/network-administration-inbox/{from}/{to}",
            "/api/notification/personal-inbox/{from}/{to}"
    })
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testFetchNotificationsFromInboxesAndInterval_Unauthorized(String url) throws Exception {
        Mockito.when(commonService.getAuthenticatedUser()).thenReturn(null);
        Mockito.when(entityNotificationService.findAllNewByInbox(Mockito.eq(Inbox.NETWORK), Mockito.any()))
                .thenReturn(Set.of());

        LocalDateTime from = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2024, 12, 31, 23, 59);

        Mockito
                .when(entityNotificationService.fetchInboxesBetween(from, to))
                .thenReturn(Set.of());

        mockMvc
                .perform(MockMvcRequestBuilders
                        .get(url, from, to))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/notification/network-inbox/{from}/{to}",
            "/api/notification/network-administration-inbox/{from}/{to}",
            "/api/notification/personal-inbox/{from}/{to}"
    })
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testFetchNotificationsFromInboxesAndInterval_Forbidden(String url) throws Exception {
        Userx mockUser = new Userx();
        mockUser.setRoles(Set.of());
        mockUser.setLastCheckedNotifications(LocalDateTime.now().minusDays(1));

        Mockito.when(commonService.getAuthenticatedUser()).thenReturn(mockUser);
        Mockito.when(entityNotificationService.findAllNewByInbox(Mockito.eq(Inbox.NETWORK), Mockito.any()))
                .thenReturn(Set.of());

        LocalDateTime from = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2024, 12, 31, 23, 59);

        Mockito
                .when(entityNotificationService.fetchInboxesBetween(from, to))
                .thenReturn(Set.of());

        mockMvc
                .perform(MockMvcRequestBuilders
                        .get(url, from, to))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/notification/network-inbox/{from}/{to}",
            "/api/notification/network-administration-inbox/{from}/{to}",
            "/api/notification/personal-inbox/{from}/{to}"
    })
    @WithMockUser(username = "admin", authorities = {"SYSTEM_ADMIN"})
    public void testFetchNotificationsFromInboxesAndInterval_BadRequest(String url) throws Exception {
        Userx mockUser = new Userx();
        mockUser.setRoles(Set.of(UserxRole.SYSTEM_ADMIN));
        mockUser.setLastCheckedNotifications(null);

        Mockito.when(commonService.getAuthenticatedUser()).thenReturn(mockUser);
        Mockito.when(entityNotificationService.findAllNewByInbox(Mockito.eq(Inbox.NETWORK), Mockito.any()))
                .thenReturn(Set.of());

        LocalDateTime from = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2024, 12, 31, 23, 59);

        Mockito
                .when(entityNotificationService.fetchInboxesBetween(from, to))
                .thenReturn(Set.of());

        mockMvc
                .perform(MockMvcRequestBuilders
                        .get(url, from, to))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/notification/network-inbox/{from}/{to}",
            "/api/notification/network-administration-inbox/{from}/{to}",
            "/api/notification/personal-inbox/{from}/{to}"
    })
    @WithMockUser(username = "admin", authorities = {"NET_USER"})
    public void testFetchNotificationsFromInboxesAndInterval_NetUser(String url) throws Exception {
        Userx mockUser = new Userx();
        mockUser.setRoles(Set.of(UserxRole.NET_USER));
        mockUser.setLastCheckedNotifications(null);

        Mockito.when(commonService.getAuthenticatedUser()).thenReturn(mockUser);
        Mockito.when(entityNotificationService.findAllNewByInbox(Mockito.eq(Inbox.NETWORK), Mockito.any()))
                .thenReturn(Set.of());

        LocalDateTime from = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2024, 12, 31, 23, 59);

        Mockito
                .when(entityNotificationService.fetchInboxesBetween(from, to))
                .thenReturn(Set.of());

        mockMvc
                .perform(MockMvcRequestBuilders
                        .get(url, from, to))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

}
