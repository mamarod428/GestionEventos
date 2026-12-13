package daw2a.gestioneventos;

import com.fasterxml.jackson.databind.ObjectMapper;
import daw2a.gestioneventos.dominio.Rol;
import daw2a.gestioneventos.dominio.Usuario;
import daw2a.gestioneventos.repo.UsuarioRepo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "security.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=")
@AutoConfigureMockMvc
class GestionEventosApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepo usuarioRepo;

    @Test
    void contextLoads() {
    }

    @Test
    void protectedEndpointReturnsJsonUnauthorized() throws Exception {
        assertContractResponse("/api/v1/eventos", "get", 401);

        mockMvc.perform(get("/api/v1/eventos"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.path").value("/api/v1/eventos"));
    }

    @Test
    void participantAndOrganizerFlowsMatchOpenApiContract() throws Exception {
        String suffix = UUID.randomUUID().toString().replace("-", "");
        String username = "api" + suffix;
        String password = "TestPassword-25!";
        String registerBody = """
                {
                  "username": "%s",
                  "email": "%s@example.test",
                  "password": "%s",
                  "rol": "ORGANIZADOR"
                }
                """.formatted(username, username, password);

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("PARTICIPANTE"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        assertContractResponse("/auth/register", "post", 201);
        String participantToken = login(username, password);
        assertContractResponse("/api/v1/eventos", "get", 200);
        mockMvc.perform(get("/api/v1/eventos")
                        .header("Authorization", "Bearer " + participantToken))
                .andExpect(status().isOk());

        assertContractResponse("/auth/me", "get", 200);
        mockMvc.perform(get("/auth/me")
                        .header("Authorization", "Bearer " + participantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("PARTICIPANTE"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        assertContractResponse("/api/v1/eventos", "post", 403);
        mockMvc.perform(post("/api/v1/eventos")
                        .header("Authorization", "Bearer " + participantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "No autorizado",
                                  "descripcion": "Debe responder 403",
                                  "organizadorId": 1
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        assertContractResponse("/api/v1/organizadores", "post", 403);
        mockMvc.perform(post("/api/v1/organizadores")
                        .header("Authorization", "Bearer " + participantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"No autorizado\"}"))
                .andExpect(status().isForbidden());

        String participantOnlyUsername = "read" + suffix;
        String participantOnlyPassword = "TestPassword-25!";
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "email": "%s@example.test",
                                  "password": "%s"
                                }
                                """.formatted(participantOnlyUsername, participantOnlyUsername,
                                participantOnlyPassword)))
                .andExpect(status().isCreated());
        String participantOnlyToken = login(participantOnlyUsername, participantOnlyPassword);

        Usuario usuario = usuarioRepo.findByUsernameIgnoreCase(username).orElseThrow();
        usuario.setRol(Rol.ORGANIZADOR);
        usuarioRepo.save(usuario);
        String organizerToken = login(username, password);

        assertContractResponse("/api/v1/organizadores", "post", 201);
        MvcResult organizadorResult = mockMvc.perform(post("/api/v1/organizadores")
                        .header("Authorization", "Bearer " + organizerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Organizador-" + suffix + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        long organizadorId = new ObjectMapper()
                .readTree(organizadorResult.getResponse().getContentAsString())
                .get("id")
                .asLong();

        assertContractResponse("/api/v1/eventos", "post", 201);
        MvcResult eventoResult = mockMvc.perform(post("/api/v1/eventos")
                        .header("Authorization", "Bearer " + organizerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Evento-%s",
                                  "descripcion": "Creado por un organizador",
                                  "organizadorId": %d
                                }
                                """.formatted(suffix, organizadorId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("Evento-" + suffix))
                .andExpect(jsonPath("$.estado").value("PROGRAMADO"))
                .andReturn();
        long eventoId = new ObjectMapper()
                .readTree(eventoResult.getResponse().getContentAsString())
                .get("id")
                .asLong();

        MvcResult participanteResult = mockMvc.perform(post("/api/v1/participantes")
                        .header("Authorization", "Bearer " + participantOnlyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Participante de prueba",
                                  "usuario": "p%s",
                                  "contrasenia": "TestPassword-25!",
                                  "eventoId": %d
                                }
                                """.formatted(suffix.substring(0, 10), eventoId)))
                .andExpect(status().isCreated())
                .andReturn();
        long participanteId = new ObjectMapper()
                .readTree(participanteResult.getResponse().getContentAsString())
                .get("id")
                .asLong();

        assertContractResponse("/api/v1/eventos/{id}/cancelar", "patch", 403);
        mockMvc.perform(patch("/api/v1/eventos/" + eventoId + "/cancelar")
                        .header("Authorization", "Bearer " + participantOnlyToken))
                .andExpect(status().isForbidden());

        assertContractResponse("/api/v1/eventos/{id}/cancelar", "patch", 200);
        mockMvc.perform(patch("/api/v1/eventos/" + eventoId + "/cancelar")
                        .header("Authorization", "Bearer " + organizerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADO"));
        mockMvc.perform(patch("/api/v1/eventos/" + eventoId + "/cancelar")
                        .header("Authorization", "Bearer " + organizerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADO"));
        mockMvc.perform(get("/api/v1/eventos/id/" + eventoId)
                        .header("Authorization", "Bearer " + participantOnlyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADO"));

        assertContractResponse("/api/v1/eventos/{id}", "put", 200);
        mockMvc.perform(put("/api/v1/eventos/" + eventoId)
                        .header("Authorization", "Bearer " + organizerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Evento actualizado-%s",
                                  "descripcion": "Actualizado por ORGANIZADOR",
                                  "organizadorId": %d
                                }
                                """.formatted(suffix, organizadorId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Evento actualizado-" + suffix))
                .andExpect(jsonPath("$.estado").value("CANCELADO"));

        mockMvc.perform(put("/api/v1/eventos/agregar-participante/" + eventoId + "/" + participanteId)
                        .header("Authorization", "Bearer " + organizerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADO"));

        assertContractResponse("/api/v1/eventos/{id}", "delete", 204);
        mockMvc.perform(delete("/api/v1/eventos/" + eventoId)
                        .header("Authorization", "Bearer " + organizerToken))
                .andExpect(status().isNoContent());

        assertContractResponse("/auth/logout", "post", 204);
        mockMvc.perform(post("/auth/logout")
                        .header("Authorization", "Bearer " + organizerToken))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/auth/me")
                        .header("Authorization", "Bearer " + organizerToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void corsAllowsAngularPreflight() throws Exception {
        mockMvc.perform(options("/auth/login")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "authorization,content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"))
                .andExpect(header().exists("Access-Control-Allow-Methods"))
                .andExpect(header().exists("Access-Control-Allow-Headers"));
    }

    private String login(String username, String password) throws Exception {
        assertContractResponse("/auth/login", "post", 200);
        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"%s"}
                                """.formatted(username, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn();
        return new ObjectMapper()
                .readTree(result.getResponse().getContentAsString())
                .get("accessToken")
                .asText();
    }

    private void assertContractResponse(String path, String method, int statusCode) throws Exception {
        try (InputStream contract = getClass().getResourceAsStream(
                "/static/api-docs/gestioneventos-v1.yaml")) {
            assertNotNull(contract);
            Map<?, ?> document = (Map<?, ?>) new Yaml().load(contract);
            Map<?, ?> paths = (Map<?, ?>) document.get("paths");
            Map<?, ?> pathDefinition = (Map<?, ?>) paths.get(path);
            Map<?, ?> operation = (Map<?, ?>) pathDefinition.get(method);
            Map<?, ?> responses = (Map<?, ?>) operation.get("responses");
            assertThat(responses.containsKey(Integer.toString(statusCode)))
                    .as("OpenAPI response %s for %s %s", statusCode, method, path)
                    .isTrue();
        }
    }

}
