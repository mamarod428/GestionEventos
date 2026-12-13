package daw2a.gestioneventos.web;

import daw2a.gestioneventos.dominio.Usuario;
import daw2a.gestioneventos.dto.LoginRequestDTO;
import daw2a.gestioneventos.dto.RegistroRequestDTO;
import daw2a.gestioneventos.dto.TokenResponseDTO;
import daw2a.gestioneventos.dto.UsuarioResponseDTO;
import daw2a.gestioneventos.servicio.AuthServicio;
import daw2a.gestioneventos.servicio.UsuarioServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/auth")
public class AuthControlador {

    private final UsuarioServicio usuarioServicio;
    private final AuthServicio authServicio;

    public AuthControlador(UsuarioServicio usuarioServicio, AuthServicio authServicio) {
        this.usuarioServicio = usuarioServicio;
        this.authServicio = authServicio;
    }

    @PostMapping("/register")
    public ResponseEntity<UsuarioResponseDTO> registrar(
            @Valid @RequestBody RegistroRequestDTO request) {
        Usuario usuario = usuarioServicio.registrar(request);
        UsuarioResponseDTO response = new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getUsername(),
                usuario.getEmail(),
                usuario.getRol()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public TokenResponseDTO login(@Valid @RequestBody LoginRequestDTO request) {
        return authServicio.login(request);
    }

    @GetMapping("/me")
    public UsuarioResponseDTO usuarioActual(Authentication authentication) {
        return authServicio.obtenerUsuarioActual(authentication.getName());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {
        authServicio.logout(authorizationHeader);
        return ResponseEntity.noContent().build();
    }
}
