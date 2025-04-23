package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.SongDTO;
import at.qe.skeleton.model.Playlist;
import at.qe.skeleton.model.Song;
import at.qe.skeleton.services.CommonService;
import at.qe.skeleton.services.PlaylistService;
import at.qe.skeleton.services.SongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
                entity.getPlaylists().stream().map(Playlist::getId).collect(Collectors.toSet()),
                entity.getTitle(),
                entity.getArtist(),
                entity.getSeconds()
        );
    }

    @Override
    public Song mapFrom(SongDTO dto) {
        if (dto == null) {
            return null;
        }
        Song song = new Song();
        if (dto.id() != null) {
            song = commonService.loadSong(dto.id());
        }
        song.setTitle(dto.title());
        song.setArtist(dto.artist());
        song.getPlaylists().clear();
        song.getPlaylists().addAll(
                dto.playlists().stream().map(commonService::loadPlaylist).collect(Collectors.toSet())
        );
        song.setSeconds(dto.duration());
        return song;
    }
}
