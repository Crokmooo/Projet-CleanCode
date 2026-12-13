package fr.cleancode.backend.application.card;

import fr.cleancode.backend.domain.card.ReviewCard;
import fr.cleancode.backend.domain.card.Tag;
import fr.cleancode.backend.domain.level.Level;
import fr.cleancode.backend.domain.metric.MetricCode;
import fr.cleancode.backend.domain.shared.InvalidValueException;
import fr.cleancode.backend.domain.user.OwnerId;
import fr.cleancode.backend.infrastructure.persistence.InMemoryCardRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Création d'une fiche")
class CreateCardUseCaseTest {

    private static final OwnerId ALICE = new OwnerId("alice");

    private final InMemoryCardRepository cardRepository = new InMemoryCardRepository();
    private final CreateCardUseCase createCard = new CreateCardUseCase(cardRepository, () -> ALICE);

    @Nested
    @DisplayName("avec des données valides")
    class ValidCard {

        @Test
        @DisplayName("enregistre une fiche de l'utilisateur courant au niveau 1, jamais revue")
        void savesNewCardOfCurrentUser() {
            ReviewCard card = createCard.create(commandWith("src/order/OrderService.ts", "10", List.of("backend")));

            assertThat(cardRepository.findByOwnerAndId(ALICE, card.id())).contains(card);
            assertThat(card.level()).isEqualTo(Level.LEVEL_1);
            assertThat(card.lastReviewDate()).isEmpty();
        }

        @Test
        @DisplayName("reprend le module, la métrique, le seuil et les tags demandés")
        void keepsRequestedDefinition() {
            ReviewCard card = createCard.create(commandWith("src/order/OrderService.ts", "10", List.of("backend", "legacy")));

            assertThat(card.module().value()).isEqualTo("src/order/OrderService.ts");
            assertThat(card.metric()).isEqualTo(MetricCode.CYCLOMATIC_COMPLEXITY);
            assertThat(card.threshold().value()).isEqualByComparingTo("10");
            assertThat(card.tags()).containsExactly(new Tag("backend"), new Tag("legacy"));
        }

        @Test
        @DisplayName("crée une fiche sans tag quand aucun n'est donné")
        void createsCardWithoutTags() {
            ReviewCard card = createCard.create(commandWith("src/order/OrderService.ts", "10", null));

            assertThat(card.tags()).isEmpty();
        }
    }

    @Nested
    @DisplayName("avec des données invalides")
    class InvalidCard {

        @Test
        @DisplayName("refuse un module vide sans rien enregistrer")
        void rejectsBlankModule() {
            assertThatThrownBy(() -> createCard.create(commandWith("  ", "10", List.of())))
                    .isInstanceOf(InvalidValueException.class)
                    .hasMessage("Le module est obligatoire");
            assertThat(cardRepository.findAllByOwner(ALICE)).isEmpty();
        }

        @Test
        @DisplayName("refuse un seuil nul")
        void rejectsZeroThreshold() {
            assertThatThrownBy(() -> createCard.create(commandWith("src/order/OrderService.ts", "0", List.of())))
                    .isInstanceOf(InvalidValueException.class)
                    .hasMessage("Le seuil doit être strictement positif");
        }

        @Test
        @DisplayName("refuse une fiche sans métrique")
        void rejectsMissingMetric() {
            CreateCardCommand command = new CreateCardCommand("src/order/OrderService.ts", null, new BigDecimal("10"), List.of());

            assertThatThrownBy(() -> createCard.create(command))
                    .isInstanceOf(InvalidValueException.class)
                    .hasMessage("La métrique est obligatoire");
        }
    }

    private static CreateCardCommand commandWith(String module, String threshold, List<String> tags) {
        return new CreateCardCommand(module, MetricCode.CYCLOMATIC_COMPLEXITY, new BigDecimal(threshold), tags);
    }
}
