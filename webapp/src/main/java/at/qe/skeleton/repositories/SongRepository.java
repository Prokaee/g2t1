package at.qe.skeleton.repositories;

import at.qe.skeleton.model.Song;
import org.springframework.data.repository.CrudRepository;

public interface SongRepository extends AbstractRepository<Song, Long> {

}
