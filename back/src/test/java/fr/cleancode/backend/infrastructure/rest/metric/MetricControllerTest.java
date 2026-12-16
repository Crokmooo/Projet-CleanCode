package fr.cleancode.backend.infrastructure.rest.metric;

import fr.cleancode.backend.infrastructure.config.BeanConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.util.Map;

import static fr.cleancode.backend.infrastructure.rest.ApiContract.respectsContract;
import static org.assertj.core.api.Assertions.assertThat;

@WebMvcTest(MetricController.class)
@Import(BeanConfiguration.class)
@DisplayName("GET /metrics")
class MetricControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @Test
    @DisplayName("liste les métriques avec leur libellé, leur unité et leur sens de comparaison")
    void listsMetrics() {
        assertThat(mvc.get().uri("/metrics"))
                .hasStatusOk()
                .matches(respectsContract())
                .bodyJson()
                .extractingPath("$[0]")
                .isEqualTo(Map.of(
                        "code", "TEST_COVERAGE",
                        "label", "Couverture de test",
                        "unit", "%",
                        "comparison", "AT_LEAST"));
    }

    @Test
    @DisplayName("renvoie une unité vide, jamais nulle, pour une métrique sans unité")
    void givesEmptyUnitInsteadOfNull() {
        assertThat(mvc.get().uri("/metrics"))
                .bodyJson()
                .extractingPath("$[?(@.code == 'CYCLOMATIC_COMPLEXITY')].unit")
                .asArray()
                .containsExactly("");
    }

    @Test
    @DisplayName("renvoie les cinq métriques du référentiel")
    void givesFiveMetrics() {
        assertThat(mvc.get().uri("/metrics"))
                .bodyJson()
                .extractingPath("$[*].code")
                .asArray()
                .containsExactly("TEST_COVERAGE", "CYCLOMATIC_COMPLEXITY", "FUNCTION_LENGTH", "PARAMETER_COUNT", "DUPLICATION_RATE");
    }
}
