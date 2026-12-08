package gal.usc.etse.es.sigrate.model.dto;

import gal.usc.etse.es.sigrate.model.SubjectStatus;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Estado completo que se quiere dejar en una asignatura")
public record SubjectPreferenceRequestDTO(
        @Schema(description = "Marcar como favorita", example = "true")
        boolean favorite,
        @Schema(description = "PENDING, COMPLETED o null para ninguno", example = "COMPLETED", nullable = true)
        SubjectStatus status) {
}