package gal.usc.etse.es.sigrate.model.dto;

import gal.usc.etse.es.sigrate.model.Enrollment;
import gal.usc.etse.es.sigrate.model.Signature;
import jakarta.validation.constraints.NotBlank;

public record EnrollmentRequestDTO(@NotBlank String signatureId,
                                   @NotBlank String academicYear) {}

