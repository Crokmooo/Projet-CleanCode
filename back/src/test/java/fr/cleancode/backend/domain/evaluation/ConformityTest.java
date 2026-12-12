package fr.cleancode.backend.domain.evaluation;

import fr.cleancode.backend.domain.level.Level;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Conformité")
class ConformityTest {

    @Test
    @DisplayName("une fiche conforme passe au niveau supérieur")
    void conformMovesUp() {
        assertThat(Conformity.CONFORM.applyTo(Level.LEVEL_3)).isEqualTo(Level.LEVEL_4);
    }

    @Test
    @DisplayName("une fiche conforme au niveau 6 est stabilisée")
    void conformAtLastLevelStabilizes() {
        assertThat(Conformity.CONFORM.applyTo(Level.LEVEL_6)).isEqualTo(Level.STABILIZED);
    }

    @Test
    @DisplayName("un écart mineur fait reculer d'un niveau")
    void minorDeviationMovesDown() {
        assertThat(Conformity.MINOR_DEVIATION.applyTo(Level.LEVEL_3)).isEqualTo(Level.LEVEL_2);
    }

    @Test
    @DisplayName("un écart mineur au niveau 1 laisse la fiche au niveau 1")
    void minorDeviationAtFirstLevelStays() {
        assertThat(Conformity.MINOR_DEVIATION.applyTo(Level.LEVEL_1)).isEqualTo(Level.LEVEL_1);
    }

    @Test
    @DisplayName("un écart majeur ramène au niveau 1")
    void majorDeviationResets() {
        assertThat(Conformity.MAJOR_DEVIATION.applyTo(Level.LEVEL_5)).isEqualTo(Level.LEVEL_1);
    }
}
