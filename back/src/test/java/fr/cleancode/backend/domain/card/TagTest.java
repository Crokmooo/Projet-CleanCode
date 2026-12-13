package fr.cleancode.backend.domain.card;

import fr.cleancode.backend.domain.shared.InvalidValueException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Tag")
class TagTest {

    @Test
    @DisplayName("conserve le libellé sans les espaces autour")
    void keepsStrippedLabel() {
        assertThat(new Tag(" back ").value()).isEqualTo("back");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "  "})
    @DisplayName("refuse un libellé vide")
    void rejectsBlankLabel(String value) {
        assertThatThrownBy(() -> new Tag(value))
                .isInstanceOf(InvalidValueException.class)
                .hasMessage("Un tag ne peut pas être vide");
    }
}
