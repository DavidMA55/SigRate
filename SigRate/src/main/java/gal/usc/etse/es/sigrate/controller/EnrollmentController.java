package gal.usc.etse.es.sigrate.controller;

import gal.usc.etse.es.sigrate.model.dto.EnrollmentDTO;
import gal.usc.etse.es.sigrate.model.dto.EnrollmentRequestDTO;
import gal.usc.etse.es.sigrate.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("users/me/enrollments")
public class EnrollmentController {
    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping
    public ResponseEntity<EnrollmentDTO> enroll(@RequestBody @Valid EnrollmentRequestDTO request,
                                                Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(enrollmentService.enroll(auth.getName(),
                        request.signatureId(), request.academicYear()));
    }

    @GetMapping
    public ResponseEntity<List<EnrollmentDTO>> list(Authentication auth) {
        return ResponseEntity.ok(enrollmentService.list(auth.getName()));
    }

    @DeleteMapping("/{signatureId}")
    public ResponseEntity<Void> remove(@PathVariable String signatureId, Authentication auth) {
        enrollmentService.remove(auth.getName(), signatureId);
        return ResponseEntity.noContent().build();
    }
}