package fr.cleancode.backend.infrastructure.user;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Utilisateur par défaut")
class DefaultUserProviderTest {

    @Test
    @DisplayName("donne toujours le même utilisateur")
    void alwaysGivesSameUser() {
        DefaultUserProvider provider = new DefaultUserProvider();

        assertThat(provider.currentUser())
                .isEqualTo(DefaultUserProvider.DEFAULT_USER)
                .isEqualTo(provider.currentUser());
    }
}
