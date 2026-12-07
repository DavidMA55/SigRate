package  gal.usc.etse.es.sigrate.model.dto;

import gal.usc.etse.es.sigrate.model.Signature;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Asignatura perteneciente a un grado")
public record SignatureDTO(@Schema(description = "Código único de la asignatura", example = "PROG1")
                           String id,
                           @Schema(description = "Curso en el que se imparte", example = "1", minimum = "1", maximum = "6")
                           int year,
                           @Schema(description = "Id del grado al que pertenece (debe existir)", example = "1")
                           int degreeId) {
    public static SignatureDTO FromEntity(Signature signature) {
        return new SignatureDTO(signature.getId(), signature.getYear(), signature.getDegree().getId());
    }

    public static SignatureDTO from(Signature signature) {
        return new SignatureDTO(signature.getId(), signature.getYear(), signature.getDegree().getId());
    }
}