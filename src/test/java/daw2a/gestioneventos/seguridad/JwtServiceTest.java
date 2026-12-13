package daw2a.gestioneventos.seguridad;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String TEST_SECRET =
            "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";

    private final JwtService jwtService = new JwtService(TEST_SECRET, 900);

    @Test
    void generateTokenIncludesSubjectRolesIdAndExpiration() {
        UserDetails user = User.withUsername("ana001")
                .password("encoded-password")
                .roles("PARTICIPANTE")
                .build();

        String token = jwtService.generateToken(user);
        var claims = jwtService.parseClaims(token);

        assertThat(claims.getSubject()).isEqualTo("ana001");
        assertThat(claims.getId()).isNotBlank();
        assertThat(claims.getExpiration()).isAfter(new Date());
        assertThat(claims.get("roles")).isEqualTo(List.of("ROLE_PARTICIPANTE"));
    }

    @Test
    void parseClaimsRejectsModifiedPayload() {
        UserDetails user = User.withUsername("ana001")
                .password("encoded-password")
                .roles("PARTICIPANTE")
                .build();
        String[] parts = jwtService.generateToken(user).split("\\.");
        String modifiedPayload = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString("{\"sub\":\"other\"}".getBytes(StandardCharsets.UTF_8));
        String tamperedToken = parts[0] + "." + modifiedPayload + "." + parts[2];

        assertThatThrownBy(() -> jwtService.parseClaims(tamperedToken))
                .isInstanceOf(JwtException.class);
    }
}
