package at.qe.skeleton.controllers.notificationControllers;

import at.qe.skeleton.dtos.EntityNotificationDTO;
import at.qe.skeleton.mappers.EntityNotificationMapper;
import at.qe.skeleton.services.notificationServices.EntityNotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;
import java.util.stream.Collectors;

@Tag(name = "Notification Controller")
@RestController
@RequestMapping("/api/notification")
public class EntityNotificationController {
    private final EntityNotificationService entityNotificationService;
    private final EntityNotificationMapper entityNotificationMapper;

    public EntityNotificationController(EntityNotificationService entityNotificationService, EntityNotificationMapper entityNotificationMapper, EntityNotificationMapper entityNotificationMapper1) {
        this.entityNotificationService = entityNotificationService;
        this.entityNotificationMapper = entityNotificationMapper1;
    }

    @Operation(summary = "Fetch the newest Notifications", description = "Fetch the newest Notifications for authenticated User.")
    @ApiResponse(responseCode = "200", description = "Notifications returned.")
    @PatchMapping("/all-inboxes/new")
    public ResponseEntity<Set<EntityNotificationDTO>> fetchNewNotifications() {
       return ResponseEntity.ok(entityNotificationService.fetchNewInboxes().stream()
               .map(entityNotificationMapper::mapTo)
               .collect(Collectors.toSet()));
    }
}
