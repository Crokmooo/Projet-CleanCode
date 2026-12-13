package fr.cleancode.backend.application.port;

import fr.cleancode.backend.domain.user.ReminderPreference;

public interface ReviewReminderNotifier {

    void remind(ReminderPreference preference);
}
