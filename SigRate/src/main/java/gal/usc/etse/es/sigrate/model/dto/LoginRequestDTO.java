package gal.usc.etse.es.sigrate.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Credenciales para iniciar sesión")
public record LoginRequestDTO(@Schema(description = "Nombre de usuario", example = "lucia")
                              String username,
                              @Schema(description = "Contraseña", example = "secreta123", format = "password")
                              String password) {}
