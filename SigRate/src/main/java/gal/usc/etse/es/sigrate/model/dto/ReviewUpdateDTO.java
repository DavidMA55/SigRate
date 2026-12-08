package gal.usc.etse.es.sigrate.model.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record ReviewUpdateDTO(@Min(1) @Max(5) int rating,
                              @Min(1) @Max(5) Integer difficulty,
                              @Min(1) @Max(5) Integer workload,
                              @Size(max = 500) String text) {}