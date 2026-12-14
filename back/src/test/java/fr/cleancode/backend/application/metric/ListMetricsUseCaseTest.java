package fr.cleancode.backend.application.metric;

import fr.cleancode.backend.domain.metric.MetricCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Liste des métriques")
class ListMetricsUseCaseTest {

    @Test
    @DisplayName("propose toutes les métriques du référentiel")
    void listsEveryMetric() {
        assertThat(new ListMetricsUseCase().listAll()).containsExactly(MetricCode.values());
    }
}
