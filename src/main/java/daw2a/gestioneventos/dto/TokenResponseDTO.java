package daw2a.gestioneventos.dto;

public record TokenResponseDTO(String tokenType, String accessToken, long expiresInSeconds) {
}
