package fr.cleancode.backend.domain.port;

import fr.cleancode.backend.domain.user.OwnerId;
import fr.cleancode.backend.domain.user.ReminderPreference;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface ReminderPreferenceRepository {

    void save(ReminderPreference preference);

    Optional<ReminderPreference> findByOwner(OwnerId owner);

    List<ReminderPreference> findAllAt(LocalTime reminderTime);
}
