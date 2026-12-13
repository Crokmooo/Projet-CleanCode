package fr.cleancode.backend.domain.card;

import fr.cleancode.backend.domain.shared.InvalidValueException;

public record ModulePath(String value) {

    public ModulePath {
        if (value == null || value.isBlank()) {
            throw new InvalidValueException("Le module est obligatoire");
        }
        value = value.strip();
    }
}
