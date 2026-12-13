package daw2a.gestioneventos.dto;

import daw2a.gestioneventos.dominio.Rol;

public record UsuarioResponseDTO(Long id, String username, String email, Rol rol) {
}
