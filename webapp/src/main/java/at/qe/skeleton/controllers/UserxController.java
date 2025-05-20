package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.UserxDTO;
import at.qe.skeleton.mappers.UserxMapper;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.services.UserxService;

import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Userx endpoints exposed by the server.
 *
 * This class is part of the skeleton project provided for students of the
* course "Software Engineering" offered by Innsbruck University.
 */
@RestController
@RequestMapping("/api/users")
public class UserxController {
 
    private final UserxMapper userMapper;
    private final UserxService userService;

    @Autowired
    public UserxController(UserxMapper userMapper, UserxService userService) {
        this.userMapper = userMapper;
        this.userService = userService;
    }

    /**
     * Get the currently authenticated user.
     *
     * @return ResponseEntity containing the UserxDTO of the authenticated user.
     */
    @Operation(summary = "Get current user",
            description = "Get the currently authenticated user.")
    @ApiResponse(responseCode = "200", description = "The currently authenticated user.")
    @ApiResponse(responseCode = "401", description = "User not authenticated.")
    @ApiResponse(responseCode = "403", description = "User not authorized.")
    @GetMapping("/me")
    public ResponseEntity<UserxDTO> getCurrentUser() {
        Userx authenticatedUser = userService.getAuthenticatedUser();
        return ResponseEntity.ok(userMapper.mapTo(authenticatedUser));
    }

    /**
     * Check if the user is authenticated.
     *
     * @param userDetails UserDetails object injected by Spring Security representing the authenticated user.
     * @return ResponseEntity with authentication status message.
     */
    @Operation(summary = "Check if user is authenticated",
            description = "Check if the user is authenticated.")
    @GetMapping("/authenticated")
    public ResponseEntity<String> isAuthenticated(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(401).body("User not authenticated");
        }
        return ResponseEntity.ok("User is authenticated: " + userDetails.getUsername());
    }

    /**
     * Get all users associated with a given network ID.
     *
     * @param id the ID of the network to fetch users from.
     * @return ResponseEntity containing a set of UserxDTOs for users in the specified network.
     */
    @Operation(summary = "Get Users by Network", description = "Get all Users by a Networks id.")
    @ApiResponse(responseCode = "200", description = "Users returned.")
    @ApiResponse(responseCode = "401", description = "User not authenticated.")
    @ApiResponse(responseCode = "403", description = "User not authorized.")
    @ApiResponse(responseCode = "404", description = "Network not found.")
    @ApiResponse(responseCode = "400", description = "Bad Request")
    @GetMapping("/network/{id}")
    public ResponseEntity<Set<UserxDTO>> getUserByNetworkId(
            @Parameter(name = "id", description = "The id of the Network to get its users from.")
            @PathVariable Long id) {
        return ResponseEntity
                .ok(userService.getAllUsersByNetwork(id).stream()
                        .map(userMapper::mapTo)
                        .collect(Collectors.toSet()));
    }
}
