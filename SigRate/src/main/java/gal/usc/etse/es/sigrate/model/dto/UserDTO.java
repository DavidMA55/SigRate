package gal.usc.etse.es.sigrate.model.dto;

import gal.usc.etse.es.sigrate.model.Degree;
import gal.usc.etse.es.sigrate.model.User;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Schema(description = "Datos públicos de un usuario")
public record UserDTO(
        @Schema(description = "Id del usuario", example = "3", accessMode = Schema.AccessMode.READ_ONLY)
        Long id,
        @Schema(description = "Nombre de usuario", example = "lucas")
        String username,
        @Schema(description = "Correo electrónico", example = "lucas@usc.es")
        String email,
        @Schema(description = "Ids de los grados en los que está matriculado", example = "[1, 2]")
        Set<Integer> degreeIds,
        @Schema(description = "Roles del usuario", example = "[\"USER\"]")
        Set<String> roles) {

    public static UserDTO from(User user) {
        return new UserDTO(user.getId(), user.getUsername(), user.getEmail(),
                user.getDegrees().stream().map(Degree::getId)
                        .collect(Collectors.toCollection(TreeSet::new)),
                new TreeSet<>(user.getRoles()));
    }
}
