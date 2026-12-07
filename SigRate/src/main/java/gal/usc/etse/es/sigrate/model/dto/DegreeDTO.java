package gal.usc.etse.es.sigrate.model.dto;

import gal.usc.etse.es.sigrate.model.Degree;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Titulación (grado) que agrupa asignaturas")
public record DegreeDTO(@Schema(description = "Identificador numérico del grado", example = "1")
                        int id,
                        @Schema(description = "Nombre del grado", example = "Grado en Ingeniería Informática")
                        String name) {
    public static DegreeDTO from(Degree degree) {
        return new DegreeDTO(degree.getId(), degree.getName());
    }
}