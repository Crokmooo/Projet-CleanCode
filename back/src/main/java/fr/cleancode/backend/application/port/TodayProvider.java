package fr.cleancode.backend.application.port;

import java.time.LocalDate;

public interface TodayProvider {

    LocalDate today();
}
