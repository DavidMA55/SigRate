package gal.usc.etse.es.sigrate.controller;

import gal.usc.etse.es.sigrate.model.dto.DegreeDTO;
import gal.usc.etse.es.sigrate.model.dto.SignatureDTO;
import gal.usc.etse.es.sigrate.service.DegreeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@RestController
@RequestMapping("degrees")
@Tag(name = "Grados", description = "Titulaciones que agrupan las asignaturas")
public class DegreeController {
    private final DegreeService degreeService;

    public DegreeController(DegreeService degreeService) {
        this.degreeService = degreeService;
    }

    @Operation(summary = "Listar los grados")
    @ApiResponse(responseCode = "200", description = "Lista de grados")
    @GetMapping
    public ResponseEntity<List<DegreeDTO>> getAll() {
        return ResponseEntity.ok(degreeService.get());
    }

    @Operation(summary = "Obtener un grado por su id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Grado encontrado"),
            @ApiResponse(responseCode = "404", description = "El grado no existe")
    })
    @GetMapping("/{id}")
    public ResponseEntity<DegreeDTO> GetById(@PathVariable int id){
        return ResponseEntity.ok(degreeService.getById(id));
    }

    @Operation(summary = "Crear un grado", description = "Requiere sesión iniciada.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Grado creado"),
            @ApiResponse(responseCode = "400", description = "El nombre del grado está vacío"),
            @ApiResponse(responseCode = "401", description = "Falta el token o ha caducado"),
            @ApiResponse(responseCode = "403", description = "Solo los administradores pueden crear grados"),
            @ApiResponse(responseCode = "409", description = "Ya existe un grado con ese id")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<DegreeDTO> create(@RequestBody DegreeDTO degreeDTO){
        DegreeDTO created = degreeService.create(degreeDTO);
        var location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Listar las asignaturas de un grado")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Asignaturas del grado"),
            @ApiResponse(responseCode = "404", description = "El grado no existe")
    })
    @GetMapping("/{id}/signatures")
    public ResponseEntity<List<SignatureDTO>> getSignatures(@PathVariable int id) {
        return ResponseEntity.ok(degreeService.getSignatures(id));
    }
}
