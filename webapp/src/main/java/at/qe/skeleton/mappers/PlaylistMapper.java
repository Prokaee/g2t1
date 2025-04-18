package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.PlaylistDTO;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Song;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.SongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class PlaylistMapper implements DTOMapper<Playlist, PlaylistDTO> {
    private final PlaylistService playlistService;
    private final SongService songService;

    @Autowired
    public PlaylistMapper(PlaylistService playlistService, SongService songService) {
        this.playlistService = playlistService;
        this.songService = songService;
    }

    @Override
    public PlaylistDTO mapTo(Playlist entity) {
        if (entity == null) {
            return null;
        }
        return new PlaylistDTO(
                entity.getId(),
                entity.getCreatedBy().getId(),
                entity.getSongs().stream()
                        .map(Song::getId)
                        .collect(Collectors.toSet()),
                entity.getTitle(),
                entity.getVisibility()
        );
    }

    @Override
    public Playlist mapFrom(PlaylistDTO dto) {
        if (dto == null) {
            return null;
        }
        Playlist entity = new Playlist();
        if (dto.id() != null) {
            entity = playlistService.loadPlaylist(dto.id());
        }
        entity.setSongs(dto.Songs().stream()
                .map(songService::loadSong)
                .collect(Collectors.toSet()));
        entity.setTitle(dto.title());
        entity.setVisibility(dto.playlistVisibility());
        return entity;
    }
}
