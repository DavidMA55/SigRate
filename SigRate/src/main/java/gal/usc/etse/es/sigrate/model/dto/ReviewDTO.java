package gal.usc.etse.es.sigrate.model.dto;

import gal.usc.etse.es.sigrate.model.Review;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Reseña de una asignatura escrita por un usuario")
public record ReviewDTO(@Schema(description = "Id de la reseña", example = "12", accessMode = Schema.AccessMode.READ_ONLY)
                        Long id,
                        @Schema(description = "Id del autor (se toma de la sesión)", example = "3", accessMode = Schema.AccessMode.READ_ONLY)
                        Long userId,
                        @Schema(description = "Nombre de usuario del autor", example = "lucia", accessMode = Schema.AccessMode.READ_ONLY)
                        String username,
                        @Schema(description = "Código de la asignatura reseñada", example = "PROG1", accessMode = Schema.AccessMode.READ_ONLY)
                        String signatureId,
                        @Schema(description = "Nota de 1 a 5", example = "5", minimum = "1", maximum = "5")
                        int rating,
                        @Schema(description = "Dificultad de 1 a 5", example = "5", minimum = "1", maximum = "5")
                        Integer difficulty,
                        @Schema(description = "Carga de trabajo de 1 a 5", example = "5", minimum = "1", maximum = "5")
                        Integer workload,
                        @Schema(description = "Comentario opcional", example = "Muy buena asignatura, con prácticas útiles")
                        String text,
                        @Schema(description = "Fecha y hora de publicación", example = "2026-12-01T12:41:46", accessMode = Schema.AccessMode.READ_ONLY)
                        LocalDateTime date) {
    public static ReviewDTO from(Review review) {
        return new ReviewDTO(
                review.getId(),
                review.getUser().getId(),
                review.getUser().getUsername(),
                review.getSignature().getId(),
                review.getRating(),
                review.getDifficulty(),
                review.getWorkload(),
                review.getText(),
                review.getDate());
    }
}
