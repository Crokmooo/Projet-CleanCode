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

    @Test
    @DisplayName("deux fiches sont égales si elles ont le même identifiant")
    void equalityIsBasedOnIdentifier() {
        CardId id = CardId.generate();
        CardDefinition definition = definitionOf(MetricCode.FUNCTION_LENGTH, "30");

        assertThat(ReviewCard.create(id, OWNER, definition)).isEqualTo(ReviewCard.create(id, OWNER, definition));
        assertThat(ReviewCard.create(CardId.generate(), OWNER, definition)).isNotEqualTo(ReviewCard.create(id, OWNER, definition));
    }

    private static ReviewCard cardWith(MetricCode metric, String threshold, String... tags) {
        return ReviewCard.create(CardId.generate(), OWNER, definitionOf(metric, threshold, tags));
    }

    private static CardDefinition definitionOf(MetricCode metric, String threshold, String... tags) {
        Set<Tag> cardTags = Arrays.stream(tags).map(Tag::new).collect(Collectors.toCollection(LinkedHashSet::new));
        return new CardDefinition(new ModulePath("src/order/OrderService.ts"), metric, thresholdOf(threshold), cardTags);
    }
}
