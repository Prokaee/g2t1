package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.PlaylistDTO;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Song;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.LoadType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * Mapping between PlaylistDTO and Playlist.
 */
@Service
public class PlaylistMapper implements DTOMapper<Playlist, PlaylistDTO> {
    private final CommonService commonService;

    @Autowired
    public PlaylistMapper(CommonService commonService) {
        this.commonService = commonService;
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
        if (dto.id() == null) {
            throw new IllegalArgumentException("PlaylistDTO.id cannot be null");
        }
        Playlist entity = commonService.loadPlaylist(dto.id());
        Function<Long, Song> songLoader = commonService::loadSong;
        entity.getSongs().clear();
        entity.getSongs().addAll(
                dto.Songs().stream()
                        .map(song -> (Song) commonService.loadSafe(songLoader, song, LoadType.RELAXED, Song.class))
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet())
        );
        entity.setTitle(dto.title());
        entity.setVisibility(dto.playlistVisibility());
        return entity;
    }
}
