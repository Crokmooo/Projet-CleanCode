package fr.cleancode.backend.domain.session;

import fr.cleancode.backend.domain.card.CardDefinition;
import fr.cleancode.backend.domain.card.CardId;
import fr.cleancode.backend.domain.card.ModulePath;
import fr.cleancode.backend.domain.card.ReviewCard;
import fr.cleancode.backend.domain.metric.MetricCode;
import fr.cleancode.backend.domain.user.OwnerId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static fr.cleancode.backend.domain.metric.MetricValues.measureOf;
import static fr.cleancode.backend.domain.metric.MetricValues.thresholdOf;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Session de revue")
class ReviewSessionTest {

    private static final OwnerId ALICE = new OwnerId("alice");
    private static final OwnerId BOB = new OwnerId("bob");
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 20);

    @Nested
    @DisplayName("au démarrage")
    class Start {

        @Test
        @DisplayName("propose les nouvelles fiches")
        void proposesNewCards() {
            ReviewCard newCard = cardOf(ALICE);

            ReviewSession session = ReviewSession.start(ALICE, TODAY, List.of(newCard));

            assertThat(session.proposedCards()).containsExactly(newCard.id());
        }

        @Test
        @DisplayName("ne propose pas une fiche dont le délai n'est pas écoulé")
        void skipsCardNotYetDue() {
            ReviewCard reviewedYesterday = cardOf(ALICE);
            reviewedYesterday.review(measureOf("5"), TODAY.minusDays(1));

            ReviewSession session = ReviewSession.start(ALICE, TODAY, List.of(reviewedYesterday));

            assertThat(session.proposedCards()).isEmpty();
        }

        @Test
        @DisplayName("propose une fiche dont le délai est écoulé")
        void proposesCardOnceDue() {
            ReviewCard reviewedTwoDaysAgo = cardOf(ALICE);
            reviewedTwoDaysAgo.review(measureOf("5"), TODAY.minusDays(2));

            ReviewSession session = ReviewSession.start(ALICE, TODAY, List.of(reviewedTwoDaysAgo));

            assertThat(session.proposedCards()).containsExactly(reviewedTwoDaysAgo.id());
        }

        @Test
        @DisplayName("ne propose pas les fiches d'un autre utilisateur")
        void skipsCardsOfOtherOwners() {
            ReviewCard aliceCard = cardOf(ALICE);
            ReviewCard bobCard = cardOf(BOB);

            ReviewSession session = ReviewSession.start(ALICE, TODAY, List.of(aliceCard, bobCard));

            assertThat(session.proposedCards()).containsExactly(aliceCard.id());
        }

        @Test
        @DisplayName("garde son propriétaire et sa date")
        void keepsOwnerAndDate() {
            ReviewSession session = ReviewSession.start(ALICE, TODAY, List.of());

            assertThat(session.owner()).isEqualTo(ALICE);
            assertThat(session.date()).isEqualTo(TODAY);
        }
    }

    @Nested
    @DisplayName("enregistrement d'une revue")
    class RegisteringReview {

        private final ReviewCard proposedCard = cardOf(ALICE);
        private final ReviewSession session = ReviewSession.start(ALICE, TODAY, List.of(proposedCard));

        @Test
        @DisplayName("accepte une fiche proposée")
        void acceptsProposedCard() {
            assertThatNoException().isThrownBy(() -> session.registerReviewOf(proposedCard.id()));
        }

        @Test
        @DisplayName("refuse une fiche non proposée")
        void rejectsCardNotProposed() {
            CardId otherCard = CardId.generate();

            assertThatThrownBy(() -> session.registerReviewOf(otherCard))
                    .isInstanceOf(CardNotProposedException.class)
                    .hasMessageContaining("n'est pas proposée dans la session du 2026-12-20");
        }

        @Test
        @DisplayName("refuse une deuxième revue de la même fiche")
        void rejectsSecondReviewOfSameCard() {
            session.registerReviewOf(proposedCard.id());

            assertThatThrownBy(() -> session.registerReviewOf(proposedCard.id()))
                    .isInstanceOf(CardAlreadyReviewedException.class)
                    .hasMessageContaining("a déjà été revue dans cette session");
        }
    }

    @Test
    @DisplayName("deux sessions du même utilisateur à la même date sont égales")
    void equalityIsBasedOnOwnerAndDate() {
        assertThat(ReviewSession.start(ALICE, TODAY, List.of()))
                .isEqualTo(ReviewSession.start(ALICE, TODAY, List.of(cardOf(ALICE))))
                .hasSameHashCodeAs(ReviewSession.start(ALICE, TODAY, List.of()))
                .isNotEqualTo(ReviewSession.start(BOB, TODAY, List.of()))
                .isNotEqualTo(ReviewSession.start(ALICE, TODAY.plusDays(1), List.of()));
    }

    private static ReviewCard cardOf(OwnerId owner) {
        CardDefinition definition = new CardDefinition(
                new ModulePath("src/order/OrderService.ts"), MetricCode.CYCLOMATIC_COMPLEXITY, thresholdOf("10"), Set.of());
        return ReviewCard.create(CardId.generate(), owner, definition);
    }
}
