package at.qe.skeleton.services;

import at.qe.skeleton.model.AccessControl;
import at.qe.skeleton.model.Song;
import at.qe.skeleton.model.Userx;
import at.qe.skeleton.model.UserxRole;
import at.qe.skeleton.repositories.SongRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Set;

/**
 * Service class for managing {@link Song} entities.
 * Provides functionality to retrieve songs from the database.
 */
@Service
public class SongService{

    private static final String mp3Path = "/app/mp3_storage/";

    private final SongRepository songRepository;
    private final CommonService commonService;

    @Autowired
    public SongService(SongRepository songRepository, CommonService commonService) {
        this.songRepository = songRepository;
        this.commonService = commonService;
    }

    /**
     * Retrieves all songs stored in the database.
     *
     * @return a set of all songs.
     */
    public Set<Song> getAllSongs() {
        return Set.copyOf(songRepository.findAll());
    }

    public Song saveSong(Song song) throws IOException {
        if(song.isNew()){
            commonService.authorizeCreateOperation(song);
            if(song.getArtist() == null || song.getArtist().isEmpty()){
                throw new IllegalArgumentException("Song must have an artist and Title");
            }
            Path savePath = Paths.get(mp3Path + song.getTitle() + song.getArtist() + ".mp3");
            Files.write(savePath, song.getSongData(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            song.setSongData(null);
            return songRepository.save(song);
        }
        else{
            throw new IllegalArgumentException("Songs cannot be updated");
        }
    }

    public void deleteSong(Song song) throws IOException {
        if(song.isNew()){
            throw new IllegalArgumentException("Song has no Id");
        }
        Song savedSong = commonService.loadSong(song.getId(), AccessControlOperation.DELETE);
        if(Files.exists(Paths.get(savedSong.getSongDataPath()))) {
            Files.delete(Paths.get(savedSong.getSongDataPath()));
        }
        songRepository.delete(song);
    }
}