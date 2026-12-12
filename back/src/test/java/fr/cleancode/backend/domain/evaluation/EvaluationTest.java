package fr.cleancode.backend.domain.evaluation;

import fr.cleancode.backend.domain.metric.Comparison;
import fr.cleancode.backend.domain.metric.Measure;
import fr.cleancode.backend.domain.metric.Threshold;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Évaluation d'une mesure")
class EvaluationTest {

    @Nested
    @DisplayName("pour une métrique « au plus » de seuil 10")
    class AtMostTen {

        @ParameterizedTest(name = "mesure {0} : {1} avec un écart de {2}")
        @CsvSource({
                "10, CONFORM, 0",
                "3, CONFORM, 0",
                "12, MINOR_DEVIATION, 0.2",
                "13, MAJOR_DEVIATION, 0.3"
        })
        void evaluatesMeasureAgainstThreshold(String measure, Conformity expectedConformity, String expectedRate) {
            Evaluation evaluation = Evaluation.of(measureOf(measure), thresholdOf("10"), Comparison.AT_MOST);

            assertThat(evaluation.conformity()).isEqualTo(expectedConformity);
            assertThat(evaluation.deviationRate()).isEqualByComparingTo(expectedRate);
        }
    }

    @Nested
    @DisplayName("pour une métrique « au moins » de seuil 80")
    class AtLeastEighty {

        @ParameterizedTest(name = "mesure {0} : {1} avec un écart de {2}")
        @CsvSource({
                "80, CONFORM, 0",
                "95, CONFORM, 0",
                "70, MINOR_DEVIATION, 0.125",
                "60, MAJOR_DEVIATION, 0.25"
        })
        void evaluatesMeasureAgainstThreshold(String measure, Conformity expectedConformity, String expectedRate) {
            Evaluation evaluation = Evaluation.of(measureOf(measure), thresholdOf("80"), Comparison.AT_LEAST);

            assertThat(evaluation.conformity()).isEqualTo(expectedConformity);
            assertThat(evaluation.deviationRate()).isEqualByComparingTo(expectedRate);
        }
    }

    @Test
    @DisplayName("restitue la mesure, le seuil et le sens de comparaison")
    void keepsComparedValues() {
        Measure measure = measureOf("12");
        Threshold threshold = thresholdOf("10");

        Evaluation evaluation = Evaluation.of(measure, threshold, Comparison.AT_MOST);

        assertThat(evaluation.measure()).isEqualTo(measure);
        assertThat(evaluation.threshold()).isEqualTo(threshold);
        assertThat(evaluation.comparison()).isEqualTo(Comparison.AT_MOST);
    }

    private static Measure measureOf(String value) {
        return new Measure(new BigDecimal(value));
    }

    private static Threshold thresholdOf(String value) {
        return new Threshold(new BigDecimal(value));
    }
}
