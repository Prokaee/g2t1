package at.qe.skeleton.services;

import at.qe.skeleton.model.Song;
import at.qe.skeleton.repositories.SongRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Set;

@Service
public class SongService {
    private final SongRepository songRepository;

    @Autowired
    public SongService(SongRepository songRepository) {
        this.songRepository = songRepository;
    }
    
    public Set<Song> getAllSongs() {
        return Set.copyOf(songRepository.findAll());
    }
}