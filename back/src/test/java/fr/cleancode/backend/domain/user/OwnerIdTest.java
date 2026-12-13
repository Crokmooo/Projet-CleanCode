package fr.cleancode.backend.domain.user;

import fr.cleancode.backend.domain.shared.InvalidValueException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Identifiant du propriétaire")
class OwnerIdTest {

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    @DisplayName("refuse un identifiant vide")
    void rejectsBlankIdentifier(String value) {
        assertThatThrownBy(() -> new OwnerId(value))
                .isInstanceOf(InvalidValueException.class)
                .hasMessage("L'identifiant du propriétaire est obligatoire");
    }
}
