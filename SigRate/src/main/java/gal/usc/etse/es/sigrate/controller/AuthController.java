package gal.usc.etse.es.sigrate.controller;

import gal.usc.etse.es.sigrate.model.dto.*;
import gal.usc.etse.es.sigrate.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticación", description = "Registro, inicio de sesión y renovación de tokens JWT")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Crear una cuenta",
            description = "Registra un usuario eligiendo uno o varios grados en los que está matriculado.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cuenta creada"),
            @ApiResponse(responseCode = "400", description = "Datos no válidos (correo, contraseña de menos de 8 caracteres o sin grados)"),
            @ApiResponse(responseCode = "404", description = "Alguno de los grados indicados no existe"),
            @ApiResponse(responseCode = "409", description = "El usuario o el correo ya existen")
    })
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserDTO register(@Valid @RequestBody RegisterRequestDTO data) {
        return authService.register(data);
    }

    @Operation(summary = "Iniciar sesión",
            description = "Devuelve un accessToken (para las peticiones) y un refreshToken (para renovarlo).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sesión iniciada"),
            @ApiResponse(responseCode = "401", description = "Usuario o contraseña incorrectos")
    })
    @PostMapping("/login")
    public TokenResponseDTO login(@RequestBody LoginRequestDTO credentials) {
        return authService.login(credentials);
    }

    @Operation(summary = "Renovar el token de acceso",
            description = "Cambia un refreshToken válido por un nuevo par de tokens. El refreshToken usado queda revocado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tokens renovados"),
            @ApiResponse(responseCode = "401", description = "Refresh token inválido, revocado o caducado")
    })
    @PostMapping("/refresh")
    public TokenResponseDTO refresh(@RequestBody RefreshRequestDTO request) {
        return authService.refresh(request.refreshToken());
    }

    @Operation(summary = "Cerrar sesión", description = "Revoca el refreshToken indicado.")
    @ApiResponse(responseCode = "204", description = "Sesión cerrada")
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestBody RefreshRequestDTO request) {
        authService.logout(request.refreshToken());
    }
}
