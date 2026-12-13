package daw2a.gestioneventos.exception;

public class ParticipanteNoEncontradoException extends RuntimeException {
    public ParticipanteNoEncontradoException(Long id) {
        super("No se encontró el participante con id " + id);
    }
}
