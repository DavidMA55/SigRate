package gal.usc.etse.es.sigrate.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Refresh token para renovar la sesión o cerrarla")
public record RefreshRequestDTO(@Schema(description = "Refresh token recibido en el login", example = "d3b07384-d9a0-4c9b-8f1e-2b6f0a9c1e55")
                                String refreshToken) {
}
