package fr.cleancode.backend.infrastructure.config;

import fr.cleancode.backend.application.port.CurrentUserProvider;
import fr.cleancode.backend.domain.port.CardRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@DisplayName("Démarrage de l'application")
class DemoDataConfigurationTest {

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private CurrentUserProvider currentUserProvider;

    @Test
    @DisplayName("charge les fiches de démo de l'utilisateur courant")
    void loadsDemoCardsOfCurrentUser() {
        assertThat(cardRepository.findAllByOwner(currentUserProvider.currentUser())).hasSize(5);
    }
}
