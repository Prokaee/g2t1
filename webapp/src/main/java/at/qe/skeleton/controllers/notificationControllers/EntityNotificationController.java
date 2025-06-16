package at.qe.skeleton.controllers.notificationControllers;

import at.qe.skeleton.dtos.EntityNotificationDTO;
import at.qe.skeleton.mappers.EntityNotificationMapper;
import at.qe.skeleton.model.Network;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.model.UserxRole;
import at.qe.skeleton.monitors.notifications.Inbox;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.notificationServices.EntityNotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * REST Controller for fetching EntityNotifications in the GrooveTrail system.
 * Provides endpoints to retrieve notifications from network-inbox,
 * network-administration-inbox and personal-inbox
 */
@Tag(name = "Notification Controller")
@RestController
@RequestMapping("/api/notification")
public class EntityNotificationController {
    private final EntityNotificationService entityNotificationService;
    private final EntityNotificationMapper entityNotificationMapper;
    private final CommonService commonService;

    public EntityNotificationController(EntityNotificationService entityNotificationService, EntityNotificationMapper entityNotificationMapper, CommonService commonService) {
        this.entityNotificationService = entityNotificationService;
        this.entityNotificationMapper = entityNotificationMapper;
        this.commonService = commonService;
    }

    /**
     * Fetch the newest notifications for the authenticated user.
     *
     * @return ResponseEntity containing a set of EntityNotificationDTO objects representing the newest notifications.
     */
    @Operation(summary = "Fetch the newest Notifications", description = "Fetch the newest Notifications for authenticated User.")
    @ApiResponse(responseCode = "200", description = "Notifications returned.")
    @GetMapping("/all-inboxes")
    public ResponseEntity<Set<EntityNotificationDTO>> fetchNewNotifications() {
       return ResponseEntity.ok(entityNotificationService.fetchNewInboxes().stream()
               .map(entityNotificationMapper::mapTo)
               .collect(Collectors.toSet()));
    }

    /**
     * Fetch notifications within a specified time interval for the authenticated user.
     *
     * @param from the start of the interval (ISO-8601 Timestamp)
     * @param to the end of the interval (ISO-8601 Timestamp)
     * @return ResponseEntity containing a set of EntityNotificationDTO objects for the specified interval.
     */
    @Operation(summary = "Fetch Notifications from an interval", description = "Fetch Notifications between an interval for authenticated User.")
    @ApiResponse(responseCode = "200", description = "Notifications returned.")
    @GetMapping("/all-inboxes/{from}/{to}")
    public ResponseEntity<Set<EntityNotificationDTO>> fetchNotificationsFromInterval(
            @Parameter(name = "from", description = "A Timestamp (ISO-8601 Standard) that defines the start of the interval.")
            @PathVariable LocalDateTime from,
            @Parameter(name = "to", description = "A Timestamp (ISO-8601 Standard) that defines the end of the interval.")
            @PathVariable LocalDateTime to) {
        return ResponseEntity.ok(entityNotificationService.fetchInboxesBetween(from, to).stream()
                .map(entityNotificationMapper::mapTo)
                .collect(Collectors.toSet()));
    }

