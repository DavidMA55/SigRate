package gal.usc.etse.es.sigrate.model.dto;

import gal.usc.etse.es.sigrate.model.Degree;
import gal.usc.etse.es.sigrate.model.User;

import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

public record UserDTO(Long id, String username, String email, Set<Integer> degreeIds) {
    public static UserDTO from(User user) {
        return new UserDTO(user.getId(), user.getUsername(), user.getEmail(),
                user.getDegrees().stream().map(Degree::getId)
                        .collect(Collectors.toCollection(TreeSet::new)));
    }
}
