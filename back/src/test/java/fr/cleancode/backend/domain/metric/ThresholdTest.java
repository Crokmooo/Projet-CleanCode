package fr.cleancode.backend.domain.metric;

import fr.cleancode.backend.domain.shared.InvalidValueException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Seuil")
class ThresholdTest {

    @ParameterizedTest
    @ValueSource(strings = {"0.01", "10", "80.5"})
    @DisplayName("accepte une valeur strictement positive")
    void acceptsStrictlyPositiveValue(String value) {
        Threshold threshold = new Threshold(new BigDecimal(value));

        assertThat(threshold.value()).isEqualByComparingTo(value);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-0.01", "-10"})
    @DisplayName("refuse une valeur nulle ou négative")
    void rejectsZeroOrNegativeValue(String value) {
        assertThatThrownBy(() -> new Threshold(new BigDecimal(value)))
                .isInstanceOf(InvalidValueException.class)
                .hasMessage("Le seuil doit être strictement positif");
    }

    @Test
    @DisplayName("refuse une valeur absente")
    void rejectsMissingValue() {
        assertThatThrownBy(() -> new Threshold(null))
                .isInstanceOf(InvalidValueException.class)
                .hasMessage("Le seuil est obligatoire");
    }
}
