package fr.cleancode.backend.domain.card;

import fr.cleancode.backend.domain.shared.InvalidValueException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Module")
class ModulePathTest {

    @Test
    @DisplayName("conserve le chemin sans les espaces autour")
    void keepsStrippedPath() {
        ModulePath module = new ModulePath("  src/order/OrderService.ts ");

        assertThat(module.value()).isEqualTo("src/order/OrderService.ts");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    @DisplayName("refuse un chemin vide")
    void rejectsBlankPath(String value) {
        assertThatThrownBy(() -> new ModulePath(value))
                .isInstanceOf(InvalidValueException.class)
                .hasMessage("Le module est obligatoire");
    }
}
