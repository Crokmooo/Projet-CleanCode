package fr.cleancode.backend.infrastructure.persistence;

import fr.cleancode.backend.domain.card.ReviewCard;
import fr.cleancode.backend.domain.user.OwnerId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Jeu de démo")
class InMemoryDemoDataTest {

    private static final OwnerId OWNER = new OwnerId("alice");
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 20);

    private final List<ReviewCard> cards = InMemoryDemoData.cardsOf(OWNER, TODAY);

    @Test
    @DisplayName("donne des fiches appartenant toutes à l'utilisateur")
    void givesCardsOfOwner() {
        assertThat(cards).hasSize(5).allSatisfy(card -> assertThat(card.owner()).isEqualTo(OWNER));
    }

    @Test
    @DisplayName("contient une fiche pas encore due aujourd'hui")
    void containsCardNotYetDue() {
        assertThat(cards).filteredOn(card -> !card.isDueOn(TODAY)).hasSize(1);
    }
}
