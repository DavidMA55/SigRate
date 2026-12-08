package gal.usc.etse.es.sigrate.controller;


import gal.usc.etse.es.sigrate.model.dto.ReviewDTO;
import gal.usc.etse.es.sigrate.model.dto.ReviewUpdateDTO;
import gal.usc.etse.es.sigrate.model.dto.SignatureStatsDTO;
import gal.usc.etse.es.sigrate.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("signatures/{signatureId}/reviews")
@Tag(name = "Reseñas", description = "Opiniones y notas de las asignaturas")
public class ReviewController {
    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @Operation(summary = "Publicar una reseña",
            description = "Solo si la asignatura es de uno de los grados en los que el usuario está matriculado. El autor es el usuario de la sesión.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Reseña publicada"),
            @ApiResponse(responseCode = "400", description = "La nota debe estar entre 1 y 5"),
            @ApiResponse(responseCode = "401", description = "Falta el token o ha caducado"),
            @ApiResponse(responseCode = "403", description = "La asignatura no es de ninguno de tus grados"),
            @ApiResponse(responseCode = "404", description = "La asignatura no existe"),
            @ApiResponse(responseCode = "409", description = "Ya has reseñado esta asignatura")
    })
    @PostMapping
    public ResponseEntity<ReviewDTO> create(@PathVariable String signatureId,
                                            @RequestBody ReviewDTO review,
                                            @Parameter(hidden = true) Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.create(signatureId, review, authentication.getName()));
    }

    @Operation(summary = "Listar las reseñas de una asignatura")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reseñas de la asignatura"),
            @ApiResponse(responseCode = "404", description = "La asignatura no existe")
    })
    @GetMapping
    public ResponseEntity<List<ReviewDTO>> getAll(@PathVariable String signatureId) {
        return ResponseEntity.ok(reviewService.getBySignature(signatureId));
    }

    @Operation(summary = "Nota media de una asignatura",
            description = "Devuelve {\"average\": x}; el valor es 0 si todavía no hay reseñas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Nota media"),
            @ApiResponse(responseCode = "404", description = "La asignatura no existe")
    })
    @GetMapping("/average")
    public  ResponseEntity<Map<String, Double>> average(@PathVariable String signatureId) {
        return ResponseEntity.ok(Map.of("average", reviewService.getAverage(signatureId)));
    }

    @PutMapping("/{reviewId}")
    public ResponseEntity<ReviewDTO> update(@PathVariable String signatureId,
                                            @PathVariable Long reviewId,
                                            @RequestBody @Valid ReviewUpdateDTO dto,
                                            Authentication auth) {
        return ResponseEntity.ok(reviewService.update(
                signatureId, reviewId, dto, auth.getName(), isAdmin(auth)));
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Void> delete(@PathVariable String signatureId,
                                       @PathVariable Long reviewId,
                                       Authentication auth) {
        reviewService.delete(signatureId, reviewId, auth.getName(), isAdmin(auth));
        return ResponseEntity.noContent().build();
    }

    private boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    @GetMapping("/stats")
    public ResponseEntity<SignatureStatsDTO> stats(@PathVariable String signatureId) {
        return ResponseEntity.ok(reviewService.getStats(signatureId));
    }
}
