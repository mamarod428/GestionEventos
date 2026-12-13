package daw2a.gestioneventos.seguridad;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class RevokedTokenStoreTest {

    private final RevokedTokenStore revokedTokenStore = new RevokedTokenStore();

    @Test
    void revokedTokenIsRejectedUntilItsExpiration() {
        revokedTokenStore.revoke("jti-1", Instant.now().plusSeconds(60));

        assertThat(revokedTokenStore.isRevoked("jti-1")).isTrue();
    }

    @Test
    void expiredTokenIsNotAddedToRevocationStore() {
        revokedTokenStore.revoke("jti-expired", Instant.now().minusSeconds(1));

        assertThat(revokedTokenStore.isRevoked("jti-expired")).isFalse();
    }
}
