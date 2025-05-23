package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.SongCreateDTO;
import at.qe.skeleton.dtos.SongDTO;
import at.qe.skeleton.mappers.SongCreateMapper;
import at.qe.skeleton.mappers.SongMapper;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.SongService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * REST controller for managing Songs.
 * Provides endpoints to retrieve all songs available in the system.
 */
@Tag(name = "Song Controller")
@RestController
@RequestMapping("/api/song")
public class SongController {
    private final SongService songService;

    private final SongMapper songMapper;
    private final SongCreateMapper songCreateMapper;
    private final CommonService commonService;

    @Autowired
    public SongController(SongService songService, SongMapper songMapper, SongCreateMapper songCreateMapper, CommonService commonService) {
        this.songService = songService;
        this.songMapper = songMapper;
        this.songCreateMapper = songCreateMapper;
        this.commonService = commonService;
    }

    /**
     * Retrieves all existing songs.
     *
     * @return ResponseEntity containing a set of SongDTOs representing all songs.
     */
    @Operation(summary = "Get all Songs", description = "Get all existing Songs.")
    @ApiResponse(responseCode = "200", description = "Songs returned.")
    @ApiResponse(responseCode = "400", description = "Bad Request.")
    @GetMapping("")
    public ResponseEntity<Set<SongDTO>> getAllSongs(){
        return ResponseEntity
                .ok()
                .body(songService.getAllSongs().stream()
                        .map(songMapper::mapTo)
                        .collect(Collectors.toSet()));
    }

    @Operation(summary = "Create a new Song", description = "Create a new Song, Song needs Title and Artist")
    @ApiResponse(responseCode = "200", description = "Song created successfully")
    @ApiResponse(responseCode = "403", description = "User is not allowed to create this Song")
    @ApiResponse(responseCode = "500", description = "Possible issues while saving the songData")
    @PostMapping("")
    public ResponseEntity<?> createSong(
            @RequestPart("metadata") SongCreateDTO songCreateDTO,
            @RequestPart("file") MultipartFile file){

        try{
            byte[] songData = file.getBytes();
            return ResponseEntity.ok(songMapper.mapTo(songService.saveSong(songCreateMapper.mapFrom(songCreateDTO), songData)));
        }
        catch(IOException e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage() + "File path: ");
        }
    }

    @Operation(summary = "Delete a Song", description = "Delete a song by its id")
    @ApiResponse(responseCode = "200", description = "Song deleted successfully")
    @ApiResponse(responseCode = "403", description = "User is not allowed to delete this Song")
    @ApiResponse(responseCode = "404", description = "Song with provided id was not found")
    @ApiResponse(responseCode = "500", description = "Possible issues while deleting the songData")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSong(@Parameter(description = "Id of the Song to delete") @PathVariable Long id){
        try{
            songService.deleteSong(commonService.loadSong(id));
            return ResponseEntity.ok().build();
        }
        catch (IOException e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}