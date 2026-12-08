package gal.usc.etse.es.sigrate.model.dto;

import gal.usc.etse.es.sigrate.model.Signature;
import gal.usc.etse.es.sigrate.model.SubjectPreference;
import gal.usc.etse.es.sigrate.model.SubjectStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Asignatura guardada por el usuario: si es favorita y su estado")
public record SubjectPreferenceDTO(
        @Schema(description = "Código de la asignatura", example = "PROG1")
        String signatureId,
        @Schema(description = "Curso de la asignatura", example = "1")
        int year,
        @Schema(description = "Id del grado de la asignatura", example = "1")
        int degreeId,
        @Schema(description = "Si está marcada como favorita", example = "true")
        boolean favorite,
        @Schema(description = "PENDING (quiero cursarla), COMPLETED (cursada) o null", example = "COMPLETED", nullable = true)
        SubjectStatus status,
        @Schema(description = "Cuándo se añadió a la lista", example = "2026-12-08T10:15:00")
        LocalDateTime addedAt) {

    public static SubjectPreferenceDTO from(SubjectPreference p) {
        Signature s = p.getSignature();
        return new SubjectPreferenceDTO(s.getId(), s.getYear(), s.getDegree().getId(),
                p.isFavorite(), p.getStatus(), p.getAddedAt());
    }
}