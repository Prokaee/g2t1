package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.SongDTO;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Song;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.SongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class SongMapper implements DTOMapper<Song, SongDTO> {
    private final SongService songService;
    private final PlaylistService playlistService;

    @Autowired
    public SongMapper(SongService songService, PlaylistService playlistService) {
        this.songService = songService;
        this.playlistService = playlistService;
    }

    @Override
    public SongDTO mapTo(Song entity) {
        if (entity == null) {
            return null;
        }
        return new SongDTO(
                entity.getId(),
                entity.getPlaylists().stream().map(Playlist::getId).collect(Collectors.toSet()),
                entity.getTitle(),
                entity.getArtist()
        );
    }

    @Override
    public Song mapFrom(SongDTO dto) {
        if (dto == null) {
            return null;
        }
        Song song = new Song();
        if (dto.id() != null) {
            song = songService.loadSong(dto.id());
        }
        song.setTitle(dto.title());
        song.setArtist(dto.artist());
        song.setPlaylists(dto.playlists().stream().map(playlistService::loadPlaylist).collect(Collectors.toSet()));
        return song;
    }
}
