package fr.cleancode.backend.domain.metric;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Référentiel des métriques")
class MetricCodeTest {

    @ParameterizedTest(name = "{0} se compare {3}")
    @CsvSource(delimiter = '|', value = {
            "TEST_COVERAGE         | Couverture de test                          | %      | AT_LEAST",
            "CYCLOMATIC_COMPLEXITY | Complexité cyclomatique maximale            | ''     | AT_MOST",
            "FUNCTION_LENGTH       | Longueur maximale d'une fonction            | lignes | AT_MOST",
            "PARAMETER_COUNT       | Nombre maximal de paramètres d'une fonction | ''     | AT_MOST",
            "DUPLICATION_RATE      | Taux de duplication                         | %      | AT_MOST"
    })
    @DisplayName("porte le libellé, l'unité et le sens de comparaison du sujet")
    void describesEachMetric(MetricCode metric, String label, String unit, Comparison comparison) {
        assertThat(metric.label()).isEqualTo(label);
        assertThat(metric.unit()).isEqualTo(unit);
        assertThat(metric.comparison()).isEqualTo(comparison);
    }

    @Test
    @DisplayName("propose les cinq métriques du sujet")
    void offersFiveMetrics() {
        assertThat(MetricCode.values()).hasSize(5);
    }
}
