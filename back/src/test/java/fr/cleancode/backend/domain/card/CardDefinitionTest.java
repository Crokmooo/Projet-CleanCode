package fr.cleancode.backend.domain.card;

import fr.cleancode.backend.domain.metric.MetricCode;
import fr.cleancode.backend.domain.metric.Threshold;
import fr.cleancode.backend.domain.shared.InvalidValueException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Définition d'une fiche")
class CardDefinitionTest {

    private static final ModulePath MODULE = new ModulePath("src/order/OrderService.ts");
    private static final Threshold THRESHOLD = new Threshold(BigDecimal.TEN);

    @Test
    @DisplayName("n'a aucun tag quand aucun n'est fourni")
    void hasNoTagWhenNoneGiven() {
        CardDefinition definition = new CardDefinition(MODULE, MetricCode.FUNCTION_LENGTH, THRESHOLD, null);

        assertThat(definition.tags()).isEmpty();
    }

    @Test
    @DisplayName("garde les tags dans l'ordre de saisie")
    void keepsTagsInInputOrder() {
        Set<Tag> tags = new LinkedHashSet<>(List.of(new Tag("domain"), new Tag("back"), new Tag("java")));

        CardDefinition definition = new CardDefinition(MODULE, MetricCode.FUNCTION_LENGTH, THRESHOLD, tags);

        assertThat(definition.tags()).containsExactly(new Tag("domain"), new Tag("back"), new Tag("java"));
    }

    @Test
    @DisplayName("refuse une définition sans module")
    void rejectsMissingModule() {
        assertThatThrownBy(() -> new CardDefinition(null, MetricCode.FUNCTION_LENGTH, THRESHOLD, Set.of()))
                .isInstanceOf(InvalidValueException.class)
                .hasMessage("Le module est obligatoire");
    }

    @Test
    @DisplayName("refuse une définition sans métrique")
    void rejectsMissingMetric() {
        assertThatThrownBy(() -> new CardDefinition(MODULE, null, THRESHOLD, Set.of()))
                .isInstanceOf(InvalidValueException.class)
                .hasMessage("La métrique est obligatoire");
    }

    @Test
    @DisplayName("refuse une définition sans seuil")
    void rejectsMissingThreshold() {
        assertThatThrownBy(() -> new CardDefinition(MODULE, MetricCode.FUNCTION_LENGTH, null, Set.of()))
                .isInstanceOf(InvalidValueException.class)
                .hasMessage("Le seuil est obligatoire");
    }
}
