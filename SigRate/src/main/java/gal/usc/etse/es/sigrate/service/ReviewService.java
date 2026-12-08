package gal.usc.etse.es.sigrate.service;

import gal.usc.etse.es.sigrate.model.Review;
import gal.usc.etse.es.sigrate.model.Signature;
import gal.usc.etse.es.sigrate.model.User;
import gal.usc.etse.es.sigrate.model.dto.ReviewDTO;
import gal.usc.etse.es.sigrate.model.dto.ReviewUpdateDTO;
import gal.usc.etse.es.sigrate.model.dto.SignatureStatsDTO;
import gal.usc.etse.es.sigrate.repository.ReviewRepository;
import gal.usc.etse.es.sigrate.repository.SignatureRepository;
import gal.usc.etse.es.sigrate.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final SignatureRepository signatureRepository;
    private final UserRepository userRepository;

    public ReviewService(ReviewRepository reviewRepository,
                         SignatureRepository signatureRepository,
                         UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.signatureRepository = signatureRepository;
        this.userRepository = userRepository;
    }

    private static void checkScore(String name, Integer value, boolean required) {
        if (value == null) {
            if (required) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, name + " es obligatoria");
            return;
        }
        if (value < 1 || value > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, name + " debe estar entre 1 y 5");
        }
    }

    @Transactional
    public ReviewDTO create(String signatureId, ReviewDTO dto, String username) {
        checkScore("La nota", dto.rating(), true);
        checkScore("La dificultad", dto.difficulty(), false);
        checkScore("La carga de trabajo", dto.workload(), false);

        Signature signature = findSignature(signatureId);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe el usuario " + username));

        if (!userRepository.existsByUsernameAndDegrees_Id(username, signature.getDegree().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Solo puedes reseñar asignaturas de tus grados. Esta es de «"
                            + signature.getDegree().getName() + "»");
        }
        if (reviewRepository.existsBySignatureIdAndUserId(signatureId, user.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya has reseñado esta asignatura");
        }

        Review review = new Review();
        review.setSignature(signature);
        review.setUser(user);
        review.setRating(dto.rating());
        review.setDifficulty(dto.difficulty());
        review.setWorkload(dto.workload());
        review.setText(dto.text());
        review.setDate(LocalDateTime.now());

        return ReviewDTO.from(reviewRepository.save(review));
    }

    @Transactional(readOnly = true)
    public List<ReviewDTO> getBySignature(String signatureId) {
        findSignature(signatureId);
        return reviewRepository.findBySignatureId(signatureId).stream()
                .map(ReviewDTO::from).toList();
    }

    @Transactional(readOnly = true)
    public double getAverage(String signatureId) {
        findSignature(signatureId);
        Double avg = reviewRepository.averageRatingBySignatureId(signatureId);
        return avg == null ? 0.0 : avg;
    }

    @Transactional
    public ReviewDTO update(String signatureId, Long reviewId, ReviewUpdateDTO dto,
                            String username, boolean isAdmin) {
        Review review = findOwnedReview(signatureId, reviewId, username, isAdmin);
        review.setRating(dto.rating());
        review.setDifficulty(dto.difficulty());
        review.setWorkload(dto.workload());
        review.setText(dto.text());
        return ReviewDTO.from(review);
    }

    @Transactional
    public void delete(String signatureId, Long reviewId, String username, boolean isAdmin) {
        Review review = findOwnedReview(signatureId, reviewId, username, isAdmin);
        reviewRepository.delete(review);
    }

    private Signature findSignature(String id) {
        return signatureRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe la asignatura " + id));
    }

    private Review findOwnedReview(String signatureId, Long reviewId,
                                   String username, boolean isAdmin) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe la reseña " + reviewId));
        if (!review.getSignature().getId().equals(signatureId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "La reseña no pertenece a esa asignatura");
        }
        if (!isAdmin && !review.getUser().getUsername().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Solo el autor puede modificar la reseña");
        }
        return review;
    }

    @Transactional(readOnly = true)
    public SignatureStatsDTO getStats(String signatureId) {
        findSignature(signatureId);
        return reviewRepository.statsBySignatureId(signatureId);
    }
}