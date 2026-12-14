package fr.cleancode.backend.infrastructure.persistence;

import fr.cleancode.backend.domain.user.OwnerId;

import java.time.LocalDate;

record ReviewSessionKey(OwnerId owner, LocalDate date) {
}
