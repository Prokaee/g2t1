package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.PlaylistDTO;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Song;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.SongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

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
        Playlist entity = new Playlist();
        if (dto.id() != null) {
            entity = commonService.loadPlaylist(dto.id());
        }
        entity.getSongs().clear();
        entity.getSongs().addAll(
                dto.Songs().stream()
                        .map(commonService::loadSong)
                        .collect(Collectors.toSet())
        );
        entity.setTitle(dto.title());
        entity.setVisibility(dto.playlistVisibility());
        return entity;
    }
}
