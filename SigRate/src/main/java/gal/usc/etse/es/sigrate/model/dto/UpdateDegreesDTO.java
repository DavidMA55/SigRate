package gal.usc.etse.es.sigrate.model.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.Set;

public record UpdateDegreesDTO(@NotEmpty Set<Integer> degreeIds) {}