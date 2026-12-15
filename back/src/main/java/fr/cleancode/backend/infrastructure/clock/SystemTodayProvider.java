package fr.cleancode.backend.infrastructure.clock;

import fr.cleancode.backend.application.port.TodayProvider;

import java.time.Clock;
import java.time.LocalDate;

public class SystemTodayProvider implements TodayProvider {

    private final Clock clock;

    public SystemTodayProvider(Clock clock) {
        this.clock = clock;
    }

    @Override
    public LocalDate today() {
        return LocalDate.now(clock);
    }
}
