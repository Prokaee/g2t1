package at.qe.skeleton.model;

import at.qe.skeleton.monitors.logger.Loggable;
import org.springframework.data.domain.Persistable;

import java.io.Serializable;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public abstract class GrooveTrailDevice extends AccessControl implements Serializable, Persistable<Long>, Loggable {

    protected long generateHashedId(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(input.getBytes());
            long result = 0;
            for (int i = 0; i < 8; i++) {
                result = (result << 8) | (hashBytes[i] & 0xFF); // Shift and combine bytes
            }
            return result;
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("HashAlgorithm not found", e);
        }
    }
}
