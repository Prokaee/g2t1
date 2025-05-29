package at.qe.skeleton.dtos;

import java.util.Map;

/**
 * Data Transfer Object (DTO) representing the night mode activation state for the web application.
 * <p>
 * This DTO contains the overall night mode active status and a map of errors related to individual
 * components or devices, identified by their IDs.
 *
 * @param isNightModeActive {@code true} if night mode is active; {@code false} otherwise.
 * @param errors            A map where keys are component or device IDs and values are corresponding error messages.
 */
public record NightModeStateWebappDTO(
        Boolean isNightModeActive,
        Map<Long, String> errors
) {
}
