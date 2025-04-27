package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.SongDTO;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Song;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.LoadType;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.SongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SongMapper implements DTOMapper<Song, SongDTO> {
    private final CommonService commonService;

    @Autowired
    public SongMapper(CommonService commonService) {
        this.commonService = commonService;
    }

    @Override
    public SongDTO mapTo(Song entity) {
        if (entity == null) {
            return null;
        }
        return new SongDTO(
                entity.getId(),
                entity.getPlaylists() != null
                        ? entity.getPlaylists().stream().map(Playlist::getId).collect(Collectors.toSet())
                        : Set.of(),
                entity.getTitle(),
                entity.getArtist(),
                entity.getSeconds()
        );
    }

    @Override
    public Song mapFrom(SongDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("SongDTO cannot be null");
        }
        if (dto.id() == null) {
            throw new IllegalArgumentException("SongDTO.id cannot be null");
        }

        Function<Long, Song> songLoader = commonService::loadSong;
        Song song = (Song) commonService.loadSafe(songLoader, dto.id(), LoadType.STRICT, Song.class);

        song.setTitle(dto.title());
        song.setArtist(dto.artist());
        song.setSeconds(dto.duration());

        Function<Long, Playlist> playlistLoader = commonService::loadPlaylist;
        song.getPlaylists().clear();
        /*
            TODO:   after .map(), check if there are any null values and call a warning method (Logging extension Feature)
                    Catch Method using AOP.
        */
        song.getPlaylists().addAll(
                dto.playlists().stream()
                        .map(p -> (Playlist) commonService.loadSafe(playlistLoader, p))
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet())
        );

        return song;
    }
}
