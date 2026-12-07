package gal.usc.etse.es.sigrate.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import java.util.Set;

@Schema(description = "Nueva lista de grados del usuario")
public record UpdateDegreesDTO(@NotEmpty
                               @Schema(description = "Ids de los grados en los que estás matriculado (al menos uno)", example = "[1, 2]")
                               Set<Integer> degreeIds) {}