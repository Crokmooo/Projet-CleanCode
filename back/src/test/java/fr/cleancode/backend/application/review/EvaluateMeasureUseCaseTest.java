package fr.cleancode.backend.application.review;

import fr.cleancode.backend.application.card.CardNotFoundException;
import fr.cleancode.backend.domain.card.CardId;
import fr.cleancode.backend.domain.card.ReviewCard;
import fr.cleancode.backend.domain.evaluation.Conformity;
import fr.cleancode.backend.domain.evaluation.Evaluation;
import fr.cleancode.backend.domain.level.Level;
import fr.cleancode.backend.domain.shared.InvalidValueException;
import fr.cleancode.backend.domain.user.OwnerId;
import fr.cleancode.backend.infrastructure.persistence.InMemoryCardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static fr.cleancode.backend.domain.card.CardFixtures.complexityCardOf;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Évaluation d'une mesure (complexité ≤ 10)")
class EvaluateMeasureUseCaseTest {

    private static final OwnerId ALICE = new OwnerId("alice");

    private final InMemoryCardRepository cardRepository = new InMemoryCardRepository();
    private final EvaluateMeasureUseCase evaluateMeasure = new EvaluateMeasureUseCase(cardRepository, () -> ALICE);
    private final ReviewCard card = complexityCardOf(ALICE);

    @BeforeEach
    void saveCard() {
        cardRepository.save(card);
    }

    @Test
    @DisplayName("compare la mesure au seuil de la fiche")
    void comparesMeasureWithThreshold() {
        Evaluation evaluation = evaluateMeasure.evaluate(card.id(), new BigDecimal("12"));

        assertThat(evaluation.conformity()).isEqualTo(Conformity.MINOR_DEVIATION);
        assertThat(evaluation.deviationRate()).isEqualByComparingTo("0.2");
    }

    @Test
    @DisplayName("ne change ni le niveau ni la date de dernière revue")
    void leavesCardUnchanged() {
        evaluateMeasure.evaluate(card.id(), new BigDecimal("8"));

        assertThat(card.level()).isEqualTo(Level.LEVEL_1);
        assertThat(card.lastReviewDate()).isEmpty();
    }

    @Test
    @DisplayName("refuse une mesure négative")
    void rejectsNegativeMeasure() {
        assertThatThrownBy(() -> evaluateMeasure.evaluate(card.id(), new BigDecimal("-1")))
                .isInstanceOf(InvalidValueException.class);
    }

    @Test
    @DisplayName("signale une fiche inconnue")
    void rejectsUnknownCard() {
        assertThatThrownBy(() -> evaluateMeasure.evaluate(CardId.generate(), new BigDecimal("8")))
                .isInstanceOf(CardNotFoundException.class);
    }

    @Test
    @DisplayName("ne trouve pas la fiche d'un autre utilisateur")
    void hidesCardOfOtherUser() {
        ReviewCard bobCard = complexityCardOf(new OwnerId("bob"));
        cardRepository.save(bobCard);

        assertThatThrownBy(() -> evaluateMeasure.evaluate(bobCard.id(), new BigDecimal("8")))
                .isInstanceOf(CardNotFoundException.class);
    }
}
