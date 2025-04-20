package at.qe.skeleton.services;

import at.qe.skeleton.model.Song;
import at.qe.skeleton.repositories.SongRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class SongService {
    private final SongRepository songRepository;

    private final CommonService commonService;

    @Autowired
    public SongService(SongRepository songRepository, CommonService commonService) {
        this.songRepository = songRepository;
        this.commonService = commonService;
    }

    public Set<Song> getAllSongs() {
        return Set.copyOf(songRepository.findAll());
    }
}