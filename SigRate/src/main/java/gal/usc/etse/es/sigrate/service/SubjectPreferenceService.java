package gal.usc.etse.es.sigrate.service;

import gal.usc.etse.es.sigrate.model.Signature;
import gal.usc.etse.es.sigrate.model.SubjectPreference;
import gal.usc.etse.es.sigrate.model.SubjectStatus;
import gal.usc.etse.es.sigrate.model.User;
import gal.usc.etse.es.sigrate.model.dto.SubjectPreferenceDTO;
import gal.usc.etse.es.sigrate.repository.SignatureRepository;
import gal.usc.etse.es.sigrate.repository.SubjectPreferenceRepository;
import gal.usc.etse.es.sigrate.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class SubjectPreferenceService {
    /** Resultado de guardar: la preferencia y si se ha creado (true) o actualizado (false). */
    public record Saved(SubjectPreferenceDTO preference, boolean created) {}

    private final SubjectPreferenceRepository preferenceRepository;
    private final UserRepository userRepository;
    private final SignatureRepository signatureRepository;

    public SubjectPreferenceService(SubjectPreferenceRepository preferenceRepository,
                                    UserRepository userRepository,
                                    SignatureRepository signatureRepository) {
        this.preferenceRepository = preferenceRepository;
        this.userRepository = userRepository;
        this.signatureRepository = signatureRepository;
    }

    @Transactional(readOnly = true)
    public List<SubjectPreferenceDTO> list(String username, Boolean favorite, SubjectStatus status) {
        return preferenceRepository.findByUserUsernameOrderByAddedAtDesc(username).stream()
                .filter(p -> favorite == null || p.isFavorite() == favorite)
                .filter(p -> status == null || p.getStatus() == status)
                .map(SubjectPreferenceDTO::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public SubjectPreferenceDTO get(String username, String signatureId) {
        return SubjectPreferenceDTO.from(find(username, signatureId));
    }

    @Transactional
    public Saved save(String username, String signatureId, boolean favorite, SubjectStatus status) {
        Optional<SubjectPreference> existing =
                preferenceRepository.findByUserUsernameAndSignatureId(username, signatureId);

        if (!favorite && status == null) {
            existing.ifPresent(preferenceRepository::delete);
            return new Saved(null, false);
        }
        if (existing.isPresent()) {
            SubjectPreference pref = existing.get();
            pref.setFavorite(favorite);
            pref.setStatus(status);
            return new Saved(SubjectPreferenceDTO.from(pref), false);
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe el usuario " + username));
        Signature signature = signatureRepository.findById(signatureId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe la asignatura " + signatureId));

        SubjectPreference pref = new SubjectPreference();
        pref.setUser(user);
        pref.setSignature(signature);
        pref.setFavorite(favorite);
        pref.setStatus(status);
        pref.setAddedAt(LocalDateTime.now());
        return new Saved(SubjectPreferenceDTO.from(preferenceRepository.save(pref)), true);
    }

    @Transactional
    public void delete(String username, String signatureId) {
        preferenceRepository.delete(find(username, signatureId));
    }

    private SubjectPreference find(String username, String signatureId) {
        return preferenceRepository.findByUserUsernameAndSignatureId(username, signatureId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No tienes " + signatureId + " en tu lista"));
    }
}