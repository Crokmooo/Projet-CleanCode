package fr.cleancode.backend.domain.session;

import fr.cleancode.backend.domain.card.CardId;
import fr.cleancode.backend.domain.shared.DomainException;

import java.time.LocalDate;

public class CardNotProposedException extends DomainException {

    public CardNotProposedException(CardId cardId, LocalDate sessionDate) {
        super("La fiche " + cardId.value() + " n'est pas proposée dans la session du " + sessionDate);
    }
}
