package daw2a.gestioneventos.web;

import daw2a.gestioneventos.dominio.Participante;
import daw2a.gestioneventos.dominio.Evento;
import daw2a.gestioneventos.dto.ParticipanteRequestDTO;
import daw2a.gestioneventos.dto.ParticipanteResponseDTO;
import daw2a.gestioneventos.servicio.ParticipanteServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/participantes")
public class ParticipanteControlador {

    private final ParticipanteServicio participanteServicio;

    public ParticipanteControlador(ParticipanteServicio participanteServicio) {
        this.participanteServicio = participanteServicio;
    }

    @GetMapping
    public ResponseEntity<List<ParticipanteResponseDTO>> listar() {
        List<ParticipanteResponseDTO> participantes = participanteServicio.listarParticipantes().stream()
                .map(ParticipanteControlador::toResponse)
                .toList();
        return ResponseEntity.ok(participantes);
    }

    @PostMapping
    public ResponseEntity<ParticipanteResponseDTO> crear(
            @Valid @RequestBody ParticipanteRequestDTO request) {
        Participante participante = Participante.builder()
                .nombre(request.nombre())
                .usuario(request.usuario())
                .contrasenia(request.contrasenia())
                .evento(Evento.builder().id(request.eventoId()).build())
                .build();
        Participante creado = participanteServicio.crearParticipante(participante);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(creado));
    }

    private static ParticipanteResponseDTO toResponse(Participante participante) {
        Long eventoId = participante.getEvento() == null ? null : participante.getEvento().getId();
        return new ParticipanteResponseDTO(
                participante.getId(),
                participante.getNombre(),
                participante.getUsuario(),
                eventoId
        );
    }
}
