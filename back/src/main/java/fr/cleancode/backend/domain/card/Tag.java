package fr.cleancode.backend.domain.card;

import fr.cleancode.backend.domain.shared.InvalidValueException;

public record Tag(String value) {

    public Tag {
        if (value == null || value.isBlank()) {
            throw new InvalidValueException("Un tag ne peut pas être vide");
        }
        value = value.strip();
    }
}
