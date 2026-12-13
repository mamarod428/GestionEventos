package daw2a.gestioneventos.web;

import daw2a.gestioneventos.dominio.Rol;
import daw2a.gestioneventos.dominio.Usuario;
import daw2a.gestioneventos.dto.TokenResponseDTO;
import daw2a.gestioneventos.exception.ApiExceptionHandler;
import daw2a.gestioneventos.exception.UsuarioDuplicadoException;
import daw2a.gestioneventos.servicio.AuthServicio;
import daw2a.gestioneventos.servicio.UsuarioServicio;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthControlador.class)
@Import(ApiExceptionHandler.class)
class AuthControladorTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioServicio usuarioServicio;

    @MockitoBean
    private AuthServicio authServicio;

    @Test
    void registrarDevuelveCreatedSinExponerPasswordHash() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("ana001");
        usuario.setEmail("ana@example.com");
        usuario.setPasswordHash("hash-no-publico");
        usuario.setRol(Rol.PARTICIPANTE);
        when(usuarioServicio.registrar(any())).thenReturn(usuario);

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "ana001",
                                  "email": "ana@example.com",
                                  "password": "clave-segura",
                                  "rol": "ORGANIZADOR"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("ana001"))
                .andExpect(jsonPath("$.rol").value("PARTICIPANTE"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void registrarValidaElDto() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "",
                                  "email": "no-es-email",
                                  "password": ""
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registrarDuplicadoDevuelveConflict() throws Exception {
        when(usuarioServicio.registrar(any()))
                .thenThrow(new UsuarioDuplicadoException("El nombre de usuario ya está registrado"));

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "ana001",
                                  "email": "ana@example.com",
                                  "password": "clave-segura"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void loginDevuelveBearerToken() throws Exception {
        when(authServicio.login(any()))
                .thenReturn(new TokenResponseDTO("Bearer", "token-ficticio", 900));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "ana001",
                                  "password": "clave-segura"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.accessToken").value("token-ficticio"))
                .andExpect(jsonPath("$.expiresInSeconds").value(900));
    }
}
