package fr.cleancode.backend.domain.card;

import fr.cleancode.backend.domain.shared.DomainException;

public class CardStabilizedException extends DomainException {

    public CardStabilizedException(CardId id) {
        super("La fiche " + id.value() + " est stabilisée et n'est plus revue");
    }
}
