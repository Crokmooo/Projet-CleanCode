package fr.cleancode.backend.domain.evaluation;

import fr.cleancode.backend.domain.metric.Measure;
import fr.cleancode.backend.domain.metric.Threshold;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Écart")
class DeviationTest {

    @Nested
    @DisplayName("taux d'écart relatif au seuil")
    class Rate {

        @ParameterizedTest(name = "mesure {0} pour un seuil de {1} : écart de {2}")
        @CsvSource({
                "12, 10, 0.2",
                "13, 10, 0.3",
                "8, 10, 0.2",
                "60, 80, 0.25",
                "4, 3, 0.3333"
        })
        void isAbsoluteGapDividedByThreshold(String measure, String threshold, String expectedRate) {
            Deviation deviation = Deviation.between(measureOf(measure), thresholdOf(threshold));

            assertThat(deviation.rate()).isEqualByComparingTo(expectedRate);
        }

        @Test
        @DisplayName("vaut 0 sans écart")
        void isZeroWithoutDeviation() {
            assertThat(Deviation.none(thresholdOf("10")).rate()).isEqualByComparingTo("0");
        }
    }

    @Nested
    @DisplayName("gravité")
    class Severity {

        @ParameterizedTest(name = "mesure {0} pour un seuil de {1} : écart mineur")
        @CsvSource({
                "12, 10",
                "8, 10",
                "11.5, 10",
                "96, 80"
        })
        void isMinorUpToTwentyPercent(String measure, String threshold) {
            Deviation deviation = Deviation.between(measureOf(measure), thresholdOf(threshold));

            assertThat(deviation.isMinor()).isTrue();
        }

        @ParameterizedTest(name = "mesure {0} pour un seuil de {1} : écart majeur")
        @CsvSource({
                "13, 10",
                "12.0001, 10",
                "7.9999, 10",
                "4, 3"
        })
        void isMajorAboveTwentyPercent(String measure, String threshold) {
            Deviation deviation = Deviation.between(measureOf(measure), thresholdOf(threshold));

            assertThat(deviation.isMinor()).isFalse();
        }
    }

    private static Measure measureOf(String value) {
        return new Measure(new BigDecimal(value));
    }

    private static Threshold thresholdOf(String value) {
        return new Threshold(new BigDecimal(value));
    }
}
