package gal.usc.etse.es.sigrate.controller;

import gal.usc.etse.es.sigrate.model.SubjectStatus;
import gal.usc.etse.es.sigrate.model.dto.SubjectPreferenceDTO;
import gal.usc.etse.es.sigrate.model.dto.SubjectPreferenceRequestDTO;
import gal.usc.etse.es.sigrate.service.SubjectPreferenceService;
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

@RestController
@RequestMapping("users/me/subjects")
@Tag(name = "Mis asignaturas", description = "Favoritas, pendientes y cursadas del usuario con sesión iniciada")
public class UserSubjectController {
    private final SubjectPreferenceService service;

    public UserSubjectController(SubjectPreferenceService service) {
        this.service = service;
    }

    @Operation(summary = "Listar mis asignaturas",
            description = "De la más reciente a la más antigua. Filtros opcionales: "
                    + "?favorite=true y/o ?status=PENDING|COMPLETED.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de asignaturas guardadas"),
            @ApiResponse(responseCode = "400", description = "Filtro no válido"),
            @ApiResponse(responseCode = "401", description = "Falta el token o ha caducado")
    })
    @GetMapping
    public ResponseEntity<List<SubjectPreferenceDTO>> list(
            @RequestParam(required = false) Boolean favorite,
            @RequestParam(required = false) SubjectStatus status,
            @Parameter(hidden = true) Authentication auth) {
        return ResponseEntity.ok(service.list(auth.getName(), favorite, status));
    }

    @Operation(summary = "Ver el estado de una asignatura")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Asignatura guardada"),
            @ApiResponse(responseCode = "401", description = "Falta el token o ha caducado"),
            @ApiResponse(responseCode = "404", description = "No la tienes en tu lista")
    })
    @GetMapping("/{signatureId}")
    public ResponseEntity<SubjectPreferenceDTO> get(@PathVariable String signatureId,
                                                    @Parameter(hidden = true) Authentication auth) {
        return ResponseEntity.ok(service.get(auth.getName(), signatureId));
    }

    @Operation(summary = "Guardar una asignatura",
            description = "Deja la asignatura con el estado indicado: puede ser favorita y además "
                    + "PENDING o COMPLETED. Si no es favorita y no tiene estado, se quita de la lista (204).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Asignatura añadida a tu lista"),
            @ApiResponse(responseCode = "200", description = "Estado actualizado"),
            @ApiResponse(responseCode = "204", description = "Sin favorita ni estado: quitada de tu lista"),
            @ApiResponse(responseCode = "400", description = "Estado no válido"),
            @ApiResponse(responseCode = "401", description = "Falta el token o ha caducado"),
            @ApiResponse(responseCode = "404", description = "La asignatura no existe")
    })
    @PutMapping("/{signatureId}")
    public ResponseEntity<SubjectPreferenceDTO> save(@PathVariable String signatureId,
                                                     @RequestBody SubjectPreferenceRequestDTO body,
                                                     @Parameter(hidden = true) Authentication auth) {
        SubjectPreferenceService.Saved result =
                service.save(auth.getName(), signatureId, body.favorite(), body.status());
        if (result.preference() == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(result.preference());
    }

    @Operation(summary = "Quitar una asignatura de mi lista")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Asignatura quitada"),
            @ApiResponse(responseCode = "401", description = "Falta el token o ha caducado"),
            @ApiResponse(responseCode = "404", description = "No la tienes en tu lista")
    })
    @DeleteMapping("/{signatureId}")
    public ResponseEntity<Void> delete(@PathVariable String signatureId,
                                       @Parameter(hidden = true) Authentication auth) {
        service.delete(auth.getName(), signatureId);
        return ResponseEntity.noContent().build();
    }
}