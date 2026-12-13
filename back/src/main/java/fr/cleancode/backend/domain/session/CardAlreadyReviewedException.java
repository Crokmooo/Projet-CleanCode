package fr.cleancode.backend.domain.session;

import fr.cleancode.backend.domain.card.CardId;
import fr.cleancode.backend.domain.shared.DomainException;

public class CardAlreadyReviewedException extends DomainException {

    public CardAlreadyReviewedException(CardId cardId) {
        super("La fiche " + cardId.value() + " a déjà été revue dans cette session");
    }
}
