package gal.usc.etse.es.sigrate.service;

import gal.usc.etse.es.sigrate.model.Degree;
import gal.usc.etse.es.sigrate.model.User;
import gal.usc.etse.es.sigrate.model.dto.UserDTO;
import gal.usc.etse.es.sigrate.repository.DegreeRepository;
import gal.usc.etse.es.sigrate.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final DegreeRepository degreeRepository;

    public UserService(UserRepository userRepository, DegreeRepository degreeRepository) {
        this.userRepository = userRepository;
        this.degreeRepository = degreeRepository;
    }

    public User loadUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<UserDTO> get() {
        return userRepository.findAll().stream().map(UserDTO::from).toList();
    }

    @Transactional(readOnly = true)
    public UserDTO getById(Long id) {
        User user = loadUserById(id);
        return user == null ? null : UserDTO.from(user);
    }

    @Transactional(readOnly = true)
    public UserDTO getByUsername(String username) {
        return userRepository.findByUsername(username).map(UserDTO::from)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe el usuario " + username));
    }

    @Transactional
    public UserDTO updateDegrees(String username, Set<Integer> degreeIds) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe el usuario " + username));
        Set<Degree> degrees = findDegrees(degreeIds);
        user.getDegrees().clear();
        user.getDegrees().addAll(degrees);
        return UserDTO.from(user);
    }

    /** Comprueba que todos los grados existen y los devuelve. */
    @Transactional(readOnly = true)
    public Set<Degree> findDegrees(Set<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Elige al menos un grado");
        }
        List<Degree> found = degreeRepository.findAllById(ids);
        if (found.size() != ids.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Alguno de los grados indicados no existe");
        }
        return new HashSet<>(found);
    }
}