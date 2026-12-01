package gal.usc.etse.es.sigrate.model.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record RegisterRequestDTO (
    @NotBlank String username,
    @NotBlank @Email String email,
    @NotBlank @Size(min = 8) String password,
    @NotEmpty Set<Integer> degreeIds) {}