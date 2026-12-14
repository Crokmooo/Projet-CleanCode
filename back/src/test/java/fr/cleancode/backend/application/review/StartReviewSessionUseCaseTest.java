package fr.cleancode.backend.application.review;

import fr.cleancode.backend.domain.card.ReviewCard;
import fr.cleancode.backend.domain.user.OwnerId;
import fr.cleancode.backend.infrastructure.persistence.InMemoryCardRepository;
import fr.cleancode.backend.infrastructure.persistence.InMemoryReviewSessionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static fr.cleancode.backend.domain.card.CardFixtures.complexityCardOf;
import static fr.cleancode.backend.domain.metric.MetricValues.measureOf;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Démarrage d'une session de revue")
class StartReviewSessionUseCaseTest {

    private static final OwnerId ALICE = new OwnerId("alice");
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 20);

    private final InMemoryCardRepository cardRepository = new InMemoryCardRepository();
    private final InMemoryReviewSessionRepository sessionRepository = new InMemoryReviewSessionRepository();
    private final StartReviewSessionUseCase startSession =
            new StartReviewSessionUseCase(cardRepository, sessionRepository, () -> ALICE, () -> TODAY);

    @Nested
    @DisplayName("fiches proposées")
    class ProposedCards {

        @Test
        @DisplayName("propose les fiches dues et écarte celles dont le délai n'est pas écoulé")
        void proposesOnlyDueCards() {
            ReviewCard newCard = savedCardOf(ALICE);
            ReviewCard reviewedYesterday = savedCardOf(ALICE);
            reviewedYesterday.review(measureOf("5"), TODAY.minusDays(1));

            StartedReviewSession session = startSession.startToday();

            assertThat(session.cards()).containsExactly(newCard);
        }

        @Test
        @DisplayName("ne propose que les fiches de l'utilisateur courant")
        void proposesOnlyCurrentUserCards() {
            ReviewCard aliceCard = savedCardOf(ALICE);
            savedCardOf(new OwnerId("bob"));

            StartedReviewSession session = startSession.startToday();

            assertThat(session.cards()).containsExactly(aliceCard);
        }
    }

    @Nested
    @DisplayName("date de la session")
    class SessionDate {

        @Test
        @DisplayName("prend la date du jour quand aucune n'est donnée")
        void defaultsToToday() {
            StartedReviewSession session = startSession.startToday();

            assertThat(session.date()).isEqualTo(TODAY);
            assertThat(sessionRepository.findByOwnerAndDate(ALICE, TODAY)).isPresent();
        }

        @Test
        @DisplayName("prend la date demandée et choisit les fiches dues à cette date")
        void usesRequestedDate() {
            ReviewCard reviewedToday = savedCardOf(ALICE);
            reviewedToday.review(measureOf("5"), TODAY);

            StartedReviewSession session = startSession.startOn(TODAY.plusDays(2));

            assertThat(session.date()).isEqualTo(TODAY.plusDays(2));
            assertThat(session.cards()).containsExactly(reviewedToday);
        }
    }

    @Nested
    @DisplayName("unicité")
    class Uniqueness {

        @Test
        @DisplayName("refuse une deuxième session à la même date")
        void rejectsSecondSessionOnSameDate() {
            startSession.startToday();

            assertThatThrownBy(() -> startSession.startOn(TODAY))
                    .isInstanceOf(ReviewSessionAlreadyStartedException.class)
                    .hasMessage("Une session de revue existe déjà pour le 2026-12-20");
        }

        @Test
        @DisplayName("accepte une session à une autre date")
        void acceptsSessionOnAnotherDate() {
            startSession.startToday();

            StartedReviewSession nextSession = startSession.startOn(TODAY.plusDays(1));

            assertThat(nextSession.date()).isEqualTo(TODAY.plusDays(1));
        }
    }

    private ReviewCard savedCardOf(OwnerId owner) {
        ReviewCard card = complexityCardOf(owner);
        cardRepository.save(card);
        return card;
    }
}
