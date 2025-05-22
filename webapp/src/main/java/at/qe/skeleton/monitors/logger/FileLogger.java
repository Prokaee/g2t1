package at.qe.skeleton.monitors.logger;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Simple logger that writes log messages to a specified file.
 * <p>
 * Supports appending to the file or overwriting it depending on the configuration.
 * </p>
 */
@Getter
@Setter
@AllArgsConstructor
public class FileLogger {
    /**
     * Path to the log file where messages will be written.
     */
    private String logFilePath;

    /**
     * Flag indicating whether to append to the existing log file (true) or overwrite it (false).
     */
    private final boolean append;


    /**
     * Writes a log message to the file specified by {@link #logFilePath}.
     * <p>
     * If the file does not exist, it will be created. If {@code append} is true,
     * the message is added at the end of the file; otherwise, the file content is overwritten.
     * </p>
     *
     * @param message the log message to write
     */
    public void log(String message) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFilePath, append))) {
            writer.write(message);
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
