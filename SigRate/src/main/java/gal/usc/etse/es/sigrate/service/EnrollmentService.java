package gal.usc.etse.es.sigrate.service;

import gal.usc.etse.es.sigrate.model.Enrollment;
import gal.usc.etse.es.sigrate.model.Signature;
import gal.usc.etse.es.sigrate.model.User;
import gal.usc.etse.es.sigrate.model.dto.EnrollmentDTO;
import gal.usc.etse.es.sigrate.repository.EnrollmentRepository;
import gal.usc.etse.es.sigrate.repository.SignatureRepository;
import gal.usc.etse.es.sigrate.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final SignatureRepository signatureRepository;
    private final UserRepository userRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             SignatureRepository signatureRepository,
                             UserRepository userRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.signatureRepository = signatureRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public EnrollmentDTO enroll(String username, String signatureId, String academicYear) {
        Signature signature = signatureRepository.findById(signatureId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe la asignatura " + signatureId));

        if (enrollmentRepository.existsByUserUsernameAndSignatureId(username, signatureId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya estás matriculado en " + signatureId);
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe el usuario " + username));

        Enrollment enrollment = new Enrollment();
        enrollment.setUser(user);
        enrollment.setSignature(signature);
        enrollment.setAcademicYear(academicYear);
        return EnrollmentDTO.from(enrollmentRepository.save(enrollment));
    }

    @Transactional(readOnly = true)
    public List<EnrollmentDTO> list(String username) {
        return enrollmentRepository.findByUserUsername(username).stream()
                .map(EnrollmentDTO::from).toList();
    }

    @Transactional
    public void remove(String username, String signatureId) {
        Enrollment enrollment = enrollmentRepository
                .findByUserUsernameAndSignatureId(username, signatureId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No estás matriculado en " + signatureId));
        enrollmentRepository.delete(enrollment);
    }
}