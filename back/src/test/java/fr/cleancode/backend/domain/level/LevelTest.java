package fr.cleancode.backend.domain.level;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Niveau")
class LevelTest {

    private static final LocalDate LAST_REVIEW = LocalDate.of(2026, 12, 1);

    @Nested
    @DisplayName("échéance de la prochaine revue")
    class DueDate {

        @ParameterizedTest(name = "{0} est dû {1} jours après la dernière revue")
        @CsvSource({
                "LEVEL_1, 1",
                "LEVEL_2, 2",
                "LEVEL_3, 3",
                "LEVEL_4, 5",
                "LEVEL_5, 8",
                "LEVEL_6, 13"
        })
        void isDueOnceDelayHasElapsed(Level level, int delayInDays) {
            LocalDate dueDate = LAST_REVIEW.plusDays(delayInDays);

            assertThat(level.isDueOn(dueDate, LAST_REVIEW)).isTrue();
            assertThat(level.isDueOn(dueDate.plusDays(1), LAST_REVIEW)).isTrue();
            assertThat(level.isDueOn(dueDate.minusDays(1), LAST_REVIEW)).isFalse();
        }

        @Test
        @DisplayName("une fiche stabilisée n'est plus jamais due")
        void stabilizedIsNeverDue() {
            assertThat(Level.STABILIZED.isDueOn(LAST_REVIEW.plusYears(1), LAST_REVIEW)).isFalse();
        }
    }

    @Nested
    @DisplayName("niveau supérieur")
    class Next {

        @ParameterizedTest(name = "{0} passe à {1}")
        @CsvSource({
                "LEVEL_1, LEVEL_2",
                "LEVEL_2, LEVEL_3",
                "LEVEL_3, LEVEL_4",
                "LEVEL_4, LEVEL_5",
                "LEVEL_5, LEVEL_6",
                "LEVEL_6, STABILIZED"
        })
        void movesUpOneLevel(Level current, Level expected) {
            assertThat(current.next()).isEqualTo(expected);
        }
    }

    @Nested
    @DisplayName("niveau inférieur")
    class Previous {

        @ParameterizedTest(name = "{0} recule à {1}")
        @CsvSource({
                "LEVEL_1, LEVEL_1",
                "LEVEL_2, LEVEL_1",
                "LEVEL_3, LEVEL_2",
                "LEVEL_6, LEVEL_5"
        })
        void movesDownOneLevelWithoutGoingBelowFirst(Level current, Level expected) {
            assertThat(current.previous()).isEqualTo(expected);
        }
    }

    @Nested
    @DisplayName("retour au niveau 1")
    class Reset {

        @ParameterizedTest(name = "{0} revient au niveau 1")
        @EnumSource(value = Level.class, names = "STABILIZED", mode = EnumSource.Mode.EXCLUDE)
        void goesBackToFirstLevel(Level current) {
            assertThat(current.reset()).isEqualTo(Level.LEVEL_1);
        }
    }

    @Test
    @DisplayName("une fiche stabilisée ne change plus de niveau")
    void stabilizedCannotMove() {
        assertThatThrownBy(Level.STABILIZED::next).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(Level.STABILIZED::previous).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(Level.STABILIZED::reset).isInstanceOf(IllegalStateException.class);
    }
}
