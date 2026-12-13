package fr.cleancode.backend.domain.card;

import fr.cleancode.backend.domain.shared.InvalidValueException;

import java.util.UUID;

public record CardId(UUID value) {

    public CardId {
        if (value == null) {
            throw new InvalidValueException("L'identifiant de la fiche est obligatoire");
        }
    }

    public static CardId generate() {
        return new CardId(UUID.randomUUID());
    }
}
