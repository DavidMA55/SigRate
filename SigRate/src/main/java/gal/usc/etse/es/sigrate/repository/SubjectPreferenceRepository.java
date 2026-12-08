package gal.usc.etse.es.sigrate.repository;

import gal.usc.etse.es.sigrate.model.SubjectPreference;
import gal.usc.etse.es.sigrate.model.SubjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubjectPreferenceRepository extends JpaRepository<SubjectPreference, Long> {
    List<SubjectPreference> findByUserUsernameOrderByAddedAtDesc(String username);

    Optional<SubjectPreference> findByUserUsernameAndSignatureId(String username, String signatureId);
}