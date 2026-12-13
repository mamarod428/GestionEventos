package daw2a.gestioneventos.servicio;

import daw2a.gestioneventos.dominio.Rol;
import daw2a.gestioneventos.dominio.Usuario;
import daw2a.gestioneventos.dto.RegistroRequestDTO;
import daw2a.gestioneventos.exception.UsuarioDuplicadoException;
import daw2a.gestioneventos.repo.UsuarioRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServicioTest {

    @Mock
    private UsuarioRepo usuarioRepo;

    private PasswordEncoder passwordEncoder;
    private UsuarioServicio usuarioServicio;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        usuarioServicio = new UsuarioServicio(usuarioRepo, passwordEncoder);
    }

    @Test
    void registrarAsignaRolParticipanteYCodificaPassword() {
        RegistroRequestDTO request = new RegistroRequestDTO();
        request.setUsername(" ana001 ");
        request.setEmail(" ANA@example.com ");
        request.setPassword("clave-segura");

        when(usuarioRepo.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Usuario guardado = usuarioServicio.registrar(request);

        assertThat(guardado.getUsername()).isEqualTo("ana001");
        assertThat(guardado.getEmail()).isEqualTo("ana@example.com");
        assertThat(guardado.getRol()).isEqualTo(Rol.PARTICIPANTE);
        assertThat(guardado.getPasswordHash()).isNotEqualTo("clave-segura");
        assertThat(passwordEncoder.matches("clave-segura", guardado.getPasswordHash())).isTrue();
        verify(usuarioRepo).save(any(Usuario.class));
    }

    @Test
    void registrarRechazaUsernameDuplicado() {
        RegistroRequestDTO request = new RegistroRequestDTO();
        request.setUsername("ana001");
        request.setEmail("ana@example.com");
        request.setPassword("clave-segura");
        when(usuarioRepo.existsByUsernameIgnoreCase("ana001")).thenReturn(true);

        assertThatThrownBy(() -> usuarioServicio.registrar(request))
                .isInstanceOf(UsuarioDuplicadoException.class)
                .hasMessage("El nombre de usuario ya está registrado");
    }
}
