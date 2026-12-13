package daw2a.gestioneventos.servicio;

import daw2a.gestioneventos.dominio.Usuario;
import daw2a.gestioneventos.dto.LoginRequestDTO;
import daw2a.gestioneventos.dto.TokenResponseDTO;
import daw2a.gestioneventos.dto.UsuarioResponseDTO;
import daw2a.gestioneventos.repo.UsuarioRepo;
import daw2a.gestioneventos.seguridad.JwtService;
import daw2a.gestioneventos.seguridad.RevokedTokenStore;
import io.jsonwebtoken.Claims;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;

@Service
public class AuthServicio {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepo usuarioRepo;
    private final JwtService jwtService;
    private final RevokedTokenStore revokedTokenStore;

    public AuthServicio(
            AuthenticationManager authenticationManager,
            UsuarioRepo usuarioRepo,
            JwtService jwtService,
            RevokedTokenStore revokedTokenStore) {
        this.authenticationManager = authenticationManager;
        this.usuarioRepo = usuarioRepo;
        this.jwtService = jwtService;
        this.revokedTokenStore = revokedTokenStore;
    }

    public TokenResponseDTO login(LoginRequestDTO request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername().trim(),
                        request.getPassword()
                )
        );
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        return new TokenResponseDTO(
                "Bearer",
                jwtService.generateToken(userDetails),
                jwtService.getTtlSeconds()
        );
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO obtenerUsuarioActual(String username) {
        Usuario usuario = usuarioRepo.findByUsernameIgnoreCase(username.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        return toResponse(usuario);
    }

    public void logout(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Se requiere un Bearer token");
        }
        String token = authorizationHeader.substring(7).trim();
        Claims claims = jwtService.parseClaims(token);
        revokedTokenStore.revoke(claims.getId(), Instant.ofEpochMilli(claims.getExpiration().getTime()));
    }

    private UsuarioResponseDTO toResponse(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getUsername(),
                usuario.getEmail().toLowerCase(Locale.ROOT),
                usuario.getRol()
        );
    }
}
