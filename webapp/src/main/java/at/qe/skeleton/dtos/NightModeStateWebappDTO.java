package at.qe.skeleton.dtos;

import java.util.Map;

public record NightModeStateWebappDTO(
        Boolean isNightModeActive,
        Map<Long, String> errors
) {
}
