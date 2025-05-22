package at.qe.skeleton.dataloader;

import at.qe.skeleton.model.Song;
import at.qe.skeleton.monitors.logger.LogService;
import at.qe.skeleton.repositories.SongRepository;
import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.audio.AudioHeader;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

@Component
public class Mp3DataLoader implements CommandLineRunner {

    private final SongRepository songRepository;
    private final LogService logService;

    public Mp3DataLoader(SongRepository songRepository, LogService logService) {
        this.songRepository = songRepository;
        this.logService = logService;
    }

    @Override
    public void run(String... args) throws Exception {
        Path songsDir = Paths.get("songs");

        if (!Files.exists(songsDir) || !Files.isDirectory(songsDir)) {
            System.out.println("No 'songs' directory found. Skipping MP3 load.");
            return;
        }

        try (Stream<Path> files = Files.list(songsDir)) {
            files.filter(p -> p.toString().toLowerCase().endsWith(".mp3"))
                    .forEach(this::loadAndSaveSong);
        }
    }

    private void loadAndSaveSong(Path filePath) {
        try {
            byte[] mp3Bytes = Files.readAllBytes(filePath);

            AudioFile audioFile = AudioFileIO.read(filePath.toFile());
            AudioHeader audioHeader = audioFile.getAudioHeader();
            int lengthInSeconds = audioHeader.getTrackLength();

            String fileName = filePath.getFileName().toString();
            String title = fileName.replace(".mp3", "");

            Song song = new Song();
            song.setTitle(title);
            song.setArtist("Splice.com");
            song.setSongData(mp3Bytes);
            song.setSeconds(lengthInSeconds);

            songRepository.save(song);
            System.out.println("Saved: " + title);
        } catch (Exception e) {
            logService.log("Unable to load song: " + filePath);
        }
    }
}
