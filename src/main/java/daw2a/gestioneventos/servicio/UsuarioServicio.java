package daw2a.gestioneventos.servicio;

import daw2a.gestioneventos.dominio.Rol;
import daw2a.gestioneventos.dominio.Usuario;
import daw2a.gestioneventos.dto.RegistroRequestDTO;
import daw2a.gestioneventos.exception.UsuarioDuplicadoException;
import daw2a.gestioneventos.repo.UsuarioRepo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class UsuarioServicio {

    private final UsuarioRepo usuarioRepo;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServicio(UsuarioRepo usuarioRepo, PasswordEncoder passwordEncoder) {
        this.usuarioRepo = usuarioRepo;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario registrar(RegistroRequestDTO request) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        if (usuarioRepo.existsByUsernameIgnoreCase(username)) {
            throw new UsuarioDuplicadoException("El nombre de usuario ya está registrado");
        }
        if (usuarioRepo.existsByEmailIgnoreCase(email)) {
            throw new UsuarioDuplicadoException("El correo electrónico ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        usuario.setEmail(email);
        usuario.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        usuario.setRol(Rol.PARTICIPANTE);

        return usuarioRepo.save(usuario);
    }
}
