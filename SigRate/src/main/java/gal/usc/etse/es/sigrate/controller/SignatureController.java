package gal.usc.etse.es.sigrate.controller;

import gal.usc.etse.es.sigrate.exception.DuplicatedSignatureException;
import gal.usc.etse.es.sigrate.model.Signature;
import gal.usc.etse.es.sigrate.model.dto.SignatureDTO;
import gal.usc.etse.es.sigrate.service.SignatureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.servlet.mvc.method.annotation.MvcUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/signatures")
@Tag(name = "Asignaturas", description = "Consulta y alta de asignaturas")
public class SignatureController {
    private final SignatureService signatureService;

    public SignatureController(SignatureService signatureService) {
        this.signatureService = signatureService;
    }

    @Operation(summary = "Listar todas las asignaturas")
    @ApiResponse(responseCode = "200", description = "Lista de asignaturas")
    @GetMapping
    public ResponseEntity<List<SignatureDTO>> getAllSignatures() {
        return ResponseEntity.ok(signatureService.get());
    }

    @Operation(summary = "Obtener una asignatura por su código")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Asignatura encontrada"),
            @ApiResponse(responseCode = "404", description = "La asignatura no existe")
    })
    @GetMapping("/{id}")
    public ResponseEntity<SignatureDTO> getById(@PathVariable String id) {
        SignatureDTO dto = signatureService.getById(id);
        return dto == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(dto);
    }

    @Operation(summary = "Crear una asignatura", description = "Requiere sesión iniciada.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Asignatura creada"),
            @ApiResponse(responseCode = "400", description = "El grado indicado no existe"),
            @ApiResponse(responseCode = "401", description = "Falta el token o ha caducado"),
            @ApiResponse(responseCode = "403", description = "Solo los administradores pueden crear asignaturas"),
            @ApiResponse(responseCode = "409", description = "Ya existe una asignatura con ese código")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<SignatureDTO> add(@RequestBody SignatureDTO signature)
            throws DuplicatedSignatureException {
        signature = signatureService.addSignature(signature);
        return ResponseEntity
                .created(MvcUriComponentsBuilder
                        .fromMethodName(SignatureController.class, "getById", signature.id())
                        .build().toUri())
                .body(signature);
    }
}