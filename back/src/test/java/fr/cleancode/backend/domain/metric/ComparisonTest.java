package fr.cleancode.backend.domain.metric;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Sens de comparaison")
class ComparisonTest {

    @Nested
    @DisplayName("au moins (mesure ≥ seuil)")
    class AtLeast {

        @ParameterizedTest(name = "mesure {0} pour un seuil de {1} : respecté = {2}")
        @CsvSource({
                "80, 80, true",
                "95.5, 80, true",
                "79.99, 80, false",
                "0, 80, false"
        })
        void comparesMeasureToThreshold(String measure, String threshold, boolean expected) {
            boolean respected = Comparison.AT_LEAST.isRespectedBy(measureOf(measure), thresholdOf(threshold));

            assertThat(respected).isEqualTo(expected);
        }
    }

    @Nested
    @DisplayName("au plus (mesure ≤ seuil)")
    class AtMost {

        @ParameterizedTest(name = "mesure {0} pour un seuil de {1} : respecté = {2}")
        @CsvSource({
                "10, 10, true",
                "0, 10, true",
                "10.01, 10, false",
                "12, 10, false"
        })
        void comparesMeasureToThreshold(String measure, String threshold, boolean expected) {
            boolean respected = Comparison.AT_MOST.isRespectedBy(measureOf(measure), thresholdOf(threshold));

            assertThat(respected).isEqualTo(expected);
        }
    }

    private static Measure measureOf(String value) {
        return new Measure(new BigDecimal(value));
    }

    private static Threshold thresholdOf(String value) {
        return new Threshold(new BigDecimal(value));
    }
}
