package gal.usc.etse.es.sigrate.controller;

import gal.usc.etse.es.sigrate.model.User;
import gal.usc.etse.es.sigrate.model.dto.UpdateDegreesDTO;
import gal.usc.etse.es.sigrate.model.dto.UserDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import gal.usc.etse.es.sigrate.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;


import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("users")
@Tag(name = "Usuarios", description = "Perfil del usuario y grados en los que está matriculado")
public class UserController {
    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    @Operation(summary = "Listar los usuarios", description = "Requiere sesión iniciada.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de usuarios"),
            @ApiResponse(responseCode = "401", description = "Falta el token o ha caducado"),
            @ApiResponse(responseCode = "403", description = "Solo los administradores pueden ver otros usuarios")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        return ResponseEntity.ok(users.get());
    }

    @Operation(summary = "Obtener un usuario por su id", description = "Requiere sesión iniciada.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @ApiResponse(responseCode = "401", description = "Falta el token o ha caducado"),
            @ApiResponse(responseCode = "403", description = "Solo los administradores pueden ver otros usuarios"),
            @ApiResponse(responseCode = "404", description = "El usuario no existe")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/dto/{id}")
    public ResponseEntity<UserDTO> getUserDtoById(@PathVariable Long id) {
        UserDTO dto = users.getById(id);
        return dto == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(dto);
    }

    @Operation(summary = "Ver mi perfil", description = "Devuelve el usuario de la sesión, con los ids de sus grados.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Perfil del usuario"),
            @ApiResponse(responseCode = "401", description = "Falta el token o ha caducado")
    })
    @GetMapping("/me")
    public ResponseEntity<UserDTO> me(@Parameter(hidden = true) Authentication auth) {
        return ResponseEntity.ok(users.getByUsername(auth.getName()));
    }

    @Operation(summary = "Cambiar mis grados",
            description = "Sustituye la lista de grados del usuario. Define en qué asignaturas puede opinar.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Grados actualizados"),
            @ApiResponse(responseCode = "400", description = "Hay que indicar al menos un grado"),
            @ApiResponse(responseCode = "401", description = "Falta el token o ha caducado"),
            @ApiResponse(responseCode = "404", description = "Alguno de los grados no existe")
    })
    @PutMapping("/me/degrees")
    public ResponseEntity<UserDTO> updateMyDegrees(@Parameter(hidden = true) Authentication auth,
                                                   @Valid @RequestBody UpdateDegreesDTO body) {
        return ResponseEntity.ok(users.updateDegrees(auth.getName(), body.degreeIds()));
    }
}
