package fr.cleancode.backend.application.card;

import fr.cleancode.backend.domain.card.CardId;

public class CardNotFoundException extends RuntimeException {

    public CardNotFoundException(CardId id) {
        super("La fiche " + id.value() + " n'existe pas");
    }
}
