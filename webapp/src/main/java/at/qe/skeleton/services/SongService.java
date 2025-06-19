package at.qe.skeleton.services;

import at.qe.skeleton.exceptions.CouldNotDeleteEntityException;
import at.qe.skeleton.exceptions.Mp3FileException;
import at.qe.skeleton.model.*;
import at.qe.skeleton.repositories.PlaylistRepository;
import at.qe.skeleton.repositories.SongRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Service class for managing {@link Song} entities.
 * Provides functionality to retrieve songs from the database.
 */
@Service
public class SongService{

    private final PlaylistRepository playlistRepository;
    private final PlaylistService playlistService;
    @Value("${mp3Path}")
    private String mp3Path;

    private final SongRepository songRepository;
    private final CommonService commonService;

    @Autowired
    public SongService(SongRepository songRepository, CommonService commonService, PlaylistRepository playlistRepository, PlaylistService playlistService) {
        this.songRepository = songRepository;
        this.commonService = commonService;
        this.playlistRepository = playlistRepository;
        this.playlistService = playlistService;
    }

    /**
     * Retrieves all songs stored in the database.
     *
     * @return a set of all songs.
     */
    public Set<Song> getAllSongs() {
        return Set.copyOf(songRepository.findAll());
    }

    public Song saveSong(Song song, byte[] songData) {
        if(song.isNew()){
            commonService.authorizeCreateOperation(song);
            if(song.getArtist() == null || song.getArtist().isEmpty()){
                throw new IllegalArgumentException("Song must have an artist and Title");
            }
            Song savedSong = songRepository.save(song);
            String songPath = mp3Path + savedSong.getId()+ ".mp3";
            try{
                Path path = Paths.get(songPath);
                if(Files.exists(path)){
                    Files.delete(path);
                }
                Files.write(path, songData, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
                try{
                    Set<PosixFilePermission> permissions = PosixFilePermissions.fromString("rwxrwxrwx");
                    Files.setPosixFilePermissions(path, permissions);
                }
                catch (UnsupportedOperationException windowsIgnored){}
                savedSong.setSongDataPath(songPath);
                return songRepository.save(savedSong);
            }
            catch (IOException e){
                songRepository.delete(song);
                throw new Mp3FileException(e.getMessage());
            }
        }
        else{
            throw new IllegalArgumentException("Songs cannot be updated");
        }
    }

    public void deleteSong(Song song) {
        if(song.isNew()){
            throw new IllegalArgumentException("Song has no Id");
        }
        Song savedSong = commonService.loadSong(song.getId(), AccessControlOperation.DELETE);
        List<Playlist> playlists = playlistRepository.findAllBySongsContains(savedSong);
        playlists.forEach(playlist -> {
            playlist.getSongs().remove(song);
            song.getPlaylists().remove(playlist);
            if(playlist.getSongs().isEmpty()){
                try{
                    playlistService.deletePlaylist(playlist);
                }
                catch (CouldNotDeleteEntityException e){
                    playlist.getSongs().add(song);
                    playlistRepository.save(playlist);
                    song.getPlaylists().add(playlist);
                    songRepository.save(song);
                    throw new CouldNotDeleteEntityException("Could not delete Song because it would delete the following playlist: " + e.getMessage());
                }
            }
            else
            {
                playlistService.savePlaylist(playlist);
            }
        });
        song.setPlaylists(new HashSet<>());
        songRepository.save(song);
        if(Files.exists(Paths.get(savedSong.getSongDataPath()))) {
            try{
                Files.delete(Paths.get(savedSong.getSongDataPath()));
            }
            catch (IOException e){
                throw new Mp3FileException(e.getMessage());
            }
        }
        songRepository.delete(song);
    }
}