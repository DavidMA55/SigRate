package gal.usc.etse.es.sigrate.model.dto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.Set;

@Schema(description = "Datos para crear una cuenta")
public record RegisterRequestDTO (
    @NotBlank
    @Schema(description = "Nombre de usuario único", example = "lucia")
    String username,
    @NotBlank @Email
    @Schema(description = "Correo electrónico único", example = "lucia@usc.es")
    String email,
    @NotBlank @Size(min = 8)
    @Schema(description = "Contraseña de al menos 8 caracteres", example = "secreta123", format = "password")
    String password,
    @NotEmpty
    @Schema(description = "Ids de los grados en los que estás matriculado (al menos uno)", example = "[1]")
    Set<Integer> degreeIds) {}