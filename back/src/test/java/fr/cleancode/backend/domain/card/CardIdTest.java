package fr.cleancode.backend.domain.card;

import fr.cleancode.backend.domain.shared.InvalidValueException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Identifiant de fiche")
class CardIdTest {

    @Test
    @DisplayName("génère un identifiant différent à chaque fois")
    void generatesUniqueIdentifiers() {
        assertThat(CardId.generate()).isNotEqualTo(CardId.generate());
    }

    @Test
    @DisplayName("refuse une valeur absente")
    void rejectsMissingValue() {
        assertThatThrownBy(() -> new CardId(null))
                .isInstanceOf(InvalidValueException.class)
                .hasMessage("L'identifiant de la fiche est obligatoire");
    }
}
