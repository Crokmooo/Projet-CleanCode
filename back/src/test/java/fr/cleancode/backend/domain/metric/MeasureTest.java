package fr.cleancode.backend.domain.metric;

import fr.cleancode.backend.domain.shared.InvalidValueException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Mesure")
class MeasureTest {

    @ParameterizedTest
    @ValueSource(strings = {"0", "12", "97.3"})
    @DisplayName("accepte une valeur positive ou nulle")
    void acceptsPositiveOrZeroValue(String value) {
        Measure measure = new Measure(new BigDecimal(value));

        assertThat(measure.value()).isEqualByComparingTo(value);
    }

    @Test
    @DisplayName("refuse une valeur négative")
    void rejectsNegativeValue() {
        assertThatThrownBy(() -> new Measure(new BigDecimal("-0.5")))
                .isInstanceOf(InvalidValueException.class)
                .hasMessage("La mesure doit être positive ou nulle");
    }

    @Test
    @DisplayName("refuse une valeur absente")
    void rejectsMissingValue() {
        assertThatThrownBy(() -> new Measure(null))
                .isInstanceOf(InvalidValueException.class)
                .hasMessage("La mesure est obligatoire");
    }
}
