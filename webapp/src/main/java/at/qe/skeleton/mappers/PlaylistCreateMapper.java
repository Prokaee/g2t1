package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.PlaylistCreateDTO;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Song;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.LoadType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.function.Function;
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
            throw new IllegalArgumentException("PlaylistCreateDTO cannot be null.");
        }

        Playlist entity = new Playlist();

        Function<Long, Song> songLoader = commonService::loadSong;
        entity.getSongs().clear();
        /*
            TODO:   after .map(), check if there are any null values and call a warning method (Logging extension Feature)
                    Catch Method using AOP.
        */
        entity.getSongs().addAll(
                dto.songs().stream()
                        .map(song -> (Song) commonService.loadSafe(songLoader, song, LoadType.RELAXED, Song.class))
                        .collect(Collectors.toSet())
        );
        entity.setTitle(dto.title());
        entity.setVisibility(dto.playlistVisibility());
        return entity;
    }
}
