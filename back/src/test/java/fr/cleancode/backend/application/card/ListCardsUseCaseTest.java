package fr.cleancode.backend.application.card;

import fr.cleancode.backend.domain.card.ReviewCard;
import fr.cleancode.backend.domain.user.OwnerId;
import fr.cleancode.backend.infrastructure.persistence.InMemoryCardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static fr.cleancode.backend.domain.card.CardFixtures.complexityCardOf;
import static fr.cleancode.backend.domain.metric.MetricValues.measureOf;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Liste des fiches")
class ListCardsUseCaseTest {

    private static final OwnerId ALICE = new OwnerId("alice");

    private final InMemoryCardRepository cardRepository = new InMemoryCardRepository();
    private final ListCardsUseCase listCards = new ListCardsUseCase(cardRepository, () -> ALICE);

    private final ReviewCard backendCard = complexityCardOf(ALICE, "backend");
    private final ReviewCard frontendCard = complexityCardOf(ALICE, "frontend", "legacy");
    private final ReviewCard untaggedCard = complexityCardOf(ALICE);

    @BeforeEach
    void saveCards() {
        List.of(backendCard, frontendCard, untaggedCard).forEach(cardRepository::save);
    }

    @Test
    @DisplayName("sans tag, liste toutes les fiches de l'utilisateur courant")
    void listsAllCardsWithoutTags() {
        cardRepository.save(complexityCardOf(new OwnerId("bob"), "backend"));

        assertThat(listCards.listTaggedWithAnyOf(List.of())).containsExactly(backendCard, frontendCard, untaggedCard);
        assertThat(listCards.listTaggedWithAnyOf(null)).containsExactly(backendCard, frontendCard, untaggedCard);
    }

    @Test
    @DisplayName("garde les fiches portant au moins un des tags demandés")
    void keepsCardsWithAnyRequestedTag() {
        List<ReviewCard> cards = listCards.listTaggedWithAnyOf(List.of("backend", "legacy"));

        assertThat(cards).containsExactly(backendCard, frontendCard);
    }

    @Test
    @DisplayName("ne renvoie rien si aucune fiche ne porte les tags demandés")
    void returnsNothingForUnknownTag() {
        assertThat(listCards.listTaggedWithAnyOf(List.of("mobile"))).isEmpty();
    }

    @Test
    @DisplayName("liste aussi les fiches stabilisées")
    void keepsStabilizedCards() {
        for (int review = 0; review < 6; review++) {
            backendCard.review(measureOf("1"), LocalDate.of(2026, 12, 20));
        }

        assertThat(listCards.listTaggedWithAnyOf(List.of("backend"))).containsExactly(backendCard);
    }
}
