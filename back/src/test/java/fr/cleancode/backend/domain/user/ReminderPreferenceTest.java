package fr.cleancode.backend.domain.user;

import fr.cleancode.backend.domain.shared.InvalidValueException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Préférence de rappel")
class ReminderPreferenceTest {

    private static final OwnerId OWNER = new OwnerId("alice");

    @Test
    @DisplayName("associe une heure de rappel à son propriétaire")
    void bindsReminderTimeToOwner() {
        ReminderPreference preference = new ReminderPreference(OWNER, LocalTime.of(9, 0));

        assertThat(preference.owner()).isEqualTo(OWNER);
        assertThat(preference.reminderTime()).isEqualTo(LocalTime.of(9, 0));
    }

    @Test
    @DisplayName("refuse un rappel sans propriétaire")
    void rejectsMissingOwner() {
        assertThatThrownBy(() -> new ReminderPreference(null, LocalTime.of(9, 0)))
                .isInstanceOf(InvalidValueException.class)
                .hasMessage("Le propriétaire du rappel est obligatoire");
    }

    @Test
    @DisplayName("refuse un rappel sans heure")
    void rejectsMissingTime() {
        assertThatThrownBy(() -> new ReminderPreference(OWNER, null))
                .isInstanceOf(InvalidValueException.class)
                .hasMessage("L'heure du rappel est obligatoire");
    }
}
