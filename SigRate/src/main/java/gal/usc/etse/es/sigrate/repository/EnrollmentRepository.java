package gal.usc.etse.es.sigrate.repository;

import gal.usc.etse.es.sigrate.model.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findByUserUsername(String username);

    Optional<Enrollment> findByUserUsernameAndSignatureId(String username, String signatureId);

    boolean existsByUserUsernameAndSignatureId(String username, String signatureId);
}