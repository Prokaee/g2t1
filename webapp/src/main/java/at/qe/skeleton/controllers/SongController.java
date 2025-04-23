package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.SongDTO;
import at.qe.skeleton.mappers.SongMapper;
import at.qe.skeleton.services.SongService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;
import java.util.stream.Collectors;

@Tag(name = "Song Controller")
@RestController
@RequestMapping("/api/song")
public class SongController {
    private final SongService songService;

    private final SongMapper songMapper;

    @Autowired
    public SongController(SongService songService, SongMapper songMapper) {
        this.songService = songService;
        this.songMapper = songMapper;
    }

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
}