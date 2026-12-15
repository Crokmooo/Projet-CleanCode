package fr.cleancode.backend.application.review;

import fr.cleancode.backend.application.card.CardNotFoundException;
import fr.cleancode.backend.domain.card.CardId;
import fr.cleancode.backend.domain.card.ReviewCard;
import fr.cleancode.backend.domain.evaluation.Conformity;
import fr.cleancode.backend.domain.level.Level;
import fr.cleancode.backend.domain.session.CardAlreadyReviewedException;
import fr.cleancode.backend.domain.session.CardNotProposedException;
import fr.cleancode.backend.domain.shared.InvalidValueException;
import fr.cleancode.backend.domain.user.OwnerId;
import fr.cleancode.backend.infrastructure.persistence.InMemoryCardRepository;
import fr.cleancode.backend.infrastructure.persistence.InMemoryReviewSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static fr.cleancode.backend.domain.card.CardFixtures.complexityCardOf;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Enregistrement d'une revue (complexité ≤ 10)")
class SubmitReviewUseCaseTest {

    private static final OwnerId ALICE = new OwnerId("alice");
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 20);

    private final InMemoryCardRepository cardRepository = new InMemoryCardRepository();
    private final InMemoryReviewSessionRepository sessionRepository = new InMemoryReviewSessionRepository();
    private final StartReviewSessionUseCase startSession =
            new StartReviewSessionUseCase(cardRepository, sessionRepository, () -> ALICE, () -> TODAY);
    private final SubmitReviewUseCase submitReview =
            new SubmitReviewUseCase(cardRepository, sessionRepository, () -> ALICE, () -> TODAY);
    private final ReviewCard card = complexityCardOf(ALICE);

    @BeforeEach
    void saveCard() {
        cardRepository.save(card);
    }

    @Nested
    @DisplayName("revue acceptée")
    class AcceptedReview {

        @Test
        @DisplayName("une mesure conforme fait monter la fiche et date la revue du jour")
        void conformMeasureMovesCardUp() {
            startSession.startToday();

            SubmittedReview review = submitReview.submit(new SubmitReviewCommand(card.id(), new BigDecimal("8"), false));

            assertThat(review.card().level()).isEqualTo(Level.LEVEL_2);
            assertThat(review.card().lastReviewDate()).contains(TODAY);
            assertThat(review.outcome().previousLevel()).isEqualTo(Level.LEVEL_1);
            assertThat(review.outcome().waived()).isFalse();
        }

        @Test
        @DisplayName("la dérogation fait monter la fiche et renvoie l'évaluation réelle")
        void waiverMovesCardUpAndKeepsRealEvaluation() {
            startSession.startToday();

            SubmittedReview review = submitReview.submit(new SubmitReviewCommand(card.id(), new BigDecimal("13"), true));

            assertThat(review.card().level()).isEqualTo(Level.LEVEL_2);
            assertThat(review.outcome().evaluation().conformity()).isEqualTo(Conformity.MAJOR_DEVIATION);
            assertThat(review.outcome().waived()).isTrue();
        }
    }

    @Nested
    @DisplayName("revue refusée")
    class RefusedReview {

        @Test
        @DisplayName("refuse une deuxième revue de la même fiche dans la session")
        void rejectsSecondReviewInSameSession() {
            startSession.startToday();
            submitReview.submit(new SubmitReviewCommand(card.id(), new BigDecimal("8"), false));

            assertThatThrownBy(() -> submitReview.submit(new SubmitReviewCommand(card.id(), new BigDecimal("8"), false)))
                    .isInstanceOf(CardAlreadyReviewedException.class);
            assertThat(card.level()).isEqualTo(Level.LEVEL_2);
        }

        @Test
        @DisplayName("refuse la revue quand aucune session n'a été démarrée aujourd'hui")
        void rejectsReviewWithoutTodaySession() {
            startSession.startOn(TODAY.minusDays(1));

            assertThatThrownBy(() -> submitReview.submit(new SubmitReviewCommand(card.id(), new BigDecimal("8"), false)))
                    .isInstanceOf(CardNotProposedException.class)
                    .hasMessageContaining("session du 2026-12-20");
            assertThat(card.level()).isEqualTo(Level.LEVEL_1);
        }

        @Test
        @DisplayName("refuse une fiche créée après le démarrage de la session")
        void rejectsCardNotProposedToday() {
            startSession.startToday();
            ReviewCard lateCard = complexityCardOf(ALICE);
            cardRepository.save(lateCard);

            assertThatThrownBy(() -> submitReview.submit(new SubmitReviewCommand(lateCard.id(), new BigDecimal("8"), false)))
                    .isInstanceOf(CardNotProposedException.class);
        }

        @Test
        @DisplayName("signale une fiche inconnue")
        void rejectsUnknownCard() {
            startSession.startToday();

            assertThatThrownBy(() -> submitReview.submit(new SubmitReviewCommand(CardId.generate(), new BigDecimal("8"), false)))
                    .isInstanceOf(CardNotFoundException.class);
        }

        @Test
        @DisplayName("refuse une mesure négative sans consommer la revue de la fiche")
        void rejectsNegativeMeasureWithoutRegisteringReview() {
            startSession.startToday();

            assertThatThrownBy(() -> submitReview.submit(new SubmitReviewCommand(card.id(), new BigDecimal("-1"), false)))
                    .isInstanceOf(InvalidValueException.class);

            SubmittedReview review = submitReview.submit(new SubmitReviewCommand(card.id(), new BigDecimal("8"), false));
            assertThat(review.card().level()).isEqualTo(Level.LEVEL_2);
        }
    }
}
