package fr.cleancode.backend.infrastructure.clock;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Date du jour système")
class SystemTodayProviderTest {

    @Test
    @DisplayName("donne la date de l'horloge dans son fuseau horaire")
    void givesClockDateInItsTimeZone() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-20T23:30:00Z"), ZoneId.of("Europe/Paris"));

        LocalDate today = new SystemTodayProvider(clock).today();

        assertThat(today).isEqualTo(LocalDate.of(2026, 12, 21));
    }
}
