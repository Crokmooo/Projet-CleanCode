package fr.cleancode.backend.infrastructure.rest.review;

import java.time.LocalDate;

public record ReviewSessionRequest(LocalDate date) {
}
