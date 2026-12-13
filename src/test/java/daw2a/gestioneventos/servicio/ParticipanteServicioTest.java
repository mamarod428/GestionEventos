package daw2a.gestioneventos.servicio;

import daw2a.gestioneventos.dominio.Evento;
import daw2a.gestioneventos.dominio.Participante;
import daw2a.gestioneventos.repo.EventoRepo;
import daw2a.gestioneventos.repo.ParticipanteRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ParticipanteServicioTest {

    private final ParticipanteRepo participanteRepo = mock(ParticipanteRepo.class);
    private final EventoRepo eventoRepo = mock(EventoRepo.class);
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final ParticipanteServicio participanteServicio =
            new ParticipanteServicio(participanteRepo, eventoRepo, passwordEncoder);

    private Evento evento;

    @BeforeEach
    void setUp() {
        evento = Evento.builder().id(5L).nombre("Evento").build();
        when(eventoRepo.findById(5L)).thenReturn(Optional.of(evento));
        when(participanteRepo.save(any(Participante.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void crearParticipanteHasheaLaContraseniaYAsignaEventoExistente() {
        Participante participante = Participante.builder()
                .nombre("Ana")
                .usuario("ana123")
                .contrasenia("clave-de-prueba")
                .evento(Evento.builder().id(5L).build())
                .build();

        Participante guardado = participanteServicio.crearParticipante(participante);

        assertThat(guardado.getContrasenia()).isNotEqualTo("clave-de-prueba");
        assertThat(passwordEncoder.matches("clave-de-prueba", guardado.getContrasenia())).isTrue();
        assertThat(guardado.getEvento()).isSameAs(evento);
        verify(participanteRepo).save(participante);
    }
}
