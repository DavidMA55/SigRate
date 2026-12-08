package gal.usc.etse.es.sigrate.model.dto;

import gal.usc.etse.es.sigrate.model.Enrollment;
import gal.usc.etse.es.sigrate.model.Signature;

public record EnrollmentDTO(Long id, String signatureId, int year,
                            int degreeId, String academicYear) {

    public static EnrollmentDTO from(Enrollment e) {
        Signature s = e.getSignature();
        return new EnrollmentDTO(e.getId(), s.getId(), s.getYear(),
                s.getDegree().getId(), e.getAcademicYear());
    }
}