package at.qe.skeleton.mappers;

import at.qe.skeleton.dtos.SongCreateDTO;
import at.qe.skeleton.model.Song;
import org.springframework.stereotype.Service;

@Service
public class SongCreateMapper implements DTOMapper<Song, SongCreateDTO> {

    @Override
    public SongCreateDTO mapTo(Song song) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Song mapFrom(SongCreateDTO dto) {
        if(dto == null) {
            throw new IllegalArgumentException("Song DTO cannot be null.");
        }
        Song song = new Song();
        song.setTitle(dto.title());
        song.setArtist(dto.artist());
        song.setSeconds(dto.duration());
        song.setSongData(dto.songData());
        return song;
    }

}
