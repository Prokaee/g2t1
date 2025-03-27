package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

public record RaspberryPiCreateDTO(
        @Schema(description = "Id of the assigned cluster")
        Long cluster
) {
}
