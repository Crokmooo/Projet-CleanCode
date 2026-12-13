package fr.cleancode.backend.domain.user;

import fr.cleancode.backend.domain.shared.InvalidValueException;

import java.time.LocalTime;

public record ReminderPreference(OwnerId owner, LocalTime reminderTime) {

    public ReminderPreference {
        if (owner == null) {
            throw new InvalidValueException("Le propriétaire du rappel est obligatoire");
        }
        if (reminderTime == null) {
            throw new InvalidValueException("L'heure du rappel est obligatoire");
        }
    }
}
