package daw2a.gestioneventos.servicio;

import daw2a.gestioneventos.dominio.Participante;
import daw2a.gestioneventos.exception.EventoNoEncontradoException;
import daw2a.gestioneventos.repo.EventoRepo;
import daw2a.gestioneventos.repo.ParticipanteRepo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ParticipanteServicio {
    private final ParticipanteRepo participanteRepo;
    private final EventoRepo eventoRepo;
    private final PasswordEncoder passwordEncoder;

    public ParticipanteServicio(
            ParticipanteRepo participanteRepo,
            EventoRepo eventoRepo,
            PasswordEncoder passwordEncoder) {
        this.participanteRepo = participanteRepo;
        this.eventoRepo = eventoRepo;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Participante> listarParticipantes(){
        return participanteRepo.findAll();
    }

    public Participante obtenerPorId(Long id){
        return participanteRepo.findById(id).orElse(null);
    }

    public Participante crearParticipante(Participante participante){
        Long eventoId = participante.getEvento().getId();
        participante.setEvento(eventoRepo.findById(eventoId)
                .orElseThrow(() -> new EventoNoEncontradoException(eventoId)));
        participante.setContrasenia(passwordEncoder.encode(participante.getContrasenia()));
        return participanteRepo.save(participante);
    }
}

