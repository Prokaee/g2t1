package at.qe.skeleton.controllers;

import at.qe.skeleton.dtos.SongDTO;
import at.qe.skeleton.mappers.SongMapper;
import at.qe.skeleton.model.Song;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.SongService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.util.Set;
import java.util.stream.Collectors;

@Tag(name = "Song Controller")
@RestController
@RequestMapping("/api/song")
public class SongController {
    private final SongService songService;

    private final CommonService commonService;
    private final SongMapper songMapper;

    @Autowired
    public SongController(SongService songService, CommonService commonService, SongMapper songMapper) {
        this.songService = songService;
        this.commonService = commonService;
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

    @GetMapping("/download/{id}")
    public ResponseEntity<InputStreamResource> download(@PathVariable("id") Long id) {
        Song song = commonService.loadSong(id);

        byte[] songData = song.getSongData();
        String filename = song.getTitle() + " - " + song.getArtist() + ".mp3";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(songData.length)
                .body(new InputStreamResource(new ByteArrayInputStream(songData)));
    }
}