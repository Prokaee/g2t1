package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.PlaylistCreateDTO;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.services.SongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class PlaylistCreateMapper implements DTOMapper<Playlist, PlaylistCreateDTO> {
    private final SongService songService;


    @Autowired
    public PlaylistCreateMapper(SongService songService) {
        this.songService = songService;
    }

    @Override
    public PlaylistCreateDTO mapTo(Playlist entity) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Playlist mapFrom(PlaylistCreateDTO dto) {
        if (dto == null) {
            return null;
        }
        Playlist playlist = new Playlist();
        playlist.setSongs(dto.Songs().stream().map(songService::loadSong).collect(Collectors.toSet()));
        playlist.setTitle(dto.title());
        playlist.setVisibility(dto.playlistVisibility());
        return playlist;
    }
}
