package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.PlaylistCreateDTO;
import at.qe.skeleton.dtos.PlaylistDTO;
import at.qe.skeleton.mappers.PlaylistCreateMapper;
import at.qe.skeleton.mappers.PlaylistMapper;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.PlaylistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.stream.Collectors;

@Tag(name = "Playlist Controller")
@RestController
@RequestMapping("/api/playlist")
public class PlaylistController {

    private final PlaylistMapper playlistMapper;
    private final PlaylistCreateMapper playlistCreateMapper;
    private final PlaylistService playlistService;
    private final CommonService commonService;

    @Autowired
    public PlaylistController(PlaylistMapper playlistMapper, PlaylistCreateMapper playlistCreateMapper, PlaylistService playlistService, CommonService commonService) {
        this.playlistMapper = playlistMapper;
        this.playlistCreateMapper = playlistCreateMapper;
        this.playlistService = playlistService;
        this.commonService = commonService;
    }

    @Operation(summary = "Get all Playlists", description = "Query all existing Playlists.")
    @ApiResponse(responseCode = "200", description = "All playlists returned.")
    @ApiResponse(responseCode = "404", description = "No Playlists found.")
    @ApiResponse(responseCode = "403", description = "User is not authenticated to load all playlists")
    @GetMapping("")
    public ResponseEntity<Collection<PlaylistDTO>> getAllPlaylists() {
        return ResponseEntity
                .ok(playlistService.getAllPlaylists().stream()
                        .map(playlistMapper::mapTo)
                        .collect(Collectors.toSet()));
    }

    @Operation(summary = "Get a Playlist", description = "Get a Playlist by id.")
    @ApiResponse(responseCode = "200", description = "Playlist found.")
    @ApiResponse(responseCode = "404", description = "No Playlist found.")
    @ApiResponse(responseCode = "403", description = "User is not authenticated to load this playlist")
    @GetMapping("/{id}")
    public ResponseEntity<PlaylistDTO> getPlaylist(
            @Parameter(name = "id", description = "The id of the Playlist to get.") @PathVariable Long id) {
        return ResponseEntity
                .ok(playlistMapper.mapTo(commonService.loadPlaylist(id)));
    }

    @Operation(summary = "Get all visible Playlist", description = "Get all visible Playlist for a user.")
    @ApiResponse(responseCode = "200", description = "Playlist returned successfully.")
    @GetMapping("/visible")
    public ResponseEntity<Collection<PlaylistDTO>> getVisiblePlaylists(){
        return ResponseEntity.ok(playlistService.getAllVisiblePlaylists().stream().map(playlistMapper::mapTo).toList());
    }

