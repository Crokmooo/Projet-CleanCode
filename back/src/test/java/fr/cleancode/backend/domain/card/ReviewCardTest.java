package fr.cleancode.backend.domain.card;

import fr.cleancode.backend.domain.evaluation.Conformity;
import fr.cleancode.backend.domain.evaluation.Evaluation;
import fr.cleancode.backend.domain.level.Level;
import fr.cleancode.backend.domain.metric.Comparison;
import fr.cleancode.backend.domain.metric.MetricCode;
import fr.cleancode.backend.domain.user.OwnerId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static fr.cleancode.backend.domain.metric.MetricValues.measureOf;
import static fr.cleancode.backend.domain.metric.MetricValues.thresholdOf;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Fiche de revue")
class ReviewCardTest {

    private static final OwnerId OWNER = new OwnerId("alice");
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 20);

    @Nested
    @DisplayName("à la création")
    class Creation {

        @Test
        @DisplayName("est placée au niveau 1 sans date de dernière revue")
        void startsAtFirstLevelWithoutLastReview() {
            ReviewCard card = cardWith(MetricCode.CYCLOMATIC_COMPLEXITY, "10");

            assertThat(card.level()).isEqualTo(Level.LEVEL_1);
            assertThat(card.lastReviewDate()).isEmpty();
        }

        @Test
        @DisplayName("est due dès le jour de sa création")
        void isImmediatelyDue() {
            ReviewCard card = cardWith(MetricCode.CYCLOMATIC_COMPLEXITY, "10");

            assertThat(card.isDueOn(TODAY)).isTrue();
        }

        @Test
        @DisplayName("garde son propriétaire et sa définition")
        void keepsOwnerAndDefinition() {
            ReviewCard card = cardWith(MetricCode.TEST_COVERAGE, "80", "back");

            assertThat(card.owner()).isEqualTo(OWNER);
            assertThat(card.module()).isEqualTo(new ModulePath("src/order/OrderService.ts"));
            assertThat(card.metric()).isEqualTo(MetricCode.TEST_COVERAGE);
            assertThat(card.threshold()).isEqualTo(thresholdOf("80"));
            assertThat(card.tags()).containsExactly(new Tag("back"));
        }
    }

    @Nested
    @DisplayName("évaluation d'une mesure")
    class Evaluating {

        @Test
        @DisplayName("compare la mesure au seuil dans le sens de la métrique")
        void usesMetricComparison() {
            ReviewCard card = cardWith(MetricCode.TEST_COVERAGE, "80");

            Evaluation evaluation = card.evaluate(measureOf("70"));

            assertThat(evaluation.comparison()).isEqualTo(Comparison.AT_LEAST);
            assertThat(evaluation.conformity()).isEqualTo(Conformity.MINOR_DEVIATION);
        }

        @Test
        @DisplayName("ne modifie pas la fiche")
        void doesNotChangeCard() {
            ReviewCard card = cardWith(MetricCode.TEST_COVERAGE, "80");

            card.evaluate(measureOf("10"));

            assertThat(card.level()).isEqualTo(Level.LEVEL_1);
            assertThat(card.lastReviewDate()).isEmpty();
        }
    }

    @Nested
    @DisplayName("filtre par tags")
    class TagFilter {

        private final ReviewCard card = cardWith(MetricCode.DUPLICATION_RATE, "5", "back", "domain");

        @Test
        @DisplayName("correspond si elle porte au moins un des tags recherchés")
        void matchesWhenOneTagIsShared() {
            assertThat(card.hasAnyTagAmong(List.of(new Tag("front"), new Tag("domain")))).isTrue();
        }

        @Test
        @DisplayName("ne correspond pas si elle ne porte aucun des tags recherchés")
        void doesNotMatchWithoutSharedTag() {
            assertThat(card.hasAnyTagAmong(List.of(new Tag("front")))).isFalse();
        }
    }

    @Nested
    @DisplayName("revue avec une mesure (complexité ≤ 10)")
    class Reviewing {

        private final ReviewCard card = cardWith(MetricCode.CYCLOMATIC_COMPLEXITY, "10");

        @Test
        @DisplayName("une mesure conforme fait passer au niveau supérieur")
        void conformMeasureMovesUp() {
            ReviewOutcome outcome = card.review(measureOf("8"), TODAY);

            assertThat(card.level()).isEqualTo(Level.LEVEL_2);
            assertThat(outcome.previousLevel()).isEqualTo(Level.LEVEL_1);
            assertThat(outcome.evaluation().conformity()).isEqualTo(Conformity.CONFORM);
            assertThat(outcome.waived()).isFalse();
        }

        @Test
        @DisplayName("enregistre la date de la revue")
        void recordsReviewDate() {
            card.review(measureOf("8"), TODAY);

            assertThat(card.lastReviewDate()).contains(TODAY);
        }

        @Test
        @DisplayName("un écart mineur fait reculer d'un niveau")
        void minorDeviationMovesDown() {
            reviewConformly(card, 2);

            card.review(measureOf("12"), TODAY);

            assertThat(card.level()).isEqualTo(Level.LEVEL_2);
        }

        @Test
        @DisplayName("un écart mineur au niveau 1 laisse la fiche au niveau 1")
        void minorDeviationAtFirstLevelStays() {
            card.review(measureOf("12"), TODAY);

            assertThat(card.level()).isEqualTo(Level.LEVEL_1);
        }

        @Test
        @DisplayName("un écart majeur ramène au niveau 1")
        void majorDeviationResets() {
            reviewConformly(card, 4);

            ReviewOutcome outcome = card.review(measureOf("13"), TODAY);

            assertThat(card.level()).isEqualTo(Level.LEVEL_1);
            assertThat(outcome.previousLevel()).isEqualTo(Level.LEVEL_5);
        }

        @Test
        @DisplayName("une fiche conforme au niveau 6 est stabilisée et n'est plus jamais due")
        void conformAtLastLevelStabilizes() {
            reviewConformly(card, 5);

            card.review(measureOf("10"), TODAY);

            assertThat(card.level()).isEqualTo(Level.STABILIZED);
            assertThat(card.isDueOn(TODAY.plusYears(10))).isFalse();
        }

        @Test
        @DisplayName("une fiche stabilisée ne peut plus être revue")
        void stabilizedCardCannotBeReviewed() {
            reviewConformly(card, 6);

            assertThatThrownBy(() -> card.review(measureOf("5"), TODAY))
                    .isInstanceOf(CardStabilizedException.class);
        }
    }

    @Nested
    @DisplayName("revue avec dérogation")
    class ReviewingWithWaiver {

        private final ReviewCard card = cardWith(MetricCode.CYCLOMATIC_COMPLEXITY, "10");

        @Test
        @DisplayName("fait passer au niveau supérieur malgré un écart majeur")
        void movesUpDespiteMajorDeviation() {
            ReviewOutcome outcome = card.reviewWithWaiver(measureOf("30"), TODAY);

            assertThat(card.level()).isEqualTo(Level.LEVEL_2);
            assertThat(outcome.waived()).isTrue();
        }

        @Test
        @DisplayName("restitue quand même l'évaluation réelle de la mesure")
        void keepsRealEvaluation() {
            ReviewOutcome outcome = card.reviewWithWaiver(measureOf("13"), TODAY);

            assertThat(outcome.evaluation().conformity()).isEqualTo(Conformity.MAJOR_DEVIATION);
            assertThat(outcome.evaluation().deviationRate()).isEqualByComparingTo("0.3");
        }
    }

    @Nested
    @DisplayName("échéance après une revue")
    class DueDateAfterReview {

        @Test
        @DisplayName("une fiche non revue reste due les jours suivants")
        void unreviewedCardStaysDue() {
            ReviewCard card = cardWith(MetricCode.CYCLOMATIC_COMPLEXITY, "10");

            assertThat(card.isDueOn(TODAY.plusDays(3))).isTrue();
        }

        @Test
        @DisplayName("respecte le délai théorique de chaque niveau depuis la dernière revue")
        void respectsTheoreticalDelaySinceLastReview() {
            ReviewCard card = cardWith(MetricCode.CYCLOMATIC_COMPLEXITY, "10");
            LocalDate reviewDate = TODAY;
            card.review(measureOf("5"), reviewDate);

            for (int delayInDays : new int[]{2, 3, 5, 8, 13}) {
                LocalDate dueDate = reviewDate.plusDays(delayInDays);
                assertThat(card.isDueOn(dueDate.minusDays(1))).isFalse();
                assertThat(card.isDueOn(dueDate)).isTrue();
                card.review(measureOf("5"), dueDate);
                reviewDate = dueDate;
            }

            assertThat(card.level()).isEqualTo(Level.STABILIZED);
        }
    }

    @Test
    @DisplayName("deux fiches sont égales si elles ont le même identifiant")
    void equalityIsBasedOnIdentifier() {
        CardId id = CardId.generate();
        CardDefinition definition = definitionOf(MetricCode.FUNCTION_LENGTH, "30");

        assertThat(ReviewCard.create(id, OWNER, definition))
                .isEqualTo(ReviewCard.create(id, OWNER, definition))
                .hasSameHashCodeAs(ReviewCard.create(id, OWNER, definition));
        assertThat(ReviewCard.create(CardId.generate(), OWNER, definition)).isNotEqualTo(ReviewCard.create(id, OWNER, definition));
    }

    private static void reviewConformly(ReviewCard card, int times) {
        for (int review = 0; review < times; review++) {
            card.review(measureOf("1"), TODAY);
        }
    }

    private static ReviewCard cardWith(MetricCode metric, String threshold, String... tags) {
        return ReviewCard.create(CardId.generate(), OWNER, definitionOf(metric, threshold, tags));
    }

    private static CardDefinition definitionOf(MetricCode metric, String threshold, String... tags) {
        Set<Tag> cardTags = Arrays.stream(tags).map(Tag::new).collect(Collectors.toCollection(LinkedHashSet::new));
        return new CardDefinition(new ModulePath("src/order/OrderService.ts"), metric, thresholdOf(threshold), cardTags);
    }
}