    /**
     * Fetch all new notifications from the Network Inbox for the authenticated user.
     * Access control:
     * - SYSTEM_ADMIN can see all notifications
     * - Other users see notifications related to their networks
     *
     * @return ResponseEntity containing a set of EntityNotificationDTO objects representing new notifications,
     * or an appropriate HTTP error status if unauthorized or forbidden.
     */
    @Operation(summary = "Fetch new Notifications from NetworkInbox", description = "Fetch all new Notifications from NetworkInbox for authenticated User")
    @ApiResponse(responseCode = "200", description = "Notifications returned.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.")
    @ApiResponse(responseCode = "403", description = "Forbidden.")
    @ApiResponse(responseCode = "404", description = "Bad Request.")
    @GetMapping("/network-inbox")
    public ResponseEntity<Set<EntityNotificationDTO>> fetchNewNotificationsFromNetworkInbox() {
        Userx user = commonService.getAuthenticatedUser();
        if (user == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        Set<UserxRole> roles = user.getRoles();
        if (roles == null || roles.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(Set.of());
        }

        LocalDateTime lastChecked = user.getLastCheckedNotifications();
        if (lastChecked == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }

        if (roles.contains(UserxRole.SYSTEM_ADMIN)) {
            return ResponseEntity.ok(entityNotificationService.findAllNewByInbox(Inbox.NETWORK, lastChecked).stream()
                    .map(entityNotificationMapper::mapTo)
                    .collect(Collectors.toSet()));
        } else {
            Set<Long> keys = new HashSet<>(Set.of(-1L));
            keys.addAll(user.getNetworks().stream().map(Network::getId).collect(Collectors.toSet()));
            keys = keys.stream().filter(Objects::nonNull).collect(Collectors.toSet());

            return ResponseEntity.ok(entityNotificationService.findAllNewByInboxAndKey(Inbox.NETWORK, keys, lastChecked).stream()
                    .map(entityNotificationMapper::mapTo)
                    .collect(Collectors.toSet()));
        }
    }

    /**
     * Fetch all new notifications from the Network Administration Inbox for the authenticated user.
     * Access control:
     * - SYSTEM_ADMIN can see all notifications
     * - NET_ADMIN can see notifications related to their networks
     *
     * @return ResponseEntity containing a set of EntityNotificationDTO objects representing new notifications,
     * or an appropriate HTTP error status if unauthorized or forbidden.
     */
    @Operation(summary = "Fetch new Notifications from NetworkAdministrationInbox", description = "Fetch all new Notifications from NetworkAdministrationInbox for authenticated User")
    @ApiResponse(responseCode = "200", description = "Notifications returned.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.")
    @ApiResponse(responseCode = "403", description = "Forbidden.")
    @ApiResponse(responseCode = "404", description = "Bad Request.")
    @GetMapping("/network-administration-inbox")
    public ResponseEntity<Set<EntityNotificationDTO>> fetchNewNotificationsFromNetworkAdministrationInbox() {
        Userx user = commonService.getAuthenticatedUser();
        if (user == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        Set<UserxRole> roles = user.getRoles();
        if (roles == null || roles.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(Set.of());
        }

        LocalDateTime lastChecked = user.getLastCheckedNotifications();
        if (lastChecked == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }

        if (roles.contains(UserxRole.SYSTEM_ADMIN)) {
            return ResponseEntity.ok(entityNotificationService.findAllNewByInbox(Inbox.NETWORK_ADMINISTRATION, lastChecked).stream()
                    .map(entityNotificationMapper::mapTo)
                    .collect(Collectors.toSet()));
        } else if (roles.contains(UserxRole.NET_ADMIN)) {
            Set<Long> keys = new HashSet<>(Set.of(-1L));
            keys.addAll(user.getNetworks().stream().map(Network::getId).collect(Collectors.toSet()));
            keys = keys.stream().filter(Objects::nonNull).collect(Collectors.toSet());

            return ResponseEntity.ok(entityNotificationService.findAllNewByInboxAndKey(Inbox.NETWORK_ADMINISTRATION, keys, lastChecked).stream()
                    .map(entityNotificationMapper::mapTo)
                    .collect(Collectors.toSet()));
        }

        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    /**
     * Fetch all new notifications from the Personal Inbox for the authenticated user.
     *
     * @return ResponseEntity containing a set of EntityNotificationDTO objects representing new personal notifications,
     * or an appropriate HTTP error status if unauthorized.
     */
    @Operation(summary = "Fetch new Notifications from PersonalInbox", description = "Fetch all new Notifications from PersonalInbox for authenticated User")
    @ApiResponse(responseCode = "200", description = "Notifications returned.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.")
    @ApiResponse(responseCode = "403", description = "Forbidden.")
    @ApiResponse(responseCode = "404", description = "Bad Request.")
    @GetMapping("/personal-inbox")
    public ResponseEntity<Set<EntityNotificationDTO>> fetchNewNotificationsFromPersonalInbox() {
        Userx user = commonService.getAuthenticatedUser();
        if (user == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        LocalDateTime lastChecked = user.getLastCheckedNotifications();
        if (lastChecked == null) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }

        Set<Long> keys = new HashSet<>(Set.of(-1L));
        keys.add(user.getId());
        keys = keys.stream().filter(Objects::nonNull).collect(Collectors.toSet());

        return ResponseEntity.ok(entityNotificationService.findAllNewByInboxAndKey(Inbox.PERSONAL, keys, lastChecked).stream()
                    .map(entityNotificationMapper::mapTo)
                    .collect(Collectors.toSet()));

    }

    /**
     * Fetch notifications from the Network Inbox for the authenticated user within a specified interval.
     *
     * Access control:
     * - SYSTEM_ADMIN can see all notifications
     * - Other users see notifications related to their networks
     *
     * @param from the start of the interval (ISO-8601 Timestamp)
     * @param to the end of the interval (ISO-8601 Timestamp)
     * @return ResponseEntity containing a set of EntityNotificationDTO objects representing notifications for the interval,
     * or an appropriate HTTP error status if unauthorized or forbidden.
     */
    @Operation(summary = "Fetch Notifications from NetworkInbox from Interval", description = "Fetch all Notifications from NetworkInbox from Interval for authenticated User")
    @ApiResponse(responseCode = "200", description = "Notifications returned.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.")
    @ApiResponse(responseCode = "403", description = "Forbidden.")
    @ApiResponse(responseCode = "404", description = "Bad Request.")
    @GetMapping("/network-inbox/{from}/{to}")
    public ResponseEntity<Set<EntityNotificationDTO>> fetchNotificationsFromNetworkInboxFromInterval(
            @Parameter(name = "from", description = "A Timestamp (ISO-8601 Standard) that defines the start of the interval.")
            @PathVariable LocalDateTime from,
            @Parameter(name = "to", description = "A Timestamp (ISO-8601 Standard) that defines the end of the interval.")
            @PathVariable LocalDateTime to
    ) {
        Userx user = commonService.getAuthenticatedUser();
        if (user == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        Set<UserxRole> roles = user.getRoles();
        if (roles == null || roles.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(Set.of());
        }

        if (user.getLastCheckedNotifications() == null) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .build();
        }

        if (roles.contains(UserxRole.SYSTEM_ADMIN)) {
            return ResponseEntity.ok(entityNotificationService.findAllByInboxAndTimestampBetween(Inbox.NETWORK, from, to).stream()
                    .map(entityNotificationMapper::mapTo)
                    .collect(Collectors.toSet()));
        } else {
            Set<Long> keys = new HashSet<>(Set.of(-1L));
            keys.addAll(user.getNetworks().stream().map(Network::getId).collect(Collectors.toSet()));
            keys = keys.stream().filter(Objects::nonNull).collect(Collectors.toSet());

            return ResponseEntity.ok(entityNotificationService.findAllByInboxAndKeyAndTimestampBetween(Inbox.NETWORK, keys, from, to).stream()
                    .map(entityNotificationMapper::mapTo)
                    .collect(Collectors.toSet()));
        }
    }

    /**
     * Fetch notifications from the Network Administration Inbox for the authenticated user within a specified interval.
     *
     * Access control:
     * - SYSTEM_ADMIN can see all notifications
     * - NET_ADMIN can see notifications related to their networks
     *
     * @param from the start of the interval (ISO-8601 Timestamp)
     * @param to the end of the interval (ISO-8601 Timestamp)
     * @return ResponseEntity containing a set of EntityNotificationDTO objects representing notifications for the interval,
     * or an appropriate HTTP error status if unauthorized or forbidden.
     */
    @Operation(summary = "Fetch Notifications from NetworkAdministrationInbox from Interavl", description = "Fetch all Notifications from NetworkAdministrationInbox from Interval for authenticated User")
    @ApiResponse(responseCode = "200", description = "Notifications returned.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.")
    @ApiResponse(responseCode = "403", description = "Forbidden.")
    @ApiResponse(responseCode = "404", description = "Bad Request.")
    @GetMapping("/network-administration-inbox/{from}/{to}")
    public ResponseEntity<Set<EntityNotificationDTO>> fetchNotificationsFromNetworkAdministrationInboxFromInterval(
            @Parameter(name = "from", description = "A Timestamp (ISO-8601 Standard) that defines the start of the interval.")
            @PathVariable LocalDateTime from,
            @Parameter(name = "to", description = "A Timestamp (ISO-8601 Standard) that defines the end of the interval.")
            @PathVariable LocalDateTime to
    ) {
        Userx user = commonService.getAuthenticatedUser();
        if (user == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        Set<UserxRole> roles = user.getRoles();
        if (roles == null || roles.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(Set.of());
        }

        if (user.getLastCheckedNotifications() == null) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .build();
        }
        if (roles.contains(UserxRole.SYSTEM_ADMIN)) {
            return ResponseEntity.ok(entityNotificationService.findAllByInboxAndTimestampBetween(Inbox.NETWORK_ADMINISTRATION, from, to).stream()
                    .map(entityNotificationMapper::mapTo)
                    .collect(Collectors.toSet()));
        } else if (roles.contains(UserxRole.NET_ADMIN)) {
            Set<Long> keys = new HashSet<>(Set.of(-1L));
            keys.addAll(user.getNetworks().stream().map(Network::getId).collect(Collectors.toSet()));
            keys = keys.stream().filter(Objects::nonNull).collect(Collectors.toSet());

            return ResponseEntity.ok(entityNotificationService.findAllByInboxAndKeyAndTimestampBetween(Inbox.NETWORK_ADMINISTRATION, keys, from, to).stream()
                    .map(entityNotificationMapper::mapTo)
                    .collect(Collectors.toSet()));
        }

        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    /**
     * Fetch notifications from the Personal Inbox for the authenticated user within a specified interval.
     *
     * @param from the start of the interval (ISO-8601 Timestamp)
     * @param to the end of the interval (ISO-8601 Timestamp)
     * @return ResponseEntity containing a set of EntityNotificationDTO objects representing personal notifications for the interval,
     * or an appropriate HTTP error status if unauthorized.
     */
    @Operation(summary = "Fetch Notifications from Interval from PersonalInbox", description = "Fetch all Notifications from Interval from PersonalInbox for authenticated User")
    @ApiResponse(responseCode = "200", description = "Notifications returned.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.")
    @ApiResponse(responseCode = "403", description = "Forbidden.")
    @ApiResponse(responseCode = "404", description = "Bad Request.")
    @GetMapping("/personal-inbox/{from}/{to}")
    public ResponseEntity<Set<EntityNotificationDTO>> fetchNotificationsFromPersonalInboxFromInterval(
            @Parameter(name = "from", description = "A Timestamp (ISO-8601 Standard) that defines the start of the interval.")
            @PathVariable LocalDateTime from,
            @Parameter(name = "to", description = "A Timestamp (ISO-8601 Standard) that defines the end of the interval.")
            @PathVariable LocalDateTime to
    ) {
        Userx user = commonService.getAuthenticatedUser();
        if (user == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        if (user.getRoles().isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .build();
        }

        if (user.getLastCheckedNotifications() == null) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .build();
        }

        Set<Long> keys = new HashSet<>(Set.of(-1L));
        keys.add(user.getId());
        keys = keys.stream().filter(Objects::nonNull).collect(Collectors.toSet());

        return ResponseEntity.ok(entityNotificationService.findAllByInboxAndKeyAndTimestampBetween(Inbox.PERSONAL, keys, from, to).stream()
                .map(entityNotificationMapper::mapTo)
                .collect(Collectors.toSet()));

    }

    /**
     * Check if there are any new notifications for the authenticated user without fetching them.
     *
     * @return ResponseEntity containing a Boolean value:
     *         - true if new notifications exist
     *         - false if no new notifications exist
     */
    @Operation(summary = "Check for new Notifications", description = "Check for new Notifications for authenticated User without fetching.")
    @ApiResponse(responseCode = "200", description = "Status returned. (true = exists new; false = not exists new)")
    @GetMapping("/all-inboxes/check-new")
    public ResponseEntity<Boolean> existNewNotifications() {
        return ResponseEntity.ok(entityNotificationService.existsNewNotification());
    }
}