    @Operation(summary = "Create Playlist", description = "Create a new Playlist.")
    @ApiResponse(responseCode = "201", description = "Playlist created.")
    @PostMapping("")
    public ResponseEntity<PlaylistDTO> createPlaylist(@Valid @RequestBody PlaylistCreateDTO playlistDTO) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(playlistMapper.mapTo(playlistService.savePlaylist(playlistCreateMapper.mapFrom(playlistDTO))));
    }

    @Operation(summary = "Update Playlist", description = "Update a Playlist by id.")
    @ApiResponse(responseCode = "200", description = "Playlist updated.")
    @ApiResponse(responseCode = "404", description = "Playlist not found.")
    @ApiResponse(responseCode = "403", description = "User is not authenticated to update this playlist")
    @PatchMapping("/{id}")
    public ResponseEntity<PlaylistDTO> updatePlaylist(
            @Parameter(name = "id", description = "The id of the Playlist to be updated.")
            @PathVariable Long id,
            @RequestBody PlaylistDTO playlistDTO) {
        if (!id.equals(playlistDTO.id())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        return ResponseEntity.ok(playlistMapper.mapTo(playlistService.savePlaylist(playlistMapper.mapFrom(playlistDTO))));
    }

    @Operation(summary = "Get all saved Playlist", description = "Get all saved Playlist of a user.")
    @ApiResponse(responseCode = "200", description = "Returned all Playlists successfully.")
    @GetMapping("/collection")
    public ResponseEntity<Collection<PlaylistDTO>> getSavedPlaylistCollection() {
        return ResponseEntity.ok(playlistService.getSavedPlaylistsOfUser().stream().map(playlistMapper::mapTo).toList());
    }

    @Operation(summary = "Add a playlist to the Collection", description = "Add a playlist to the Collection of a user.")
    @ApiResponse(responseCode = "200", description = "Added Playlist successfully.")
    @ApiResponse(responseCode = "404", description = "Playlist was not found")
    @ApiResponse(responseCode = "403", description = "User is not authenticated to load this playlist")
    @PatchMapping("/collection/add/{id}")
    public ResponseEntity<Void> addPlaylistToCollection(
            @Parameter(description = "id of the playlist to add")
            @PathVariable Long id
    ){
        playlistService.addPlaylistToSavedCollection(commonService.loadPlaylist(id));
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Remove a playlist from the Collection", description = "Remove a playlist from the Collection of a user.")
    @ApiResponse(responseCode = "200", description = "Removed Playlist successfully.")
    @ApiResponse(responseCode = "404", description = "Playlist was not found")
    @ApiResponse(responseCode = "403", description = "User is not authenticated to load this playlist")
    @PatchMapping("/collection/remove/{id}")
    public ResponseEntity<Void> removePlaylistFromCollection(
            @Parameter(description = "id of the playlist to remove")
            @PathVariable Long id){
        playlistService.removePlaylistFromSavedCollection(commonService.loadPlaylist(id));
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Get all favored Playlist", description = "Get all favored Playlist of a user.")
    @ApiResponse(responseCode = "200", description = "Returned all Playlists successfully.")
    @GetMapping("/favor")
    public ResponseEntity<Collection<PlaylistDTO>> favorPlaylists(){
        return ResponseEntity.ok(playlistService.getAllFavorizedPlaylistsByUser().stream().map(playlistMapper::mapTo).toList());
    }

    @Operation(summary = "Favorize a Playlist", description = "Favorize a Playlist by id.")
    @ApiResponse(responseCode = "200", description = "Playlist favorized successfully")
    @ApiResponse(responseCode = "404", description = "Playlist was not found")
    @ApiResponse(responseCode = "403", description = "User is not authenticated to load this playlist")
    @PatchMapping("/favor/add/{id}")
    public ResponseEntity<Void> favorPlaylist(
            @Parameter(name = "id", description = "The id of the Playlist to be favorized")
            @PathVariable Long id) {
        playlistService.favorPlaylist(commonService.loadPlaylist(id));
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Disfavour a Playlist", description = "Disfavour a Playlist by id.")
    @ApiResponse(responseCode = "200", description = "Playlist disfavoured successfully")
    @ApiResponse(responseCode = "404", description = "Playlist was not found")
    @ApiResponse(responseCode = "403", description = "User is not authenticated to load this playlist")
    @PatchMapping("/favor/remove/{id}")
    public ResponseEntity<Void> disfavourPlaylist(
            @Parameter(name = "id", description = "The id of the Playlist to be favorized")
            @PathVariable Long id) {
        playlistService.disfavorPlaylist(commonService.loadPlaylist(id));
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Delete Playlist", description = "Delete a Playlist by id.")
    @ApiResponse(responseCode = "204", description = "Playlist deleted.")
    @ApiResponse(responseCode = "404", description = "Playlist not found.")
    @ApiResponse(responseCode = "403", description = "User is not authenticated to delete this playlist")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlaylist(
            @Parameter(name = "id", description = "The id of the Playlist to be updated.")
            @PathVariable Long id) {
        playlistService.deletePlaylist(commonService.loadPlaylist(id));
        return ResponseEntity.noContent().build();
    }
}
