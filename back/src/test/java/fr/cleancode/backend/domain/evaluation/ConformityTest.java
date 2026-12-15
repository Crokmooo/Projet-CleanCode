package fr.cleancode.backend.domain.evaluation;

import fr.cleancode.backend.domain.level.Level;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Conformité")
class ConformityTest {

    @ParameterizedTest(name = "{0} au {1} donne {2}")
    @DisplayName("fait évoluer le niveau de la fiche")
    @CsvSource({
            "CONFORM,         LEVEL_3, LEVEL_4",
            "CONFORM,         LEVEL_6, STABILIZED",
            "MINOR_DEVIATION, LEVEL_3, LEVEL_2",
            "MINOR_DEVIATION, LEVEL_1, LEVEL_1",
            "MAJOR_DEVIATION, LEVEL_5, LEVEL_1",
            "MAJOR_DEVIATION, LEVEL_1, LEVEL_1"
    })
    void changesLevel(Conformity conformity, Level currentLevel, Level expectedLevel) {
        assertThat(conformity.applyTo(currentLevel)).isEqualTo(expectedLevel);
    }
}
