package daw2a.gestioneventos.dto;

import jakarta.validation.constraints.NotBlank;

public record OrganizadorRequestDTO(@NotBlank String nombre) {
}
