package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.PlaylistCreateDTO;
import at.qe.skeleton.dtos.PlaylistDTO;
import at.qe.skeleton.model.PlaylistVisibility;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;

@Tag(name = "Playlist Controller")
@RestController
@RequestMapping("/api/playlist")
public class PlaylistController {

    @Operation(summary = "Get all Playlists", description = "Query all existing Playlists.")
    @ApiResponse(responseCode = "200", description = "All playlists returned.")
    @ApiResponse(responseCode = "404", description = "No Playlists found.")
    @GetMapping("")
    public ResponseEntity<Collection<PlaylistDTO>> getAllPlaylists() {
        return ResponseEntity.ok(List.of(new PlaylistDTO(5000L, null, null, "Hello World!", PlaylistVisibility.PUBLIC)));
    }

    @Operation(summary = "Get a Playlist", description = "Get a Playlist by id.")
    @ApiResponse(responseCode = "200", description = "Playlist found.")
    @ApiResponse(responseCode = "404", description = "No Playlist found.")
    @GetMapping("/{id}")
    public ResponseEntity<PlaylistDTO> getPlaylist(
            @Parameter(name = "id", description = "The id of the Playlist to get.") @PathVariable Long id) {
        return ResponseEntity.ok(new PlaylistDTO(id, null, null, "Hello World!", PlaylistVisibility.PUBLIC));
    }

    @Operation(summary = "Create Playlist", description = "Create a new Playlist.")
    @ApiResponse(responseCode = "201", description = "Playlist created.")
    @ApiResponse(responseCode = "409", description = "Playlist already exists.")
    @PostMapping("")
    public ResponseEntity<PlaylistDTO> createPlaylist(@Valid @RequestBody PlaylistCreateDTO playlistDTO) {
        return ResponseEntity.ok(new PlaylistDTO(5000L, null, null, "Hello World!", PlaylistVisibility.PUBLIC));
    }

    @Operation(summary = "Update Playlist", description = "Update a Playlist by id.")
    @ApiResponse(responseCode = "200", description = "Playlist updated.")
    @ApiResponse(responseCode = "404", description = "Playlist not found.")
    @PatchMapping("/{id}")
    public ResponseEntity<PlaylistDTO> updatePlaylist(
            @Parameter(name = "id", description = "The id of the Playlist to be updated.")
            @PathVariable Long id,
            @RequestBody PlaylistDTO playlist) {
        return ResponseEntity.ok(new PlaylistDTO(5000L, null, null, "Hello World!", PlaylistVisibility.PUBLIC));
    }

    @Operation(summary = "Delete Playlist", description = "Delete a Playlist by id.")
    @ApiResponse(responseCode = "204", description = "Playlist deleted.")
    @ApiResponse(responseCode = "404", description = "Playlist not found.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlaylist(
            @Parameter(name = "id", description = "The id of the Playlist to be updated.") @PathVariable
            Long id) {
        return ResponseEntity.noContent().build();
    }
}
