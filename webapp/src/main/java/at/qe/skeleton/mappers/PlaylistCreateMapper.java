package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.PlaylistCreateDTO;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.SongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class PlaylistCreateMapper implements DTOMapper<Playlist, PlaylistCreateDTO> {
    private final CommonService commonService;


    @Autowired
    public PlaylistCreateMapper(CommonService commonService) {
        this.commonService = commonService;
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
        Playlist entity = new Playlist();
        entity.getSongs().clear();
        entity.getSongs().addAll(
                dto.songs().stream()
                        .map(commonService::loadSong)
                        .collect(Collectors.toSet())
        );
        entity.setTitle(dto.title());
        entity.setVisibility(dto.playlistVisibility());
        return entity;
    }
}
