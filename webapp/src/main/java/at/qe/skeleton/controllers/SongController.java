package at.qe.skeleton.controllers;

import at.qe.skeleton.model.Song;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.SongService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayInputStream;

@Tag(name = "Song Controller")
@RestController
@RequestMapping("/api/song")
public class SongController {
    private final SongService songService;

    private final CommonService commonService;

    @Autowired
    public SongController(SongService songService, CommonService commonService) {
        this.songService = songService;
        this.commonService = commonService;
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