package daw2a.gestioneventos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ParticipanteRequestDTO(
        @NotBlank String nombre,
        @NotBlank @Size(min = 6, max = 15) String usuario,
        @NotBlank String contrasenia,
        @NotNull Long eventoId) {
}
