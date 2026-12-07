package gal.usc.etse.es.sigrate.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Par de tokens de una sesión")
public record TokenResponseDTO(@Schema(description = "JWT para enviar como «Authorization: Bearer ...» en cada petición", example = "eyJhbGciOiJIUzI1NiJ9...")
                               String accessToken,
                               @Schema(description = "Token para pedir un nuevo accessToken cuando caduque", example = "d3b07384-d9a0-4c9b-8f1e-2b6f0a9c1e55")
                               String refreshToken) {
}
