package at.qe.skeleton.logger;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
public class LogService {

    private final FileLogger infoLogger;
    private final FileLogger errorLogger;

    private String infoPathStr = Paths.get("info.log").toString();
    private String errorPathStr = Paths.get("error.log").toString();

    public LogService() {
        infoLogger = new FileLogger(infoPathStr, true);
        errorLogger = new FileLogger(errorPathStr, true);
    }

    public String updateInfoPath(String path) {
        Path infoPath = Paths.get(path).normalize();
        infoPathStr = infoPath.toString();
        infoLogger.log("Info log path updated: " + infoPathStr);
        infoLogger.setLogFilePath(infoPathStr);
        createLogDirectory(infoPath.getParent());
        return infoPathStr;
    }

    private void createLogDirectory(Path logDirectory) {
        if (!Files.exists(logDirectory)) {
            try {
                Files.createDirectory(logDirectory);
            } catch (IOException e) {
                System.err.println("Failed to create log directory: " + e.getMessage());
            }
        }
    }

    public String updateErrorPath(String path) {
        Path errorPath = Paths.get(path).normalize();
        errorPathStr = errorPath.toString();

        errorLogger.setLogFilePath(errorPathStr);
        createLogDirectory(errorPath.getParent());
        return errorPathStr;
    }

    public List<String> getLogs() {
        try {
            return (Files.readAllLines(Paths.get(infoLogger.getLogFilePath())));
        } catch (IOException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public void log(String message) {
        infoLogger.log(message);
    }

    public void info(String message) {
        infoLogger.log(message);
    }

    public void warn(String message) {
        errorLogger.log(message);
    }

    public void error(String message) {
        errorLogger.log(message);
    }

    public void fatal(String message) {
        errorLogger.log(message);
    }
}
