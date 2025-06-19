package at.qe.skeleton.model;

import at.qe.skeleton.exceptions.UnknownException;
import at.qe.skeleton.monitors.logger.Loggable;
import org.springframework.data.domain.Persistable;

import java.io.Serializable;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Abstract base class for all Groove-Trail-System hardware devices.
 *
 * Provides unique identity for all devices.
 */
public abstract class GrooveTrailDevice  implements Serializable, Persistable<Long>, Loggable, AccessControl {

    /**
     * Generates a 64-bit hash from a string using SHA-256.
     *
     * @param input the input string to hash
     * @return a long value derived from the first 8 bytes of the SHA-256 digest
     */
    protected long generateHashedId(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(input.getBytes());
            long result = 0;
            for (int i = 0; i < 8; i++) {
                result = (result << 8) | (hashBytes[i] & 0xFF);
            }
            return (Math.abs(result) / 10000) % 10000;
        } catch (NoSuchAlgorithmException e) {
            throw new UnknownException("HashAlgorithm not found");
        }
    }
}
