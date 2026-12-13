package fr.cleancode.backend.domain.user;

import fr.cleancode.backend.domain.shared.InvalidValueException;

public record OwnerId(String value) {

    public OwnerId {
        if (value == null || value.isBlank()) {
            throw new InvalidValueException("L'identifiant du propriétaire est obligatoire");
        }
    }
}
